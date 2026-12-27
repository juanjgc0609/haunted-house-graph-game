package com.escapecasaembrujada.controller;

import com.escapecasaembrujada.model.*;
import com.escapecasaembrujada.structures.*;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Main game engine that handles all the core game logic and flow control
 * for the haunted house escape experience.
 *
 * Responsibilities:
 * - Initializes the game map as a graph (adjacency list or matrix).
 * - Creates rooms, player, ghosts, and controls game progression.
 * - Manages ghost threads and player state.
 * - Tracks player path and determines win conditions.
 *
 * Preconditions:
 * - Room, Player, Ghost, and supporting model classes are properly defined.
 * - Graph structure (AdjacencyListGraph or AdjacencyMatrixGraph) is functional.
 *
 * Postconditions:
 * - Game is initialized with a graph of connected rooms and active ghost threads.
 * - Player can move, collect objects, and interact with the environment.
 * - Game state is updated in response to events.
 */
public class GameEngine {

    private Graph<Room> houseGraph;
    private Player player;
    private List<Ghost> ghosts;
    private List<Thread> ghostThreads;
    private Room entrance;
    private Room finalRoom;
    private int requiredObjectsToWin;
    private volatile boolean gameRunning;
    private Random random;
    private List<GameEventListener> listeners;
    private List<Room> playerPath;
    private long gameStartTime;

    /**
     * Constructs a new instance of the GameEngine.
     * Initializes required lists and flags.
     */
    public GameEngine() {
        this.ghosts = new CopyOnWriteArrayList<>();
        this.ghostThreads = new ArrayList<>();
        this.random = new Random();
        // Ghost threads notify listeners while the interface may be adding or removing them
        this.listeners = new CopyOnWriteArrayList<>();
        this.gameRunning = false;
        this.requiredObjectsToWin = 8; // Minimum number of objects to win
        this.playerPath = new ArrayList<>();
    }

    /**
     * Initializes and starts a new game session.
     *
     * @param useAdjacencyList If true, uses adjacency list graph; otherwise uses adjacency matrix.
     */
    public void initializeGame(boolean useAdjacencyList) {
        // A new game must not keep the ghosts of the previous one
        stopGame();
        ghosts.clear();

        // Create the graph based on chosen structure
        if (useAdjacencyList) {
            houseGraph = new AdjacencyListGraph<>();
        } else {
            houseGraph = new AdjacencyMatrixGraph<>(100); // Max 100 rooms
        }

        generateHouse();
        createPlayer();
        gameStartTime = System.currentTimeMillis();
        playerPath.clear();
        if (player.getCurrentRoom() != null) {
            playerPath.add(player.getCurrentRoom());
        }
        createGhosts();
        gameRunning = true;
        startGhostThreads();
    }

    /**
     * Generates all rooms in the haunted house and inserts them into the graph.
     * Adds initial objects to some rooms with a 40% probability.
     */
    private void generateHouse() {
        List<Room> rooms = new ArrayList<>();

        // Create a special entrance room
        entrance = new Room("R001", "Entrada Principal", "La entrada a la casa embrujada", RoomType.ENTRANCE);
        rooms.add(entrance);

        // Auto-generate remaining rooms with random types and optional objects
        for (int i = 2; i <= 55; i++) {
            String id = String.format("R%03d", i);
            RoomType type = getRandomRoomType();
            String name = type.getDisplayName() + " " + (i - 1);
            Room room = new Room(id, name, type.getDescription(), type);

            // Random chance to add an object to the room
            if (random.nextDouble() < 0.4) {
                GameObject obj = createRandomObject(i);
                room.addObject(obj);
            }

            rooms.add(room);
        }

        finalRoom = new Room("R999", "Salida Final", "La salida de la casa embrujada", RoomType.FINAL_ROOM);
        rooms.add(finalRoom);

        // Agregar todos los cuartos al grafo
        for (Room room : rooms) {
            houseGraph.addVertex(room);
        }

        // Crear conexiones (50+ aristas)
        createRoomConnections(rooms);

        ensureEnoughObjects(rooms);

        // Configurar algunos cuartos como bloqueados
        setupBlockedRooms(rooms);


    }


