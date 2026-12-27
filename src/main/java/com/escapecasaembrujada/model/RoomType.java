package com.escapecasaembrujada.model;

/**
 * Enumeration that defines the types of rooms within the haunted house.
 * Each room type includes a user-friendly display name and a brief description.
 *
 * Precondition: Enum constants must be predefined with valid display names and descriptions.
 * Postcondition: RoomType instances can be used to identify and describe the purpose or atmosphere of rooms.
 */
public enum RoomType {

    ENTRANCE("Entrance", "The starting point of the game"),
    LIVING_ROOM("Living Room", "A common room with antique furniture"),
    KITCHEN("Kitchen", "A kitchen with rusty utensils"),
    BEDROOM("Bedroom", "A bedroom with dusty beds"),
    BATHROOM("Bathroom", "A bathroom with foggy mirrors"),
    BASEMENT("Basement", "A humid and dark basement"),
    ATTIC("Attic", "An attic full of cobwebs"),
    LIBRARY("Library", "A library with ancient books"),
    DINING_ROOM("Dining Room", "A dining room with a long table"),
    CORRIDOR("Corridor", "A narrow and long corridor"),
    CLOSET("Closet", "A small closet"),
    STORAGE("Storage", "A storage room"),
    FINAL_ROOM("Exit", "The final room to escape");

    /** The human-readable name of the room type. */
    private final String displayName;

    /** A short description of the room type. */
    private final String description;

    /**
     * Constructs a new RoomType with a display name and description.
     *
     * @param displayName The user-friendly name of the room.
     * @param description A brief description of the room’s purpose or atmosphere.
     */
    RoomType(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    /**
     * Returns the display name of the room type.
     *
     * @return The human-readable name of the room.
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Returns the description of the room type.
     *
     * @return A short description of the room.
     */
    public String getDescription() {
        return description;
    }
}
