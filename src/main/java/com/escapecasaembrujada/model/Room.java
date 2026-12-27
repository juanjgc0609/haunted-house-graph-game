package com.escapecasaembrujada.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a room within the haunted house. Each room has a type, may contain objects,
 * may be blocked, and can potentially host a ghost or be designated as a safe room.
 *
 * Preconditions:
 * - Room must be initialized with a valid ID, name, description, and RoomType.
 * - GameObjects added must not be null.
 *
 * Postconditions:
 * - Room attributes can be accessed and modified.
 * - GameObjects can be added or removed.
 * - The room's state (blocked, ghost presence, safety) can be controlled.
 */
public class Room {
    private String id;
    private String name;
    private String description;
    private RoomType type;
    private List<GameObject> objects;
    private boolean isBlocked;
    private String requiredObjectToUnlock;
    private boolean hasGhost;
    private boolean isSafeRoom;

    /**
     * Constructs a new Room with the given parameters.
     *
     * @param id Unique identifier of the room.
     * @param name Display name of the room.
     * @param description Description of the room’s content or function.
     * @param type Type of the room as defined in the RoomType enum.
     */
    public Room(String id, String name, String description, RoomType type) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.type = type;
        this.objects = new ArrayList<>();
        this.isBlocked = false;
        this.hasGhost = false;
        this.isSafeRoom = false;
    }


    /**
     * Returns the unique ID of the room.
     * @return Room ID.
     */
    public String getId() { return id; }

    /**
     * Sets the unique ID of the room.
     * @param id New room ID.
     */
    public void setId(String id) { this.id = id; }

    /**
     * Returns the name of the room.
     * @return Room name.
     */
    public String getName() { return name; }

    /**
     * Sets the name of the room.
     * @param name New room name.
     */
    public void setName(String name) { this.name = name; }

    /**
     * Returns the description of the room.
     * @return Room description.
     */
    public String getDescription() { return description; }

    /**
     * Sets the description of the room.
     * @param description New room description.
     */
    public void setDescription(String description) { this.description = description; }

    /**
     * Returns the room type.
     * @return RoomType enum value.
     */
    public RoomType getType() { return type; }

    /**
     * Sets the type of the room.
     * @param type New RoomType.
     */
    public void setType(RoomType type) { this.type = type; }

    /**
     * Returns a copy of the list of game objects in the room.
     * @return List of GameObject instances.
     */
    public List<GameObject> getObjects() { return new ArrayList<>(objects); }

    /**
     * Adds a game object to the room.
     *
     * @param object The GameObject to add.
     * @throws NullPointerException if object is null.
     */
    public void addObject(GameObject object) {
        if (object == null) throw new NullPointerException("GameObject cannot be null");
        this.objects.add(object);
    }

    /**
     * Removes a game object from the room.
     * @param object The GameObject to remove.
     * @return true if the object was removed; false otherwise.
     */
    public boolean removeObject(GameObject object) {
        return this.objects.remove(object);
    }

    /**
     * Checks if the room is currently blocked.
     * @return true if blocked; false otherwise.
     */
    public boolean isBlocked() { return isBlocked; }

    /**
     * Sets the blocked state of the room.
     * @param blocked New blocked state.
     */
    public void setBlocked(boolean blocked) { this.isBlocked = blocked; }

    /**
     * Returns the ID of the object required to unlock this room.
     * @return Object ID as a String.
     */
    public String getRequiredObjectToUnlock() { return requiredObjectToUnlock; }

    /**
     * Sets the object required to unlock this room.
     * @param requiredObjectToUnlock Object ID.
     */
    public void setRequiredObjectToUnlock(String requiredObjectToUnlock) {
        this.requiredObjectToUnlock = requiredObjectToUnlock;
    }

    /**
     * Checks if a ghost is currently present in the room.
     * @return true if there is a ghost; false otherwise.
     */
    public boolean hasGhost() { return hasGhost; }

    /**
     * Sets whether a ghost is present in the room.
     * @param hasGhost true to place a ghost; false to remove it.
     */
    public void setHasGhost(boolean hasGhost) { this.hasGhost = hasGhost; }

    /**
     * Checks if the room is a safe room.
     * @return true if safe; false otherwise.
     */
    public boolean isSafeRoom() { return isSafeRoom; }

    /**
     * Sets the safe room status.
     * @param safeRoom true to make it a safe room; false otherwise.
     */
    public void setSafeRoom(boolean safeRoom) { this.isSafeRoom = safeRoom; }

    /**
     * Checks if another object is equal to this room by comparing their IDs.
     *
     * @param obj Object to compare.
     * @return true if the object is a Room with the same ID; false otherwise.
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Room room = (Room) obj;
        return id.equals(room.id);
    }

    /**
     * Generates the hash code for the room based on its ID.
     * @return Hash code.
     */
    @Override
    public int hashCode() {
        return id.hashCode();
    }

    /**
     * Returns a string representation of the room.
     * @return String containing ID, name, and type.
     */
    @Override
    public String toString() {
        return "Room{id='" + id + "', name='" + name + "', type=" + type + "}";
    }
}