    /**
     * Returns a randomly selected RoomType from the available types.
     *
     * @return A randomly selected RoomType.
     */
    private RoomType getRandomRoomType() {
        RoomType[] types = {RoomType.LIVING_ROOM, RoomType.KITCHEN, RoomType.BEDROOM,
                RoomType.BATHROOM, RoomType.BASEMENT, RoomType.ATTIC,
                RoomType.LIBRARY, RoomType.DINING_ROOM, RoomType.CORRIDOR,
                RoomType.CLOSET, RoomType.STORAGE};
        return types[random.nextInt(types.length)];
    }

    /**
     * Creates a new GameObject with random ObjectType and the specified index.
     *
     * @param index The index used to generate the object's ID and name. Must be non-negative.
     * @return A newly created GameObject with random type and formatted ID.
     */
    private GameObject createRandomObject(int index) {
        ObjectType[] types = ObjectType.values();
        ObjectType type = types[random.nextInt(types.length)];
        String id = "OBJ" + String.format("%03d", index);
        String name = type.getDisplayName() + " " + index;
        return new GameObject(id, name, type.getDescription(), type);
    }

    /**
     * Creates weighted connections between rooms to form a graph of the house.
     *
     * @param rooms List of Room objects to connect. Must contain at least 3 rooms.
     *              The second-to-last room will be connected to the finalRoom with weight 10.0.
     */
    private void createRoomConnections(List<Room> rooms) {
        for (int i = 1; i < rooms.size() - 1; i++) {
            int parentIndex = random.nextInt(i);
            double weight = 1.0 + random.nextDouble() * 4.0;
            houseGraph.addEdge(rooms.get(parentIndex), rooms.get(i), weight);
        }

        int additionalEdges = 50 - (rooms.size() - 2);
        for (int i = 0; i < additionalEdges; i++) {
            Room room1 = rooms.get(random.nextInt(rooms.size() - 1));
            Room room2 = rooms.get(random.nextInt(rooms.size() - 1));

            if (!room1.equals(room2) && !houseGraph.hasEdge(room1, room2)) {
                double weight = 1.0 + random.nextDouble() * 4.0;
                houseGraph.addEdge(room1, room2, weight);
            }
        }

        Room penultimateRoom = rooms.get(rooms.size() - 2);
        houseGraph.addEdge(penultimateRoom, finalRoom, 10.0);
    }

    /**
     * Adds objects to random ordinary rooms until the house holds enough objects to open the exit.
     *
     * @param rooms All rooms; the first is the entrance and the last the exit.
     */
    private void ensureEnoughObjects(List<Room> rooms) {
        int total = rooms.stream().mapToInt(r -> r.getObjects().size()).sum();
        int next = 1000;
        while (total < requiredObjectsToWin) {
            Room room = rooms.get(1 + random.nextInt(rooms.size() - 2));
            room.addObject(createRandomObject(next++));
            total++;
        }
    }

    /**
     * Blocks the rooms at positions 10 to 19. Each one requires an object that lies in a room the
     * player can reach from the entrance without crossing a blocked room, so every game can be won.
     *
     * @param rooms List of Room objects. Must contain at least 20 rooms.
     */
    private void setupBlockedRooms(List<Room> rooms) {
        List<Room> toBlock = rooms.subList(10, 20);
        Set<Room> blocked = new HashSet<>(toBlock);

        List<GameObject> reachableObjects = new ArrayList<>();
        for (Room room : roomsReachableAvoiding(blocked)) {
            reachableObjects.addAll(room.getObjects());
        }
        if (reachableObjects.isEmpty()) {
            return;
        }

        for (Room room : toBlock) {
            room.setBlocked(true);
            room.setRequiredObjectToUnlock(reachableObjects.get(random.nextInt(reachableObjects.size())).getId());
        }
    }

    /**
     * Rooms reachable from the entrance by BFS without entering any room of the given set.
     */
    private Set<Room> roomsReachableAvoiding(Set<Room> forbidden) {
        Set<Room> visited = new HashSet<>();
        Deque<Room> queue = new ArrayDeque<>();
        visited.add(entrance);
        queue.add(entrance);
        while (!queue.isEmpty()) {
            Room current = queue.poll();
            for (Room next : houseGraph.getAdjacent(current)) {
                if (!forbidden.contains(next) && visited.add(next)) {
                    queue.add(next);
                }
            }
        }
        return visited;
    }

