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

Requires JDK 23 or later.

```bash
./mvnw test
./mvnw javafx:run
```
