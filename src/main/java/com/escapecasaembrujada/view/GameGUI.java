package com.escapecasaembrujada.view;

import com.escapecasaembrujada.controller.GameEngine;
import com.escapecasaembrujada.controller.GameEventListener;
import com.escapecasaembrujada.model.*;
import com.escapecasaembrujada.structures.AdjacencyListGraph;
import javafx.animation.AnimationTimer;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.*;
import java.util.Optional;

/**
 * Main graphical user interface for the "Escape Casa Embrujada" game.
 * Uses a JavaFX Canvas for rendering and integrates with the GameEngine
 * to handle logic and user interactions.
 *
 * Preconditions: JavaFX runtime must be properly initialized.
 * Postconditions: Initializes game UI, loads default images, and shows the main menu.
 */
public class GameGUI extends Application implements GameEventListener {

    private GameEngine gameEngine;
    private Stage primaryStage;
    private Canvas gameCanvas;
    private GraphicsContext gc;
    private AnimationTimer gameLoop;

    private double CANVAS_WIDTH;
    private double CANVAS_HEIGHT;
    private static final int ROOM_SIZE = 55;
    private static final int PLAYER_SIZE = 50;
    private static final int OBJECT_SIZE = 12;

    private Map<String, Image> roomImages;
    private Map<String, Image> objectImages;
    private Image playerImage;
    private Image[] ghostImages;
    private Image backgroundImage;

    private Map<Room, Point2D> roomPositions;

    private TextArea gameLogArea;
    private Label playerInfoLabel;
    private ProgressBar healthBar;
    private ListView<GameObject> inventoryListView;
    private Button loadImagesButton;
    private ListView<String> progressListView;

    private boolean gameStarted = false;
    private Room selectedRoom = null;
    private long lastUpdateTime = 0;
    private long lastGhostAttackTime = 0;
    private static final long GHOST_ATTACK_INTERVAL_MS = 1000;
    private Set<KeyCode> pressedKeys = new HashSet<>();
    private long lastMoveTime = 0;
    private static final long MOVE_COOLDOWN = 300_000_000;

    /**
     * Starts the JavaFX application and initializes the main GUI.
     *
     * @param primaryStage the main window stage.
     *
     * Preconditions: JavaFX platform is ready.
     * Postconditions: The window is shown and UI is initialized.
     */
    @Override
    public void start(Stage primaryStage) {

        this.primaryStage = primaryStage;

        // Configurar el icono de la ventana
        try {
            Image icon = new Image(getClass().getResourceAsStream("/images/fondoMenu.png"));
            primaryStage.getIcons().add(icon);
        } catch (Exception e) {
            System.err.println("No se pudo cargar el icono: " + e.getMessage());
        }
        this.gameEngine = new GameEngine();
        this.roomImages = new HashMap<>();
        this.objectImages = new HashMap<>();
        this.roomPositions = new HashMap<>();

        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();
        CANVAS_WIDTH = screenBounds.getWidth() - 300;
        CANVAS_HEIGHT = screenBounds.getHeight() - 100;

        initializeDefaultImages();
        initializeGUI();
        showMainMenu();
    }

    /**
     * Loads and generates all the default game images (player, ghosts, rooms, objects, and background).
     *
     * Preconditions: Resource images must exist at the specified paths.
     * Postconditions: Image maps are populated and available for rendering.
     */
    private void initializeDefaultImages() {
        playerImage = createPlayerImage();
        ghostImages = createGhostImages();
        backgroundImage = createBackgroundImage();

        roomImages.put("ENTRANCE", createEntranceImage());
        roomImages.put("LIVING_ROOM", createLivingRoomImage());
        roomImages.put("KITCHEN", createKitchenImage());
        roomImages.put("BEDROOM", createBedroomImage());
        roomImages.put("BATHROOM", createBathroomImage());
        roomImages.put("BASEMENT", createBasementImage());
        roomImages.put("ATTIC", createAtticImage());
        roomImages.put("LIBRARY", createLibraryImage());
        roomImages.put("DINING_ROOM", createDiningRoomImage());
        roomImages.put("CORRIDOR", createCorridorImage());
        roomImages.put("CLOSET", createClosetImage());
        roomImages.put("STORAGE", createStorageImage());
        roomImages.put("FINAL_ROOM", createFinalRoomImage());

        objectImages.put("KEY", createKeyImage());
        objectImages.put("ARTIFACT", createArtifactImage());
        objectImages.put("TOOL", createToolImage());
        objectImages.put("TREASURE", createTreasureImage());
        objectImages.put("POTION", createPotionImage());
        objectImages.put("SCROLL", createScrollImage());
        objectImages.put("CRYSTAL", createCrystalImage());
        objectImages.put("BOOK", createBookImage());
    }

    /**
     * Creates and returns the player character image.
     * @return Image of the player.
     */
    private Image createPlayerImage() {
        return new Image(getClass().getResourceAsStream("/images/player.png"));
    }

    /**
     * Creates and returns an array of ghost images.
     * @return Array of ghost images.
     */
    private Image[] createGhostImages() {
        return new Image[] {
                new Image(getClass().getResourceAsStream("/images/ghost1.png")),
                new Image(getClass().getResourceAsStream("/images/ghost2.png"))
        };
    }

    /**
     * Generates the background image using procedural graphics.
     * @return Image used as the game background.
     */
    private Image createBackgroundImage() {
        Canvas canvas = new Canvas((int)CANVAS_WIDTH, (int)CANVAS_HEIGHT);
        GraphicsContext gc = canvas.getGraphicsContext2D();

        gc.setFill(Color.web("#1a1a2e"));
        gc.fillRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);

        Random random = new Random(42);
        for (int i = 0; i < 500; i++) {
            double x = random.nextDouble() * CANVAS_WIDTH;
            double y = random.nextDouble() * CANVAS_HEIGHT;
            double size = 2 + random.nextDouble() * 3;
            gc.setFill(Color.web("#16213e").deriveColor(0, 1, 1, 0.3));
            gc.fillOval(x, y, size, size);
        }

