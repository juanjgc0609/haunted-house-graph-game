import com.escapecasaembrujada.controller.GameEngine;
import com.escapecasaembrujada.model.GameObject;
import com.escapecasaembrujada.model.Ghost;
import com.escapecasaembrujada.model.Room;
import com.escapecasaembrujada.structures.Graph;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

public class GameEngineTest {

    private final GameEngine engine = new GameEngine();

    @AfterEach
    void stopGhosts() {
        engine.stopGame();
    }

    private static Set<Room> reachableAvoidingBlocked(Graph<Room> graph, Room start) {
        Set<Room> seen = new HashSet<>(List.of(start));
        Deque<Room> queue = new ArrayDeque<>(List.of(start));
        while (!queue.isEmpty()) {
            for (Room next : graph.getAdjacent(queue.poll())) {
                if (!next.isBlocked() && seen.add(next)) {
                    queue.add(next);
                }
            }
        }
        return seen;
    }

    @Test
    void playerAlwaysStartsAtTheEntrance() {
        for (int i = 0; i < 30; i++) {
            engine.initializeGame(i % 2 == 0);
            assertEquals("R001", engine.getPlayer().getCurrentRoom().getId());
            assertEquals(List.of(engine.getPlayer().getCurrentRoom()), engine.getPlayerPath());
        }
    }

    @Test
    void everyBlockedRoomCanBeOpenedAndTheExitReached() {
        for (int i = 0; i < 60; i++) {
            engine.initializeGame(i % 2 == 0);
            Graph<Room> graph = engine.getHouseGraph();
            Room start = engine.getPlayer().getCurrentRoom();

            Set<String> reachableObjects = new HashSet<>();
            for (Room room : reachableAvoidingBlocked(graph, start)) {
                room.getObjects().forEach(o -> reachableObjects.add(o.getId()));
            }
            int totalObjects = 0;
            for (Room room : graph.getVertices()) {
                totalObjects += room.getObjects().size();
                if (room.isBlocked()) {
                    assertTrue(reachableObjects.contains(room.getRequiredObjectToUnlock()),
                            room.getName() + " needs an object the player cannot reach");
                }
            }
            assertTrue(totalObjects >= engine.getRequiredObjectsToWin());
            assertEquals(graph.getVertexCount(), graph.breadthFirstSearch(start).size(), "the house is connected");
        }
    }

    @Test
    void startingAgainReplacesTheGhosts() {
        engine.initializeGame(true);
        List<Ghost> first = engine.getGhosts();
        engine.initializeGame(false);
        assertEquals(5, engine.getGhosts().size());
        assertTrue(first.stream().noneMatch(Ghost::isActive));
        assertTrue(engine.getGhosts().stream().allMatch(Ghost::isActive));
    }

    @Test
    void stopGameStopsGhostsWithoutNotifying() {
        List<String> events = new ArrayList<>();
        engine.addGameEventListener(events::add);
        engine.initializeGame(true);
        engine.stopGame();
        assertFalse(engine.isGameRunning());
        assertTrue(engine.getGhosts().stream().noneMatch(Ghost::isActive));
        assertTrue(events.stream().noneMatch(e -> e.contains("Reiniciando")));
    }

    @Test
    void lockedRoomOpensWithItsObject() {
        engine.initializeGame(true);
        Graph<Room> graph = engine.getHouseGraph();
        Room blocked = graph.getVertices().stream().filter(Room::isBlocked).findFirst().orElseThrow();
        GameObject key = graph.getVertices().stream()
                .flatMap(r -> r.getObjects().stream())
                .filter(o -> o.getId().equals(blocked.getRequiredObjectToUnlock()))
                .findFirst().orElseThrow();
        Room neighbour = graph.getAdjacent(blocked).get(0);

        engine.getPlayer().setCurrentRoom(neighbour);
        engine.getPlayer().collectObject(key);
        assertTrue(engine.movePlayer(blocked));
        assertFalse(blocked.isBlocked());
    }
}
