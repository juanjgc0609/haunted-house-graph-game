package com.escapecasaembrujada.model;


public class GameObject {
    private String id;
    private String name;
    private String description;
    private ObjectType type;
    private boolean isCollected;
    private String unlocksRoom;

    public GameObject(String id, String name, String description, ObjectType type) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.type = type;
        this.isCollected = false;
    }

    // Getters y Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public ObjectType getType() { return type; }
    public void setType(ObjectType type) { this.type = type; }

    public boolean isCollected() { return isCollected; }
    public void setCollected(boolean collected) { this.isCollected = collected; }

    public String getUnlocksRoom() { return unlocksRoom; }
    public void setUnlocksRoom(String unlocksRoom) { this.unlocksRoom = unlocksRoom; }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        GameObject that = (GameObject) obj;
        return id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public String toString() {
        return "GameObject{id='" + id + "', name='" + name + "', type=" + type + "}";
    }
}