    /**
     * Initializes the player and places them in the entrance room.
     * The adjacency list keeps its vertices in a hash map, so the entrance is taken from its own field
     * and not from the order of the vertices.
     */
    private void createPlayer() {
        player = new Player("Yack");
        player.setCurrentRoom(entrance);
    }

    /**
     * Creates 5 ghosts with unique names and randomized attributes, and adds them to the game.
     */
    private void createGhosts() {
        String[] ghostNames = {"Espíritu Errante", "Sombra Nocturna", "Alma en Pena",
                "Fantasma Vengativo", "Espectro Antiguo"};

        for (int i = 0; i < 5; i++) {
            Ghost ghost = new Ghost("G" + (i + 1), ghostNames[i], 15 + random.nextInt(10), this);
            ghosts.add(ghost);
        }
    }

    /**
     * Starts a separate thread for each ghost in the game to simulate autonomous movement or actions.
     */
    private void startGhostThreads() {
        for (Ghost ghost : ghosts) {
            Thread ghostThread = new Thread(ghost, "ghost-" + ghost.getId());
            // Daemon threads let the program exit when the window closes
            ghostThread.setDaemon(true);
            ghostThreads.add(ghostThread);
            ghostThread.start();
        }
    }

    /**
     * Attempts to move the player to the specified destination room.
     * Checks for valid paths, blocked rooms, required objects, and final room conditions.
     *
     * @param destination The room the player wants to move to. Must not be null.
     * @return true if the move was successful; false otherwise.
     */
    public boolean movePlayer(Room destination) {
        if (!gameRunning || !player.isAlive()) {
            return false;
        }

        Room currentRoom = player.getCurrentRoom();

        if (!houseGraph.hasEdge(currentRoom, destination)) {
            notifyListeners("No hay conexión directa a ese cuarto.");
            return false;
        }

        if (destination.isBlocked()) {
            String requiredObject = destination.getRequiredObjectToUnlock();
            if (requiredObject != null) {
                boolean hasRequiredObject = player.getInventory().stream()
                        .anyMatch(obj -> obj.getId().equals(requiredObject) ||
                                obj.getType().name().equals("KEY"));

                if (!hasRequiredObject) {
                    notifyListeners("El cuarto está bloqueado. Necesitas una llave o el objeto: " + requiredObject);
                    return false;
                } else {
                    destination.setBlocked(false);
                    notifyListeners("Has desbloqueado el cuarto usando una llave!");
                }
            }
        }

        if (destination.equals(finalRoom)) {
            if (player.getInventory().size() < requiredObjectsToWin) {
                notifyListeners("Necesitas al menos " + requiredObjectsToWin +
                        " objetos para acceder a la salida. Tienes: " + player.getInventory().size());
                return false;
            }
        }

        player.setCurrentRoom(destination);
        playerPath.add(destination);

        if (destination.hasGhost()) {
            handleGhostEncounter(destination);
        }

        if (destination.equals(finalRoom)) {
            gameRunning = false;
            notifyListeners("¡Felicidades! Has escapado de la casa embrujada.");
            stopGhostThreads();
        }

        notifyListeners("Te has movido a: " + destination.getName());
        return true;
    }

    /**
     * Handles an encounter between the player and any active ghost in the specified room.
     * Applies ghost damage and checks if the player survives.
     *
     * @param room The room where the encounter happens. Must not be null.
     */
    private void handleGhostEncounter(Room room) {
        for (Ghost ghost : ghosts) {
            if (ghost.getCurrentRoom() != null && ghost.getCurrentRoom().equals(room) && ghost.isActive()) {
                ghost.attackPlayer(player);
                notifyListeners("¡" + ghost.getName() + " te ha atacado! Pierdes " + ghost.getDamage() + " puntos de vida.");
                notifyListeners("Vida actual: " + player.getHealth() + "/" + player.getMaxHealth());

                if (!player.isAlive()) {
                    gameRunning = false;
                    notifyListeners("Has muerto. Fin del juego.");
                    stopGhostThreads();
                    return;
                }
            }
        }
    }

