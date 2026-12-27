package com.escapecasaembrujada.model;

import java.util.ArrayList;
import java.util.List;

public class Player {

    private String name;
    private Room currentRoom;
    private List<GameObject> inventory;
    private int health;
    private int maxHealth;
    private int score;

    public Player(String name) {
        this.name = name;
        this.inventory = new ArrayList<>();
        this.health = 100;
        this.maxHealth = 100;
        this.score = 0;
    }

    public void collectObject(GameObject object) {
        if (!inventory.contains(object)) {
            inventory.add(object);
            object.setCollected(true);
            score += 10;
        }
    }

    public boolean hasObject(String objectId) {
        return inventory.stream().anyMatch(obj -> obj.getId().equals(objectId));
    }

    public void takeDamage(int damage) {
        health = Math.max(0, health - damage);
    }

    public void heal(int amount) {
        health = Math.min(maxHealth, health + amount);
    }

    public boolean isAlive() {
        return health > 0;
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Room getCurrentRoom() { return currentRoom; }
    public void setCurrentRoom(Room currentRoom) { this.currentRoom = currentRoom; }

    public List<GameObject> getInventory() { return new ArrayList<>(inventory); }

    public int getHealth() { return health; }
    public void setHealth(int health) { this.health = Math.max(0, Math.min(maxHealth, health)); }

    public int getMaxHealth() { return maxHealth; }
    public void setMaxHealth(int maxHealth) { this.maxHealth = maxHealth; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    @Override
    public String toString() {
        return "Player{name='" + name + "', health=" + health + ", score=" + score + "}";
    }

}
