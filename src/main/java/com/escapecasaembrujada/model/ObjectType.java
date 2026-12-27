package com.escapecasaembrujada.model;


public enum ObjectType {
    KEY("Llave", "Abre puertas bloqueadas"),
    ARTIFACT("Artefacto", "Objeto mágico necesario para escapar"),
    TOOL("Herramienta", "Util para resolver puzzles"),
    TREASURE("Tesoro", "Objeto valioso"),
    POTION("Poción", "Restaura vida o proporciona habilidades"),
    SCROLL("Pergamino", "Contiene información importante"),
    CRYSTAL("Cristal", "Objeto mágico especial"),
    BOOK("Libro", "Contiene conocimiento util");

    private final String displayName;
    private final String description;

    ObjectType(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }
}