    /**
     * Collects a GameObject from the player's current room, if the object exists there.
     *
     * @param object The object to collect. Must not be null and must exist in the room.
     */
    public void collectObject(GameObject object) {
        if (gameRunning && player.getCurrentRoom().getObjects().contains(object)) {
            player.collectObject(object);
            player.getCurrentRoom().removeObject(object);
            notifyListeners("Has recolectado: " + object.getName());
        }
    }

    /**
     * Uses Dijkstra's algorithm to find the shortest path from the player's current room to the destination.
     *
     * @param destination The room to find the shortest path to.
     * @return A list of rooms representing the shortest path.
     */
    public List<Room> findShortestPath(Room destination) {
        return houseGraph.dijkstra(player.getCurrentRoom(), destination);
    }

    /**
     * Finds and returns all rooms marked as safe in the game.
     *
     * @return A list of safe rooms.
     */
    public List<Room> findSafeRooms() {
        return houseGraph.getVertices().stream()
                .filter(Room::isSafeRoom)
                .collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
    }

    /**
     * Returns a randomly selected room from the house.
     *
     * @return A random Room, or null if there are no rooms.
     */
    public Room getRandomRoom() {
        List<Room> rooms = houseGraph.getVertices();
        return rooms.isEmpty() ? null : rooms.get(random.nextInt(rooms.size()));
    }

    /**
     * Notifies all listeners about the appearance of a ghost in a room.
     *
     * @param ghost The ghost that appeared. Must not be null.
     * @param room  The room where the ghost appeared. Must not be null.
     */
    /**
     * Tells whether another active ghost is still in the room, so a leaving ghost does not clear it.
     *
     * @param room Room to check.
     * @param leaving Ghost that is leaving the room.
     * @return true if some other active ghost is in the room.
     */
    public boolean isRoomHauntedByOtherGhost(Room room, Ghost leaving) {
        return ghosts.stream().anyMatch(g -> g != leaving && g.isActive() && room.equals(g.getCurrentRoom()));
    }

    /**
     * Stops the current game without notifying listeners: ghosts stop and the game is no longer running.
     * Used when the player leaves to the menu or closes the window.
     */
    public void stopGame() {
        gameRunning = false;
        stopGhostThreads();
    }

    public void notifyGhostAppearance(Ghost ghost, Room room) {
        notifyListeners("¡" + ghost.getName() + " ha aparecido en " + room.getName() + "!");
    }

    /**
     * Stops all ghost threads and deactivates all ghosts.
     * Called when the game ends.
     */
    private void stopGhostThreads() {
        for (Ghost ghost : ghosts) {
            ghost.deactivate();
        }

        for (Thread thread : ghostThreads) {
            thread.interrupt();
        }

        ghostThreads.clear();
    }

    /**
     * Registers a listener to receive game event notifications.
     *
     * @param listener The listener to add. Must not be null.
     */
    public void addGameEventListener(GameEventListener listener) {
        listeners.add(listener);
    }

    /**
     * Removes a previously registered game event listener.
     *
     * @param listener The listener to remove.
     */
    public void removeGameEventListener(GameEventListener listener) {
        listeners.remove(listener);
    }

    /**
     * Sends a message to all registered game event listeners.
     *
     * @param message The message to broadcast. Must not be null.
     */
    private void notifyListeners(String message) {
        for (GameEventListener listener : listeners) {
            listener.onGameEvent(message);
        }
    }

    /**
     * Returns a map with the count of each object type in the player's inventory.
     *
     * @return a map where keys are object types and values are their counts.
     * @pre The player and their inventory are initialized.
     * @post A map of object types and counts is returned.
     */

    public Map<String, Integer> getObjectProgress() {
        Map<String, Integer> progress = new HashMap<>();

        for (GameObject obj : player.getInventory()) {
            String type = obj.getType().name();
            progress.put(type, progress.getOrDefault(type, 0) + 1);
        }

        return progress;
    }

    /**
     * Returns a list of important object types that the player still needs to collect.
     *
     * @return a list of missing object types.
     * @pre The player and their inventory are initialized.
     * @post A list containing the types of missing objects is returned.
     */
    public List<String> getMissingObjectTypes() {
        Map<String, Integer> current = getObjectProgress();
        List<String> missing = new ArrayList<>();

        String[] importantTypes = {"KEY", "ARTIFACT", "CRYSTAL", "TREASURE"};

        for (String type : importantTypes) {
            int needed = 2;
            int have = current.getOrDefault(type, 0);
            if (have < needed) {
                for (int i = have; i < needed; i++) {
                    missing.add(type);
                }
            }
        }

        return missing;
    }