        return canvas.snapshot(null, null);
    }

    private Image createEntranceImage() {
        return new Image(getClass().getResourceAsStream("/images/entradaPrincipal.png"));
    }

    private Image createLivingRoomImage() {
        return new Image(getClass().getResourceAsStream("/images/salaDeEstar.png"));
    }

    private Image createKitchenImage() {
        return new Image(getClass().getResourceAsStream("/images/cocina.png"));
    }

    private Image createBedroomImage() {
        return new Image(getClass().getResourceAsStream("/images/dormitorio.png"));
    }

    private Image createBathroomImage() {
        return new Image(getClass().getResourceAsStream("/images/bano.png"));
    }

    private Image createBasementImage() {
        return new Image(getClass().getResourceAsStream("/images/sotano.png"));
    }

    private Image createAtticImage() {
        return new Image(getClass().getResourceAsStream("/images/atico.png"));
    }

    private Image createLibraryImage() {
        return new Image(getClass().getResourceAsStream("/images/biblioteca.png"));
    }

    private Image createDiningRoomImage() {
        return new Image(getClass().getResourceAsStream("/images/comedor.png"));
    }

    private Image createCorridorImage() {
        return new Image(getClass().getResourceAsStream("/images/pasillo.png"));
    }

    private Image createClosetImage() {
        return new Image(getClass().getResourceAsStream("/images/armario.png"));
    }

    private Image createStorageImage() {
        return new Image(getClass().getResourceAsStream("/images/almacen.png"));
    }

    private Image createFinalRoomImage() {
        return new Image(getClass().getResourceAsStream("/images/exit.png"));
    }

    private Image createKeyImage() {
        return new Image(getClass().getResourceAsStream("/images/llave.png"));
    }

    private Image createArtifactImage() {
        return new Image(getClass().getResourceAsStream("/images/artefacto.png"));
    }

    private Image createToolImage() {
        return new Image(getClass().getResourceAsStream("/images/herramienta.png"));
    }

    private Image createTreasureImage() {
        return new Image(getClass().getResourceAsStream("/images/tesoro.png"));
    }

    private Image createPotionImage() {
        return new Image(getClass().getResourceAsStream("/images/pocion.png"));
    }

    private Image createScrollImage() {
        return new Image(getClass().getResourceAsStream("/images/pergamino.png"));
    }

    private Image createCrystalImage() {
        return new Image(getClass().getResourceAsStream("/images/cristal.png"));
    }

    private Image createBookImage() {
        return new Image(getClass().getResourceAsStream("/images/libro.png"));
    }


    /**
     * Initializes the main GUI window with full-screen settings.
     *
     * Preconditions: primaryStage has been properly initialized.
     * Postconditions: Window title is set, window is maximized but not in full-screen mode.
     */
    private void initializeGUI() {
        primaryStage.setTitle("ECE");
        primaryStage.setMaximized(true);
        primaryStage.setFullScreen(false); // Maximizado pero no fullscreen completo para poder ver controles
    }

    /**
     * Displays the main menu screen with background image and navigation buttons.
     *
     * Preconditions:
     * - primaryStage is initialized
     * - Image resource "/images/fondoMenu.png" exists
     * - CANVAS_WIDTH and CANVAS_HEIGHT are defined
     * Postconditions:
     * - Main menu is fully configured and displayed
     * - Buttons are set up with their respective actions
     * - Window scene is switched to menu scene
     */
    private void showMainMenu() {
        endCurrentGame();
        VBox menuLayout = new VBox(20);
        menuLayout.setAlignment(Pos.CENTER);
        menuLayout.setPadding(new Insets(50));

        Image backgroundImage = new Image(getClass().getResource("/images/fondoMenu.png").toExternalForm());

        BackgroundImage background = new BackgroundImage(
                backgroundImage,
                BackgroundRepeat.NO_REPEAT,
                BackgroundRepeat.NO_REPEAT,
                BackgroundPosition.CENTER,
                new BackgroundSize(BackgroundSize.AUTO, BackgroundSize.AUTO, false, false, true, true)
        );

        menuLayout.setBackground(new Background(background));

        Label titleLabel = new Label("Escape de la Casa Embrujada");
        titleLabel.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: white;");

        Button startWithListButton = new Button("Iniciar con Lista de Adyacencia");
        startWithListButton.setPrefWidth(350);
        startWithListButton.setStyle("-fx-font-size: 14px; -fx-background-color: #2ecc71; -fx-text-fill: white;");
        startWithListButton.setOnAction(e -> startGame(true));

        Button startWithMatrixButton = new Button("Iniciar con Matriz de Adyacencia");
        startWithMatrixButton.setPrefWidth(350);
        startWithMatrixButton.setStyle("-fx-font-size: 14px; -fx-background-color: \t#9b59b6; -fx-text-fill: white;");
        startWithMatrixButton.setOnAction(e -> startGame(false));

        Button exitButton = new Button("❌ Salir");
        exitButton.setPrefWidth(350);
        exitButton.setStyle("-fx-font-size: 14px; -fx-background-color: #e74c3c; -fx-text-fill: white;");
        exitButton.setOnAction(e -> Platform.exit());

        menuLayout.getChildren().addAll(
                titleLabel,
                startWithListButton, startWithMatrixButton,
                exitButton
        );

        Scene menuScene = new Scene(menuLayout, CANVAS_WIDTH + 300, CANVAS_HEIGHT);
        primaryStage.setScene(menuScene);
        primaryStage.show();
    }

    /**
     * Starts the game with the specified graph implementation.
     *
     * @param useAdjacencyList if true, uses adjacency list; if false, uses adjacency matrix.
     *
     * Preconditions:
     * - gameEngine has been initialized
     * - This class implements the GameEventListener interface
     * Postconditions:
     * - Game is initialized with selected data structure
     * - Game interface is displayed
     * - Game loop is started
     * - gameStarted flag is set to true
     */
    private void startGame(boolean useAdjacencyList) {
        endCurrentGame();
        // Register once: starting again must not duplicate every message and dialog
        gameEngine.removeGameEventListener(this);
        gameEngine.addGameEventListener(this);
        gameEngine.initializeGame(useAdjacencyList);
        pressedKeys.clear();
        lastGhostAttackTime = System.currentTimeMillis();
        gameStarted = true;
        generateRoomPositions();
        showGameInterface();
        startGameLoop();
    }

    /**
     * Generates and stores positions for all rooms in a grid-like layout.
     *
     * Preconditions:
     * - gameEngine has been initialized and contains a valid house graph
     * - CANVAS_WIDTH and CANVAS_HEIGHT are properly defined
     * - ROOM_SIZE is defined and positive
     * - roomPositions map is initialized
     *
     * Postconditions:
     * - All rooms have assigned positions within canvas boundaries
     * - Positions are distributed in a grid pattern
     * - roomPositions map contains all rooms with their calculated positions
     */
    private void generateRoomPositions() {
        List<Room> rooms = gameEngine.getHouseGraph().getVertices();
        Random random = new Random(40);

        int cols = (int) Math.ceil(Math.sqrt(rooms.size()));
        int rows = (int) Math.ceil((double) rooms.size() / cols);

        double cellWidth = (CANVAS_WIDTH - 190) / (double) cols;
        double cellHeight = (CANVAS_HEIGHT - 190) / (double) rows;

        for (int i = 0; i < rooms.size(); i++) {
            Room room = rooms.get(i);
            int row = i / cols;
            int col = i % cols;

            double baseX = 100 + col * cellWidth + cellWidth / 2;
            double baseY = 100 + row * cellHeight + cellHeight / 2;

            double x = Math.max(ROOM_SIZE, Math.min(CANVAS_WIDTH - ROOM_SIZE, baseX));
            double y = Math.max(ROOM_SIZE, Math.min(CANVAS_HEIGHT - ROOM_SIZE, baseY));

            roomPositions.put(room, new Point2D(x, y));
        }
    }

    /**
     * Configures and displays the main game interface.
     *
     * Preconditions:
     * - primaryStage is initialized and valid
     * - CANVAS_WIDTH and CANVAS_HEIGHT are properly defined
     * - Game state is properly initialized (gameStarted = true)
     * - Mouse and keyboard handlers are implemented
     *
     * Postconditions:
     * - Game canvas is created and configured with event handlers
     * - Right panel UI is created and added
     * - Scene is switched to game interface
     * - Keyboard focus is set to game canvas
     */
    private void showGameInterface() {
        BorderPane mainLayout = new BorderPane();

        // Panel central - Canvas del juego
        gameCanvas = new Canvas(CANVAS_WIDTH, CANVAS_HEIGHT);
        gc = gameCanvas.getGraphicsContext2D();

        // Eventos del mouse para interacción
        gameCanvas.setOnMouseClicked(this::handleCanvasClick);
        gameCanvas.setOnMouseMoved(this::handleCanvasMouseMove);

        // Panel derecho - UI del juego
        VBox rightPanel = createGameUI();

        mainLayout.setCenter(gameCanvas);
        mainLayout.setRight(rightPanel);

        Scene gameScene = new Scene(mainLayout, CANVAS_WIDTH + 300, CANVAS_HEIGHT);

        // Controles de teclado
        gameScene.setOnKeyPressed(this::handleKeyPressed);
        gameScene.setOnKeyReleased(this::handleKeyReleased);

        primaryStage.setScene(gameScene);
        gameCanvas.requestFocus();
    }


    /**
     * Handles key press events by adding the pressed key to the set of currently pressed keys.
     * Processes immediate actions for specific keys that do not require cooldowns, such as opening menus
     * or collecting objects.
     *
     * @param event The key event triggered when a key is pressed. Must not be null.
     */
    private void handleKeyPressed(KeyEvent event) {
        pressedKeys.add(event.getCode());

        // Procesar teclas inmediatamente para acciones que no requieren cooldown
        if (event.getCode() == KeyCode.ESCAPE) {
            showMainMenu();
        } else if (event.getCode() == KeyCode.E) {
            collectNearestObject();
        } else if (event.getCode() == KeyCode.I) {
            showGameStats();
        } else if (event.getCode() == KeyCode.H) {
            showHelp();
        } else if (event.getCode() == KeyCode.B) { // Nueva tecla para análisis BFS
            showStructureAnalysis();
        }
    }

    /**
     * Handles key release events by removing the released key from the set of currently pressed keys.
     *
     * @param event The key event triggered when a key is released. Must not be null.
     */
    private void handleKeyReleased(KeyEvent event) {
        pressedKeys.remove(event.getCode());
    }

    /**
     * Processes movement keys if the cooldown period has elapsed.
     * Determines the direction based on currently pressed keys and attempts to move the player
     * to the adjacent room in that direction.
     * If movement is successful, updates the last movement timestamp.
     */
    private void processMovementKeys() {
        long currentTime = System.nanoTime();
        if (currentTime - lastMoveTime < MOVE_COOLDOWN) {
            return; // Cooldown active
        }

        Player player = gameEngine.getPlayer();
        if (player == null || player.getCurrentRoom() == null) return;

        Room currentRoom = player.getCurrentRoom();
        List<Room> adjacentRooms = gameEngine.getHouseGraph().getAdjacent(currentRoom);

        if (adjacentRooms.isEmpty()) return;

        Room targetRoom = null;

        // Determine direction based on pressed keys
        if (pressedKeys.contains(KeyCode.W) || pressedKeys.contains(KeyCode.UP)) {
            targetRoom = findRoomInDirection(currentRoom, adjacentRooms, "UP");
        } else if (pressedKeys.contains(KeyCode.S) || pressedKeys.contains(KeyCode.DOWN)) {
            targetRoom = findRoomInDirection(currentRoom, adjacentRooms, "DOWN");
        } else if (pressedKeys.contains(KeyCode.A) || pressedKeys.contains(KeyCode.LEFT)) {
            targetRoom = findRoomInDirection(currentRoom, adjacentRooms, "LEFT");
        } else if (pressedKeys.contains(KeyCode.D) || pressedKeys.contains(KeyCode.RIGHT)) {
            targetRoom = findRoomInDirection(currentRoom, adjacentRooms, "RIGHT");
        }

        if (targetRoom != null) {
            gameEngine.movePlayer(targetRoom);
            lastMoveTime = currentTime;
        }
    }

    /**
     * Finds the best adjacent room in the specified direction relative to the current room.
     * Uses position data to evaluate which room is significantly in the given direction,
     * applying penalties to horizontal or vertical deviations to select the closest matching room.
     *
     * @param currentRoom The current room of the player. Must not be null.
     * @param adjacentRooms List of adjacent rooms to consider. Must not be null or empty.
     * @param direction The direction to find the room in ("UP", "DOWN", "LEFT", or "RIGHT"). Must not be null.
     * @return The room that best matches the direction criteria; null if none found.
     */
    private Room findRoomInDirection(Room currentRoom, List<Room> adjacentRooms, String direction) {
        Point2D currentPos = roomPositions.get(currentRoom);
        if (currentPos == null) return null;

        Room bestRoom = null;
        double bestScore = Double.MAX_VALUE;

        for (Room room : adjacentRooms) {
            Point2D roomPos = roomPositions.get(room);
            if (roomPos == null) continue;

            double dx = roomPos.x - currentPos.x;
            double dy = roomPos.y - currentPos.y;
            double distance = Math.sqrt(dx * dx + dy * dy);

            boolean isInDirection = false;
            double score = distance;

            switch (direction) {
                case "UP":
                    if (dy < -10) { // Must be significantly above
                        isInDirection = true;
                        score = distance + Math.abs(dx) * 0.5; // Penalize horizontal deviation
                    }
                    break;
                case "DOWN":
                    if (dy > 10) { // Must be significantly below
                        isInDirection = true;
                        score = distance + Math.abs(dx) * 0.5;
                    }
                    break;
                case "LEFT":
                    if (dx < -10) { // Must be significantly to the left
                        isInDirection = true;
                        score = distance + Math.abs(dy) * 0.5; // Penalize vertical deviation
                    }
                    break;
                case "RIGHT":
                    if (dx > 10) { // Must be significantly to the right
                        isInDirection = true;
                        score = distance + Math.abs(dy) * 0.5;
                    }
                    break;
            }

            if (isInDirection && score < bestScore) {
                bestScore = score;
                bestRoom = room;
            }
        }

        return bestRoom;
    }

    /**
     * Attempts to collect the nearest object in the player's current room.
     *
     * Preconditions:
     * - gameEngine is initialized and contains a valid player
     * - Player's current room is properly initialized
     * - Game objects exist in the current room (optional for execution)
     *
     * Postconditions:
     * - If objects exist: first object is collected and removed from room
     * - If no objects: game event is triggered with "no objects" message
     */
    private void collectNearestObject() {
        Player player = gameEngine.getPlayer();
        if (player == null || player.getCurrentRoom() == null) return;

        Room currentRoom = player.getCurrentRoom();
        List<GameObject> objects = currentRoom.getObjects();

        if (!objects.isEmpty()) {
            GameObject firstObject = objects.get(0);
            gameEngine.collectObject(firstObject);
        } else {
            onGameEvent("No hay objetos para recoger en este cuarto.");
        }
    }

    /**
     * Displays a detailed analysis of the house structure using BFS algorithm.
     *
     * Preconditions:
     * - gameEngine is initialized with a valid house graph
     * - analyzeHouseStructure() returns valid analysis data
     * - JavaFX platform is running
     *
     * Postconditions:
     * - Information dialog is shown with structure analysis
     * - Contains level distribution, structure type and access information
     * - If analysis fails: shows error message through game event
     */
    private void showStructureAnalysis() {
        Map<String, Object> analysis = gameEngine.analyzeHouseStructure();

        if (analysis.isEmpty()) {
            onGameEvent("No se puede analizar la estructura de la casa.");
            return;
        }

        Alert analysisAlert = new Alert(Alert.AlertType.INFORMATION);
        analysisAlert.setTitle("🔍 Análisis de Estructura BFS");
        analysisAlert.setHeaderText("Análisis de la Casa por Niveles");

        StringBuilder analysisText = new StringBuilder();
        analysisText.append("📊 ANÁLISIS DE ESTRUCTURA DE LA CASA:\n");

        // Mostrar distribución por niveles
        @SuppressWarnings("unchecked")
        Map<Integer, List<Room>> levelRooms = (Map<Integer, List<Room>>) analysis.get("levelRooms");
        int maxLevel = (Integer) analysis.get("maxLevel");

        for (int level = 0; level <= maxLevel; level++) {
            List<Room> rooms = levelRooms.getOrDefault(level, new ArrayList<>());
            String levelDescription;
            if (level == 0) {
                levelDescription = "(Punto de inicio)";
            } else if (level == 1) {
                levelDescription = "(Conectadas directamente)";
            } else {
                levelDescription = String.format("(A %d pasos del inicio)", level);
            }

            analysisText.append(String.format("Nivel %d: %d habitación%s %s\n",
                    level, rooms.size(), rooms.size() == 1 ? "" : "es", levelDescription));
        }

        analysisText.append("\n");
        analysisText.append(String.format("🏗️ Tipo de estructura: %s\n", analysis.get("structureType")));
        analysisText.append(String.format("🎯 Habitación más lejana: Nivel %d (%s)\n",
                analysis.get("farthestLevel"), analysis.get("farthestRoom")));
        analysisText.append(String.format("⚡ Habitaciones de fácil acceso: %d (Niveles 0-2)",
                analysis.get("easyAccessRooms")));

        analysisAlert.setContentText(analysisText.toString());
        analysisAlert.showAndWait();
    }

    /**
     * Displays game controls and objectives in a help dialog.
     *
     * Preconditions:
     * - JavaFX platform is running
     * - Alert system is functional
     *
     * Postconditions:
     * - Information dialog is shown with game instructions
     * - Contains movement controls, actions and game objectives
     */
    private void showHelp() {
        Alert helpAlert = new Alert(Alert.AlertType.INFORMATION);
        helpAlert.setTitle("🎮 Ayuda - Controles del Juego");
        helpAlert.setHeaderText("Controles de Teclado");

        String helpText =
                "🎮 MOVIMIENTO:\n" +
                        "OPTIMO : Movimiento del mouse.\n" +
                        "OPCIONAL : Teclas:\n" +
                        "• W / ↑ - Mover hacia arriba\n" +
                        "• S / ↓ - Mover hacia abajo\n" +
                        "• A / ← - Mover hacia la izquierda\n" +
                        "• D / → - Mover hacia la derecha\n\n" +

                        "🎒 ACCIONES:\n" +
                        "• E - Recoger objeto más cercano\n" +
                        "• I - Ver estadísticas del juego\n" +
                        "• H - Mostrar esta ayuda\n" +
                        "• ESC - Volver al menú principal\n" +
                        "• B - Análisis de estructura de la casa: \n\n" +
                        "- Profunda: Casa con muchos niveles verticales y pocas conexiones por nivel.\n" +
                        "- Ancha: Casa con muchas habitaciones en el mismo nivel y múltiples conexiones.\n" +
                        "- Estrella: Casa con una habitación central conectada a todas las demás.\n" +
                        "- Lineal: Casa con habitaciones conectadas en secuencia, como un pasillo largo.\n" +
                        "- Equilibrada: Casa con distribución uniforme de conexiones entre habitaciones.\n\n" +



                        "🖱️ MOUSE:\n" +
                        "• Click derecho en cuarto - Moverse hacia ese cuarto solo si hay conexion\n" +
                        "• Click derecho en objeto - Recoger objeto\n\n" +

                        "🎯 OBJETIVO:\n" +
                        "• Recolecta al menos 8 objetos\n" +
                        "• Evita a los fantasmas\n" +
                        "• Llega al cuarto final dorado" +
                        "• Ultimo pero no menos importante... Sobrevive!";

        helpAlert.setContentText(helpText);
        helpAlert.showAndWait();
    }


    private VBox createGameUI() {
        VBox rightPanel = new VBox(10);
        rightPanel.setPadding(new Insets(10));
        rightPanel.setPrefWidth(280);
        rightPanel.setStyle("-fx-background-color: #2c3e50; -fx-text-fill: white;");

        // Información del jugador
        Label playerLabel = new Label("👤 JUGADOR");
        playerLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;");

        playerInfoLabel = new Label();
        playerInfoLabel.setStyle("-fx-text-fill: white; -fx-font-size: 12px;");
        playerInfoLabel.setWrapText(true);


        healthBar = new ProgressBar();
        healthBar.setPrefWidth(250);
        healthBar.setStyle("-fx-accent: #e74c3c;");

        // Inventario
        Label inventoryLabel = new Label("🎒 INVENTARIO");
        inventoryLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;");

        inventoryListView = new ListView<>();
        inventoryListView.setPrefHeight(150);
        inventoryListView.setStyle("-fx-background-color: #34495e; -fx-text-fill: white;");
        inventoryListView.setCellFactory(listView -> new ListCell<GameObject>() {
            @Override
            protected void updateItem(GameObject item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText("• " + item.getName());
                    setStyle("-fx-text-fill: white; -fx-background-color: #34495e;");
                }
            }
        });

        // Progreso de objetos
        Label progressLabel = new Label("📋 PROGRESO DE OBJETOS");
        progressLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;");

        ListView<String> progressListView = new ListView<>();
        progressListView.setPrefHeight(100);
        progressListView.setStyle("-fx-background-color: #34495e; -fx-text-fill: white;");
        progressListView.setCellFactory(listView -> new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText(item);
                    if (item.contains("✓")) {
                        setStyle("-fx-text-fill: lightgreen; -fx-background-color: #34495e;");
                    } else if (item.contains("✗")) {
                        setStyle("-fx-text-fill: lightcoral; -fx-background-color: #34495e;");
                    } else {
                        setStyle("-fx-text-fill: white; -fx-background-color: #34495e;");
                    }
                }
            }
        });

        // Controles
        Label controlsLabel = new Label("🎮 CONTROLES");
        controlsLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;");

        VBox controlsBox = new VBox(3);
        controlsBox.getChildren().addAll(
                new Label("• WASD / Flechas - Mover"),
                new Label("• E - Recoger objeto"),
                new Label("• I - Estadísticas"),
                new Label("• H - Ayuda"),
                new Label("• ESC - Menú principal"),
                new Label("• B - Ver estructura de la casa")
        );
        controlsBox.getChildren().forEach(node ->
                ((Label)node).setStyle("-fx-text-fill: lightgray; -fx-font-size: 10px;"));

        // Log del juego
        Label logLabel = new Label("📜 LOG DEL JUEGO");
        logLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;");

        gameLogArea = new TextArea();
        gameLogArea.setEditable(false);
        gameLogArea.setPrefRowCount(6);
        gameLogArea.setWrapText(true);
        gameLogArea.setStyle("-fx-control-inner-background: #34495e; -fx-text-fill: white;");

        // Botones
        Button statsButton = new Button("📊 Estadísticas (I)");
        statsButton.setPrefWidth(250);
        statsButton.setStyle("-fx-background-color: #3aa3ec; -fx-text-fill: white;");
        statsButton.setOnAction(e -> showGameStats());

        Button helpButton = new Button("❓ Ayuda (H)");
        helpButton.setPrefWidth(250);
        helpButton.setStyle("-fx-background-color: #9b59b6; -fx-text-fill: white;");
        helpButton.setOnAction(e -> showHelp());

        rightPanel.getChildren().addAll(
                playerLabel, playerInfoLabel,
                new Separator(),
                inventoryLabel, inventoryListView,
                new Separator(),
                progressLabel, progressListView,
                new Separator(),
                controlsLabel, controlsBox,
                new Separator(),
                logLabel, gameLogArea,
                new Separator(),
                statsButton, helpButton
        );

        this.progressListView = progressListView;

        return rightPanel;
    }
    /**
     * Starts the main game loop using an AnimationTimer.
     * This loop runs approximately at 60 frames per second, updating and rendering the game state.
     */
    private void startGameLoop() {
        gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (now - lastUpdateTime >= 16_000_000) { // ~60 FPS
                    updateGame();
                    renderGame();
                    lastUpdateTime = now;
                }
            }
        };
        gameLoop.start();
    }

    /**
     * Updates the current game state.
     * Processes player movement, checks for ghost attacks periodically,
     * and updates the user interface if the game is running and the player is alive.
     */
    private void updateGame() {
        if (!gameStarted || gameEngine.getPlayer() == null) return;

        // Process movement keys
        processMovementKeys();

        // Ghosts in the player's room attack once per second, whatever the frame rate
        long now = System.currentTimeMillis();
        if (now - lastGhostAttackTime >= GHOST_ATTACK_INTERVAL_MS) {
            lastGhostAttackTime = now;
            checkGhostAttacks();
        }

        updateUI();
    }

    /**
     * Checks if there are any active ghosts in the player's current room.
     * If a ghost is present and active, it performs an attack on the player.
     * If the player's health reaches zero, triggers a game over event and schedules a restart.
     */
    private void checkGhostAttacks() {
        Player player = gameEngine.getPlayer();
        if (player == null || !player.isAlive()) return;

        Room currentRoom = player.getCurrentRoom();
        if (currentRoom == null) return;

        // Check for ghosts in the current room
        for (Ghost ghost : gameEngine.getGhosts()) {
            if (ghost.getCurrentRoom() != null &&
                    ghost.getCurrentRoom().equals(currentRoom) &&
                    ghost.isActive()) {

                // Ghost attacks
                int damage = ghost.getDamage();
                player.takeDamage(damage);

                onGameEvent("¡" + ghost.getName() + " te ataca! -" + damage + " vida");
                onGameEvent("Vida: " + player.getHealth() + "/" + player.getMaxHealth());

                if (!player.isAlive()) {
                    onGameEvent("¡Has muerto!");
                    gameStarted = false;
                    gameEngine.restartGame();

                    // Show the result after 3 seconds without blocking the JavaFX thread;
                    // showAndWait is not allowed inside an animation, so the dialog runs in a later pulse
                    PauseTransition pause = new PauseTransition(Duration.seconds(3));
                    pause.setOnFinished(e -> Platform.runLater(this::showDeathDialog));
                    pause.play();
                    return;
                }

                break; // Only one attack per frame
            }
        }
    }
    private void updateUI() {
        Player player = gameEngine.getPlayer();
        if (player == null) return;

        // Actualizar información del jugador
        playerInfoLabel.setText(String.format(
            "Nombre: %s\nPuntuación: %d\nObjetos: %d/%d\nCuarto: %s",
            player.getName(),
            player.getScore(),
            player.getInventory().size(),
            gameEngine.getRequiredObjectsToWin(),
            player.getCurrentRoom() != null ? player.getCurrentRoom().getName() : "N/A"
        ));

        // Actualizar barra de vida
        healthBar.setProgress((double) player.getHealth() / player.getMaxHealth());

        // Actualizar inventario
        inventoryListView.getItems().clear();
        inventoryListView.getItems().addAll(player.getInventory());

        // Actualizar progreso de objetos
        if (progressListView != null) {
            progressListView.getItems().clear();

            Map<String, Integer> progress = gameEngine.getObjectProgress();
            String[] importantTypes = {"KEY", "ARTIFACT", "CRYSTAL", "TREASURE", "POTION", "SCROLL", "TOOL", "BOOK"};

            for (String type : importantTypes) {
                int have = progress.getOrDefault(type, 0);
                int needed = (type.equals("KEY") || type.equals("ARTIFACT") ||
                             type.equals("CRYSTAL") || type.equals("TREASURE")) ? 2 : 1;

                String status = have >= needed ? "✓" : "✗";
                String color = have >= needed ? "Completo" : "Falta";
                progressListView.getItems().add(String.format("%s %s: %d/%d", status, type, have, needed));
            }

            List<String> missing = gameEngine.getMissingObjectTypes();
            if (!missing.isEmpty()) {
                progressListView.getItems().add("--- OBJETOS FALTANTES ---");
                for (String missingType : missing) {
                    progressListView.getItems().add("⚠️ Necesitas: " + missingType);
                }
            }
        }
    }

    private void renderGame() {
        if (!gameStarted) return;

        gc.clearRect(0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);

        gc.drawImage(backgroundImage, 0, 0, CANVAS_WIDTH, CANVAS_HEIGHT);

        drawConnections();

        drawRooms();

        drawObjects();

        drawGhosts();

        drawPlayer();

    }

    private void drawConnections() {
        if (gameEngine.getPlayer() == null || gameEngine.getPlayer().getCurrentRoom() == null) {
            return;
        }

        Room currentRoom = gameEngine.getPlayer().getCurrentRoom();
        Point2D currentPos = roomPositions.get(currentRoom);

        if (currentPos == null) return;

        gc.setStroke(Color.YELLOW);
        gc.setLineWidth(3);

        List<Room> adjacentRooms = gameEngine.getHouseGraph().getAdjacent(currentRoom);

        for (Room adjacentRoom : adjacentRooms) {
            Point2D adjacentPos = roomPositions.get(adjacentRoom);
            if (adjacentPos != null) {
                gc.strokeLine(currentPos.x, currentPos.y, adjacentPos.x, adjacentPos.y);

                double angle = Math.atan2(adjacentPos.y - currentPos.y, adjacentPos.x - currentPos.x);
                double arrowLength = 12;
                double arrowAngle = Math.PI / 6;

                double endX = adjacentPos.x - Math.cos(angle) * (ROOM_SIZE/2);
                double endY = adjacentPos.y - Math.sin(angle) * (ROOM_SIZE/2);

                double arrowX1 = endX - arrowLength * Math.cos(angle - arrowAngle);
                double arrowY1 = endY - arrowLength * Math.sin(angle - arrowAngle);
                double arrowX2 = endX - arrowLength * Math.cos(angle + arrowAngle);
                double arrowY2 = endY - arrowLength * Math.sin(angle + arrowAngle);

                gc.strokeLine(endX, endY, arrowX1, arrowY1);
                gc.strokeLine(endX, endY, arrowX2, arrowY2);
            }
        }

    }
    private void drawRooms() {
        for (Map.Entry<Room, Point2D> entry : roomPositions.entrySet()) {
            Room room = entry.getKey();
            Point2D pos = entry.getValue();

            Image roomImage = roomImages.get(room.getType().name());
            if (roomImage == null) {
                roomImage = roomImages.get("LIVING_ROOM"); // Imagen por defecto
            }

            gc.drawImage(roomImage, pos.x - ROOM_SIZE/2, pos.y - ROOM_SIZE/2, ROOM_SIZE, ROOM_SIZE);

            if (room.isBlocked()) {
                gc.setFill(Color.RED.deriveColor(0, 1, 1, 0.5));
                gc.fillRect(pos.x - ROOM_SIZE/2, pos.y - ROOM_SIZE/2, ROOM_SIZE, ROOM_SIZE);
                gc.setFill(Color.WHITE);
                gc.setFont(Font.font("Arial", FontWeight.BOLD, 12));
                gc.fillText("🔒", pos.x - 6, pos.y + 4);
            }

            if (room.hasGhost()) {
                double alpha = 0.3 + 0.3 * Math.sin(System.currentTimeMillis() * 0.01);
                gc.setFill(Color.PURPLE.deriveColor(0, 1, 1, alpha));
                gc.fillRect(pos.x - ROOM_SIZE/2, pos.y - ROOM_SIZE/2, ROOM_SIZE, ROOM_SIZE);
            }

            if (room.equals(selectedRoom)) {
                gc.setStroke(Color.YELLOW);
                gc.setLineWidth(3);
                gc.strokeRect(pos.x - ROOM_SIZE/2 - 2, pos.y - ROOM_SIZE/2 - 2, ROOM_SIZE + 4, ROOM_SIZE + 4);
            }

            gc.setFill(Color.WHITE);
            gc.setFont(Font.font("Arial", FontWeight.BOLD, 8));
            String roomName = room.getName();
            if (roomName.length() > 15) {
                roomName = roomName.substring(0, 15) + "...";
            }
            double textWidth = roomName.length() * 4;
            gc.fillText(roomName, pos.x - textWidth/2, pos.y + ROOM_SIZE/2 + 12);
        }
    }
    private void drawObjects() {
        for (Map.Entry<Room, Point2D> entry : roomPositions.entrySet()) {
            Room room = entry.getKey();
            Point2D roomPos = entry.getValue();
            List<GameObject> objects = room.getObjects();
            for (int i = 0; i < objects.size(); i++) {
                GameObject obj = objects.get(i);
                double angle = (2 * Math.PI * i) / Math.max(1, objects.size());
                double objX = roomPos.x + Math.cos(angle) * (ROOM_SIZE/2 + 15);
                double objY = roomPos.y + Math.sin(angle) * (ROOM_SIZE/2 + 15);
                Image objImage = objectImages.get(obj.getType().name());
                if (objImage == null) {
                    objImage = objectImages.get("KEY"); // Imagen por defecto
                }
                double floatOffset = Math.sin(System.currentTimeMillis() * 0.005 + i) * 2;
                objY += floatOffset;
                gc.drawImage(objImage, objX - OBJECT_SIZE/2, objY - OBJECT_SIZE/2, OBJECT_SIZE, OBJECT_SIZE);
                gc.setFill(Color.YELLOW.deriveColor(0, 1, 1, 0.3));
                gc.fillOval(objX - OBJECT_SIZE/2 - 1, objY - OBJECT_SIZE/2 - 1, OBJECT_SIZE + 2, OBJECT_SIZE + 2);
            }
        }
    }

    private void drawGhosts() {
        Player player = gameEngine.getPlayer();
        if (player == null) return;
        for (Ghost ghost : gameEngine.getGhosts()) {
            Room ghostRoom = ghost.getCurrentRoom();
            if (ghostRoom != null && roomPositions.containsKey(ghostRoom)) {
                Point2D roomPos = roomPositions.get(ghostRoom);
                double ghostX = roomPos.x + Math.sin(System.currentTimeMillis() * 0.003) * 8;
                double ghostY = roomPos.y + Math.cos(System.currentTimeMillis() * 0.002) * 4;

                gc.setGlobalAlpha(0.8);
                gc.drawImage(ghostImages[ghost.getCurrentImageIndex()], ghostX - PLAYER_SIZE/2, ghostY - PLAYER_SIZE/2, PLAYER_SIZE, PLAYER_SIZE);
                gc.setGlobalAlpha(1.0);
                gc.setFill(Color.RED);
                gc.setFont(Font.font("Arial", FontWeight.BOLD, 8));
                String ghostName = ghost.getName();
                if (ghostName.length() > 12) {
                    ghostName = ghostName.substring(0, 12) + "...";
                }
                double nameWidth = ghostName.length() * 4;
                gc.fillText(ghostName, ghostX - nameWidth/2, ghostY - 20);

                if (player.getCurrentRoom().equals(ghostRoom)) {
                    double pulseAlpha = 0.3 + 0.3 * Math.sin(System.currentTimeMillis() * 0.02);
                    gc.setFill(Color.RED.deriveColor(0, 1, 1, pulseAlpha));
                    gc.fillOval(ghostX - 20, ghostY - 20, 40, 40);
                    gc.setFill(Color.WHITE);
                    gc.setFont(Font.font("Arial", FontWeight.BOLD, 10));
                    gc.fillText("¡PELIGRO!", ghostX - 25, ghostY + 35);
                }
            }
        }
    }

    private void drawPlayer() {
        Player player = gameEngine.getPlayer();
        if (player == null || player.getCurrentRoom() == null) return;

        Point2D roomPos = roomPositions.get(player.getCurrentRoom());
        if (roomPos == null) return;

        gc.drawImage(playerImage, roomPos.x - PLAYER_SIZE/2, roomPos.y - PLAYER_SIZE/2, PLAYER_SIZE, PLAYER_SIZE);

        double healthPercent = (double) player.getHealth() / player.getMaxHealth();
        double barWidth = 40; 
        double barHeight = 6;
        double barX = roomPos.x - barWidth/2;
        double barY = roomPos.y - 35; // Más separado del jugador

        gc.setFill(Color.BLACK);
        gc.fillRect(barX - 1, barY - 1, barWidth + 2, barHeight + 2);

        gc.setFill(Color.DARKRED);
        gc.fillRect(barX, barY, barWidth, barHeight);

        Color healthColor;
        if (healthPercent > 0.6) {
            healthColor = Color.LIME;
        } else if (healthPercent > 0.3) {
            healthColor = Color.YELLOW;
        } else {
            healthColor = Color.RED;
        }

        gc.setFill(healthColor);
        gc.fillRect(barX, barY, barWidth * healthPercent, barHeight);

        gc.setStroke(Color.WHITE);
        gc.setLineWidth(2);
        gc.strokeRect(barX, barY, barWidth, barHeight);
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 10));
        String healthText = player.getHealth() + "/" + player.getMaxHealth();
        double healthTextWidth = healthText.length() * 5;
        gc.fillText(healthText, barX + (barWidth - healthTextWidth)/2, barY - 3);

        gc.setFill(Color.CYAN);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        String playerName = player.getName();
        double nameWidth = playerName.length() * 6;
        gc.fillText(playerName, roomPos.x - nameWidth/2, barY - 15);

        gc.setStroke(Color.CYAN);
        gc.setLineWidth(3);
        double pulseSize = 3 + 2 * Math.sin(System.currentTimeMillis() * 0.01);
        gc.strokeOval(roomPos.x - ROOM_SIZE/2 - pulseSize, roomPos.y - ROOM_SIZE/2 - pulseSize,
                ROOM_SIZE + 2*pulseSize, ROOM_SIZE + 2*pulseSize);
    }


    /**
     * Handles mouse click events on the canvas.
     * Detects clicks on rooms or game objects and triggers the corresponding action.
     *
     * @param event The mouse event containing the click coordinates.
     *
     * @pre The game must be started and the canvas must be interactive.
     * @post If a room is clicked, handleRoomClick is triggered. If an object is clicked, handleObjectClick is triggered.
     */
    private void handleCanvasClick(MouseEvent event) {
        if (!gameStarted) return;

        double clickX = event.getX();
        double clickY = event.getY();

        // Verificar click en cuartos
        Room clickedRoom = getRoomAt(clickX, clickY);
        if (clickedRoom != null) {
            handleRoomClick(clickedRoom);
            return;
        }

        // Verificar click en objetos
        GameObject clickedObject = getObjectAt(clickX, clickY);
        if (clickedObject != null) {
            handleObjectClick(clickedObject);
        }
    }

    /**
     * Updates the currently highlighted room as the mouse moves over the canvas.
     *
     * @param event The mouse event containing the current cursor coordinates.
     *
     * @pre The canvas must be interactive and room positions initialized.
     * @post The `selectedRoom` variable is updated with the room under the cursor, or null if none.
     */
    private void handleCanvasMouseMove(MouseEvent event) {
        double mouseX = event.getX();
        double mouseY = event.getY();

        // Actualizar cuarto seleccionado para highlight
        selectedRoom = getRoomAt(mouseX, mouseY);
    }

    /**
     * Retrieves the room located at the given coordinates, if any.
     *
     * @param x The x-coordinate of the point.
     * @param y The y-coordinate of the point.
     * @return The Room object at the coordinates, or null if no room is found.
     *
     * @pre Room positions must be initialized and valid.
     * @post No state is modified. Returns a matching room or null.
     */
    private Room getRoomAt(double x, double y) {
        for (Map.Entry<Room, Point2D> entry : roomPositions.entrySet()) {
            Point2D pos = entry.getValue();
            double distance = Math.sqrt(Math.pow(x - pos.x, 2) + Math.pow(y - pos.y, 2));
            if (distance <= ROOM_SIZE / 2) {
                return entry.getKey();
            }
        }
        return null;
    }
    /**
     * Returns the GameObject located at the given screen coordinates, if any.
     * Objects are positioned in a circle around their room's center.
     *
     * @param x The x-coordinate of the click.
     * @param y The y-coordinate of the click.
     * @return The GameObject clicked, or null if none found.
     *
     * @pre Room positions and their associated objects must be initialized.
     * @post No state is modified. Returns the GameObject found at the coordinates or null.
     */
    private GameObject getObjectAt(double x, double y) {
        for (Map.Entry<Room, Point2D> entry : roomPositions.entrySet()) {
            Room room = entry.getKey();
            Point2D roomPos = entry.getValue();

            List<GameObject> objects = room.getObjects();
            for (int i = 0; i < objects.size(); i++) {
                GameObject obj = objects.get(i);

                double angle = (2 * Math.PI * i) / Math.max(1, objects.size());
                double objX = roomPos.x + Math.cos(angle) * (ROOM_SIZE/2 + 15);
                double objY = roomPos.y + Math.sin(angle) * (ROOM_SIZE/2 + 15);

                double distance = Math.sqrt(Math.pow(x - objX, 2) + Math.pow(y - objY, 2));
                if (distance <= OBJECT_SIZE) {
                    return obj;
                }
            }
        }
        return null;
    }
    private void handleRoomClick(Room room) {
        Player player = gameEngine.getPlayer();
        if (player == null) return;

        Room currentRoom = player.getCurrentRoom();
        if (room.equals(currentRoom)) {
            onGameEvent("Ya estás en este cuarto.");
            return;
        }

        // Verificar si es un cuarto adyacente
        List<Room> adjacentRooms = gameEngine.getHouseGraph().getAdjacent(currentRoom);
        if (adjacentRooms.contains(room)) {
            gameEngine.movePlayer(room);
        } else {
            onGameEvent("No puedes moverte directamente a ese cuarto. Debe ser adyacente.");
        }
    }

    private void handleObjectClick(GameObject object) {
        gameEngine.collectObject(object);
    }

    private void showGameStats() {
        Alert statsAlert = new Alert(Alert.AlertType.INFORMATION);
        statsAlert.setTitle("📊 Estadísticas del Juego");
        statsAlert.setHeaderText("Información del Grafo y Progreso");

        String stats = String.format(
                "🏗️ Implementación del Grafo: %s\n" +
                        "🏠 Número de Cuartos (Vértices): %d\n" +
                        "🔗 Número de Conexiones (Aristas): %d\n" +
                        "🎒 Objetos Recolectados: %d\n" +
                        "🎯 Objetos Requeridos para Ganar: %d\n" +
                        "❤️ Vida Actual: %d/%d\n" +
                        "⭐ Puntuación: %d\n" +
                        "👻 Fantasmas Activos: %d",
                gameEngine.getHouseGraph().getClass().getSimpleName(),
                gameEngine.getHouseGraph().getVertexCount(),
                gameEngine.getHouseGraph().getEdgeCount(),
                gameEngine.getPlayer().getInventory().size(),
                gameEngine.getRequiredObjectsToWin(),
                gameEngine.getPlayer().getHealth(),
                gameEngine.getPlayer().getMaxHealth(),
                gameEngine.getPlayer().getScore(),
                gameEngine.getGhosts().size()
        );

        statsAlert.setContentText(stats);
        statsAlert.showAndWait();
    }

    /**
     * Stops the game loop and the ghosts of the current game, if any.
     */
    private void endCurrentGame() {
        gameStarted = false;
        if (gameLoop != null) {
            gameLoop.stop();
            gameLoop = null;
        }
        gameEngine.stopGame();
    }

    /**
     * Called by JavaFX when the window closes: stops the ghosts so the program exits.
     */
    @Override
    public void stop() {
        endCurrentGame();
    }

    @Override
    public void onGameEvent(String message) {
        Platform.runLater(() -> {
            gameLogArea.appendText(message + "\n");
            gameLogArea.setScrollTop(Double.MAX_VALUE);

            // Verificar fin del juego: solo una vez, y solo cuando el jugador llegó a la salida.
            // La muerte se maneja en checkGhostAttacks y volver al menú no es un fin de juego.
            Player player = gameEngine.getPlayer();
            if (gameStarted && !gameEngine.isGameRunning() && player != null && player.isAlive()
                    && gameEngine.getFinalRoom().equals(player.getCurrentRoom())) {
                gameStarted = false;
                if (gameLoop != null) {
                    gameLoop.stop();
                }
                showGameOverDialog();
            }
        });
    }
    private void showDeathDialog() {
        Alert deathAlert = new Alert(Alert.AlertType.CONFIRMATION);
        deathAlert.setTitle("💀 Has Muerto");
        deathAlert.setHeaderText("¡Los fantasmas te han derrotado!");

        Map<String, Object> analysis = gameEngine.getGameAnalysis();

        String deathStats = String.format(
                "📊 ESTADÍSTICAS DE TU INTENTO:\n\n" +
                        "⏱️ Tiempo jugado: %.1f segundos\n" +
                        "🎒 Objetos minimos para escapar recolectados: %d/%d\n" +
                        "❌ Objetos faltantes para escapar: %d\n",
                (Long) analysis.get("gameDuration") / 1000.0,
                (Integer) analysis.get("objectsCollected"),
                (Integer) analysis.get("objectsRequired"),
                (Integer) analysis.get("objectsMissing")
        );

        deathAlert.setContentText(deathStats);

        ButtonType restartButton = new ButtonType("🔄 Reintentar");
        ButtonType menuButton = new ButtonType("🏠 Menú Principal");

        deathAlert.getButtonTypes().setAll(restartButton, menuButton);

        Optional<ButtonType> result = deathAlert.showAndWait();

        if (result.isPresent()) {
            if (result.get() == restartButton) {
                // Reiniciar con la misma configuración
                boolean useAdjacencyList = gameEngine.getHouseGraph() instanceof AdjacencyListGraph;
                startGame(useAdjacencyList);
            } else {
                gameStarted = false;
                if (gameLoop != null) {
                    gameLoop.stop();
                }
                showMainMenu();
            }
        }
    }

    /**
     * Displays the final results and performance analysis if the player has won or reached the end.
     * Includes detailed stats and comparison to optimal path using Dijkstra’s algorithm.
     *
     * @pre The game must be over, and the player must be in the final room or dead. Game analysis must be available.
     * @post A dialog with the game's summary and player’s path is shown. The game state is set to not running.
     */
    private void showGameOverDialog() {
        Alert gameOverAlert = new Alert(Alert.AlertType.INFORMATION);
        gameOverAlert.setTitle("🎮 Fin del Juego");

        Player player = gameEngine.getPlayer();
        Map<String, Object> analysis = gameEngine.getGameAnalysis();

        if (player.isAlive() && player.getCurrentRoom().equals(gameEngine.getFinalRoom())) {
            gameOverAlert.setHeaderText("🎉 ¡Felicidades! Has Escapado");

            // Análisis completo del recorrido
            List<Room> playerPath = gameEngine.getPlayerPath();
            List<Room> optimalPath = gameEngine.getOptimalPath();

            StringBuilder pathAnalysis = new StringBuilder();
            pathAnalysis.append("📊 ANÁLISIS COMPLETO DEL RECORRIDO:\n\n");

            // Estadísticas básicas
            pathAnalysis.append(String.format(
                    "⭐ Puntuación Final: %d\n" +
                            "🎒 Objetos Recolectados: %d/%d\n" +
                            "❤️ Vida Restante: %d/%d\n" +
                            "⏱️ Tiempo Total: %.1f segundos\n\n",
                    player.getScore(),
                    (Integer) analysis.get("objectsCollected"),
                    (Integer) analysis.get("objectsRequired"),
                    player.getHealth(),
                    player.getMaxHealth(),
                    (Long) analysis.get("gameDuration") / 1000.0
            ));

            // Análisis del recorrido
            pathAnalysis.append("🗺️ ANÁLISIS DEL RECORRIDO:\n");
            pathAnalysis.append(String.format(
                    "• Tu recorrido: %d pasos\n" +
                            "• Recorrido óptimo: %d pasos\n" +
                            "• Eficiencia: %.1f%%\n" +
                            "• Cuartos únicos visitados: %d/%d\n\n",
                    (Integer) analysis.get("playerPathLength"),
                    (Integer) analysis.get("optimalPathLength"),
                    (Double) analysis.get("efficiency"),
                    (Integer) analysis.get("uniqueRoomsVisited"),
                    (Integer) analysis.get("totalRooms")
            ));

            // Mostrar caminos
            pathAnalysis.append("🚶 TU CAMINO:\n");
            for (int i = 0; i < Math.min(playerPath.size(), 10); i++) {
                pathAnalysis.append("  ").append(i + 1).append(". ").append(playerPath.get(i).getName()).append("\n");
            }
            if (playerPath.size() > 10) {
                pathAnalysis.append("  ... (").append(playerPath.size() - 10).append(" pasos más)\n");
            }

            pathAnalysis.append("\n🎯 CAMINO ÓPTIMO (Dijkstra):\n");
            for (int i = 0; i < optimalPath.size(); i++) {
                pathAnalysis.append("  ").append(i + 1).append(". ").append(optimalPath.get(i).getName()).append("\n");
            }

            // Algoritmos utilizados
            pathAnalysis.append(String.format(
                    "\n🔬 ALGORITMOS UTILIZADOS:\n" +
                            "• Implementación: %s\n" +
                            "• Dijkstra para camino óptimo\n" +
                            "• BFS/DFS para exploración\n" +
                            "• Análisis de eficiencia de recorrido",
                    analysis.get("graphImplementation")
            ));

            gameOverAlert.setContentText(pathAnalysis.toString());

        } else {
            gameOverAlert.setHeaderText("💀 Game Over");
            gameOverAlert.setContentText("Has perdido. ¡Inténtalo de nuevo!");
        }

        gameOverAlert.showAndWait();
        gameStarted = false;
        showMainMenu();
    }


    /**
     * Represents a simple 2D point with x and y coordinates.
     */
    private static class Point2D {
        public final double x, y;

        /**
         * Constructs a 2D point with specified coordinates.
         *
         * @param x The x-coordinate.
         * @param y The y-coordinate.
         */
        public Point2D(double x, double y) {
            this.x = x;
            this.y = y;
        }
    }
}