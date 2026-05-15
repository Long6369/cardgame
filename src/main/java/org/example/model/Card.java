package org.example.model;

public class Card {
    private String name;
    private int manaCost;
    private int power;
    private CardType type; // ATTACK, DEFEND, HEAL  

    public Card(String name, int manaCost, int power, CardType type) {
        this.name = name;
        this.manaCost = manaCost;
        this.power = power;
        this.type = type;
    }

    // Getters
    public int getManaCost() { return manaCost; }
    public int getPower() { return power; }
    public CardType getType() { return type; }
    public String getName() { return name; }

    @Override
    public String toString() {
        return String.format("[%s] (Mana: %d | Chỉ số: %d | Loại: %s)", name, manaCost, power, type);
    }
}