    /**
     * Returns the full path the player has taken through the house.
     *
     * @return a list of rooms representing the player’s path.
     * @pre The playerPath list is initialized.
     * @post A copy of the playerPath list is returned.
     */
    public List<Room> getPlayerPath() {
        return new ArrayList<>(playerPath);
    }

    /**
     * Returns the duration of the current game in milliseconds.
     *
     * @return elapsed time since the game started.
     * @pre gameStartTime is initialized.
     * @post The duration of the game is returned.
     */
    public long getGameDuration() {
        return System.currentTimeMillis() - gameStartTime;
    }

    /**
     * Calculates the optimal path from the player's start room to the final room using Dijkstra's algorithm.
     *
     * @return a list of rooms representing the optimal path.
     * @pre The houseGraph is initialized and contains valid rooms.
     * @post A list representing the shortest path is returned or an empty list if not enough rooms.
     */
    public List<Room> getOptimalPath() {
        if (playerPath.size() < 2) {
            return new ArrayList<>();
        }
        Room start = playerPath.get(0);
        Room end = playerPath.get(playerPath.size() - 1);
        return dijkstra(start, end);
    }

    /**
     * Returns an analysis summary of the player's game performance and statistics.
     *
     * @return a map containing key game statistics such as path efficiency, duration, objects, etc.
     * @pre houseGraph, player, and playerPath are properly initialized.
     * @post A map with game analysis information is returned.
     */
    public Map<String, Object> getGameAnalysis() {
        Map<String, Object> analysis = new HashMap<>();

        // Información básica
        analysis.put("totalRooms", houseGraph.getVertexCount());
        analysis.put("totalConnections", houseGraph.getEdgeCount());
        analysis.put("roomsVisited", playerPath.size());
        analysis.put("uniqueRoomsVisited", new HashSet<>(playerPath).size());

        List<Room> optimalPath = getOptimalPath();
        analysis.put("playerPathLength", playerPath.size());
        analysis.put("optimalPathLength", optimalPath.size());
        analysis.put("efficiency", optimalPath.isEmpty() ? 0 :
                (double) optimalPath.size() / playerPath.size() * 100);

        analysis.put("objectsCollected", player.getInventory().size());
        analysis.put("objectsRequired", requiredObjectsToWin);
        analysis.put("objectsMissing", Math.max(0, requiredObjectsToWin - player.getInventory().size()));

        analysis.put("gameDuration", getGameDuration());

        analysis.put("graphImplementation", houseGraph.getClass().getSimpleName());

        return analysis;
    }

    /**
     * Restarts the game by stopping ghost threads and clearing internal state.
     *
     * @pre The game has been started and game-related lists are initialized.
     * @post All game state is reset and listeners are notified.
     */
    public void restartGame() {
        // Detener fantasmas
        stopGhostThreads();

        // Reiniciar variables
        gameRunning = false;
        playerPath.clear();

        // Limpiar listas
        ghosts.clear();
        ghostThreads.clear();

        // Notificar reinicio
        notifyListeners("🔄 Reiniciando juego...");
    }

