# Haunted House Escape

JavaFX video game in which the player escapes from a haunted house. The house is a weighted graph of rooms, and the player chooses whether it is stored as an adjacency list or an adjacency matrix.

Integrative task 2 of Computación y Estructuras Discretas I, Universidad Icesi, 2025-1.

**Team:** Juan José Gordillo, Jhoan Manuel Tovar, Juan Pablo Martínez.

## Features

- Movement between connected rooms, some of them locked until the player holds the required objects.
- Ghosts that move in their own threads and reduce the player's health.
- Shortest path to a destination and search for safe rooms, using graph algorithms.

## Structure

| Path | Contents |
|---|---|
| `src/main/java/.../structures` | Graph with adjacency list and adjacency matrix |
| `src/main/java/.../model` | Rooms, objects, player and ghosts |
| `src/main/java/.../controller` | Game engine |
| `src/main/java/.../view`, `ui` | JavaFX interface |
| `src/test/java` | JUnit tests of both graphs |
| `docs` | Requirements, engineering method, graph ADT, diagram and test design |

## Run

Requires JDK 17 or later. The Maven wrapper downloads Maven and JavaFX 17.

```bash
./mvnw test           # 81 JUnit 5 tests (mvnw.cmd on Windows)
./mvnw javafx:run     # opens the game
```

## Tests

- Both graph implementations pass the same unit tests, and a contract test compares their Dijkstra paths with Bellman-Ford on 300 random graphs each. It also checks that removing a vertex leaves no edges behind, that self-loops are rejected and that searches from a missing vertex return nothing.
- The game engine tests check that the player always starts at the entrance, that every locked room needs an object the player can reach before opening it, that the house holds enough objects to open the exit, and that a new game replaces the ghosts of the previous one.

## Rules

- The player starts at the main entrance. Rooms 10 to 19 start locked: each one opens with a specific object found in a reachable room, or with any key.
- The exit opens once the player holds at least 8 objects.
- Each ghost appears in a random room for 3 to 10 seconds and, while the player is in that room, attacks once per second.
