package com.escapecasaembrujada.model;

import com.escapecasaembrujada.controller.GameEngine;
import java.util.Random;

/**
 * Represents a ghost entity in the haunted house game.
 * A ghost can appear randomly, attack players, toggle its animation state,
 * and be deactivated when no longer needed.
 * This class implements Runnable to allow ghosts to act concurrently in their own threads.
 *
 * Precondition: The ghost must be initialized with a valid ID, name, damage value,
 * and a non-null GameEngine reference.
 * Postcondition: While active, the ghost will animate and occasionally attempt to appear in random rooms.
 */
public class Ghost implements Runnable {

    private String id;
    private String name;
    private volatile Room currentRoom;
    private int damage;
    private volatile boolean isActive;
    private Random random;
    private GameEngine gameEngine;
    private int currentImageIndex = 0;

    /**
     * Constructs a new Ghost with the given attributes.
     *
     * @param id Unique identifier for the ghost.
     * @param name Name of the ghost.
     * @param damage Amount of damage the ghost deals to players.
     * @param gameEngine Reference to the game engine to allow interactions with the game.
     */
    public Ghost(String id, String name, int damage, GameEngine gameEngine) {
        this.id = id;
        this.name = name;
        this.damage = damage;
        this.gameEngine = gameEngine;
        this.isActive = true;
        this.random = new Random();
    }

    /**
     * Runs the ghost's behavior in a separate thread.
     * The ghost toggles its image every 500 milliseconds to simulate animation.
     * Occasionally, it will attempt to appear in a random room.
     *
     * Precondition: The ghost is active and has a valid game engine reference.
     * Postcondition: The ghost’s animation toggles continuously while active.
     *
     * @throws InterruptedException if the thread is interrupted during sleep.
     */
    @Override
    public void run() {
        while (isActive) {
            try {
                toggleImage();           // Simulate animation
                Thread.sleep(500);       // Wait 0.5 seconds

                // Roughly 1 in 20 chance to appear
                if (random.nextInt(20) == 0) {
                    appearRandomly();
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    /**
     * Makes the ghost appear in a random room.
     * Implementation pending: Should assign the ghost to a new random room via the game engine.
     *
     * Precondition: Game engine must provide access to available rooms.
     * Postcondition: The ghost is assigned to a new room.
     */
    private void appearRandomly() {
        if (gameEngine != null) {
            Room randomRoom = gameEngine.getRandomRoom();
            if (randomRoom != null && !randomRoom.isSafeRoom()) {
                currentRoom = randomRoom;
                randomRoom.setHasGhost(true);
                gameEngine.notifyGhostAppearance(this, randomRoom);

                // El fantasma permanece por un tiempo limitado
                try {
                    Thread.sleep(3000 + random.nextInt(7000)); // 3-10 segundos
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }

                // Leaving: the ghost no longer attacks there, and the room stays haunted only if another ghost is in it
                currentRoom = null;
                if (!gameEngine.isRoomHauntedByOtherGhost(randomRoom, this)) {
                    randomRoom.setHasGhost(false);
                }
            }
        }
    }

    /**
     * Attacks a given player, reducing their health or applying effects.
     * Implementation pending.
     *
     * Precondition: The player is not null.
     * Postcondition: The player is affected by the ghost's attack.
     *
     * @param player The player to be attacked.
     */
    public void attackPlayer(Player player) {
        if (player != null && currentRoom != null && player.getCurrentRoom().equals(currentRoom)) {
            player.takeDamage(damage);
        }
    }

    /**
     * Deactivates the ghost, stopping its behavior and thread activity.
     *
     * Postcondition: The ghost will stop running and appearing.
     */
    public void deactivate() {
        isActive = false;
    }

    /**
     * Returns the unique identifier of the ghost.
     *
     * @return the ghost's ID.
     */
    public String getId() {
        return id;
    }

    /**
     * Returns the name of the ghost.
     *
     * @return the ghost's name.
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the room where the ghost is currently located.
     *
     * @return the current room, or null if not assigned.
     */
    public Room getCurrentRoom() {
        return currentRoom;
    }

    /**
     * Returns the damage value associated with the ghost.
     *
     * @return the damage dealt to players.
     */
    public int getDamage() {
        return damage;
    }

    /**
     * Indicates whether the ghost is currently active.
     *
     * @return true if active; false otherwise.
     */
    public boolean isActive() {
        return isActive;
    }

    /**
     * Returns a string representation of the ghost for debugging or display.
     *
     * @return formatted string with ghost details.
     */
    @Override
    public String toString() {
        return "Ghost{id='" + id + "', name='" + name + "', damage=" + damage + "}";
    }

    /**
     * Alternates the ghost’s image index to simulate animation.
     *
     * Postcondition: The current image index is toggled between 0 and 1.
     */
    public void toggleImage() {
        currentImageIndex = (currentImageIndex + 1) % 2;
    }

    /**
     * Returns the current image index used for animation.
     *
     * @return the current image index (0 or 1).
     */
    public int getCurrentImageIndex() {
        return currentImageIndex;
    }
}