    /**
     * Analyzes the structure of the house using BFS and classifies it.
     *
     * @return a map containing structure details: levels, farthest room, easy access rooms, etc.
     * @pre houseGraph is initialized and has at least one room.
     * @post A map with the structural analysis of the house is returned.
     */
    public Map<String, Object> analyzeHouseStructure() {
        List<Room> allRooms = houseGraph.getVertices();
        if (allRooms.isEmpty()) {
            return new HashMap<>();
        }

        Room startRoom = entrance;
        List<Room> bfsOrder = houseGraph.breadthFirstSearch(startRoom);

        // Calcular niveles usando BFS
        Map<Room, Integer> roomLevels = new HashMap<>();
        Map<Integer, List<Room>> levelRooms = new HashMap<>();

        // BFS manual para obtener niveles exactos
        Queue<Room> queue = new LinkedList<>();
        Set<Room> visited = new HashSet<>();

        queue.offer(startRoom);
        visited.add(startRoom);
        roomLevels.put(startRoom, 0);
        levelRooms.computeIfAbsent(0, k -> new ArrayList<>()).add(startRoom);

        while (!queue.isEmpty()) {
            Room current = queue.poll();
            int currentLevel = roomLevels.get(current);

            for (Room adjacent : houseGraph.getAdjacent(current)) {
                if (!visited.contains(adjacent)) {
                    visited.add(adjacent);
                    int newLevel = currentLevel + 1;
                    roomLevels.put(adjacent, newLevel);
                    levelRooms.computeIfAbsent(newLevel, k -> new ArrayList<>()).add(adjacent);
                    queue.offer(adjacent);
                }
            }
        }

        int maxLevel = roomLevels.values().stream().mapToInt(Integer::intValue).max().orElse(0);
        int totalRooms = allRooms.size();

        String structureType = determineStructureType(levelRooms, maxLevel, totalRooms);

        String farthestRoom = "N/A";
        if (levelRooms.containsKey(maxLevel) && !levelRooms.get(maxLevel).isEmpty()) {
            farthestRoom = levelRooms.get(maxLevel).get(0).getName();
        }

        int easyAccessRooms = 0;
        for (int level = 0; level <= Math.min(2, maxLevel); level++) {
            easyAccessRooms += levelRooms.getOrDefault(level, new ArrayList<>()).size();
        }

        // Crear resultado
        Map<String, Object> analysis = new HashMap<>();
        analysis.put("levelRooms", levelRooms);
        analysis.put("maxLevel", maxLevel);
        analysis.put("structureType", structureType);
        analysis.put("farthestRoom", farthestRoom);
        analysis.put("farthestLevel", maxLevel);
        analysis.put("easyAccessRooms", easyAccessRooms);
        analysis.put("totalRooms", totalRooms);

        return analysis;
    }

    /**
     * Determines the structural type of the house based on BFS level distribution.
     *
     * @param levelRooms map of rooms categorized by BFS level.
     * @param maxLevel   the deepest level in the house.
     * @param totalRooms total number of rooms in the house.
     * @return a string describing the structure type.
     * @pre levelRooms is not null, maxLevel and totalRooms are >= 0.
     * @post A string indicating the type of house structure is returned.
     */
    private String determineStructureType(Map<Integer, List<Room>> levelRooms, int maxLevel, int totalRooms) {
        if (maxLevel <= 1) {
            return "Casa \"Estrella\"";
        }

        double avgRoomsPerLevel = (double) totalRooms / (maxLevel + 1);

        int level1Rooms = levelRooms.getOrDefault(1, new ArrayList<>()).size();
        double level1Percentage = (double) level1Rooms / totalRooms;

        if (maxLevel >= 6) {
            return "Casa \"Profunda\"";
        } else if (maxLevel <= 3 && avgRoomsPerLevel >= 8) {
            return "Casa \"Ancha\"";
        } else if (level1Percentage >= 0.6) {
            return "Casa \"Estrella\"";
        } else if (avgRoomsPerLevel <= 3) {
            return "Casa \"Lineal\"";
        } else {
            return "Casa \"Equilibrada\"";
        }
    }

    /**
     * Returns the house graph representing all rooms and connections.
     *
     * @return the house graph.
     * @pre houseGraph is initialized.
     * @post The graph is returned.
     */
    public Graph<Room> getHouseGraph() {
        return houseGraph;
    }

    public Player getPlayer() {
        return player;
    }

    public List<Ghost> getGhosts() {
        return new ArrayList<>(ghosts);
    }

    public Room getFinalRoom() {
        return finalRoom;
    }

    public boolean isGameRunning() {
        return gameRunning;
    }

    public int getRequiredObjectsToWin() {
        return requiredObjectsToWin;
    }

    /**
     * Executes Dijkstra’s algorithm to find the shortest path between two rooms.
     *
     * @param start the start room.
     * @param end   the destination room.
     * @return a list of rooms forming the shortest path.
     * @pre houseGraph is initialized and contains both start and end rooms.
     * @post A list of rooms forming the shortest path is returned.
     */
    private List<Room> dijkstra(Room start, Room end) {
        return houseGraph.dijkstra(start, end);
    }

}
