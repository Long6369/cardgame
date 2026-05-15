package org.example.model;

import org.example.controller.Arena;

import java.util.ArrayList;
import java.util.List;

public abstract class Entity  implements Runnable{
    protected String name;
    protected int hp;
    protected int maxHp;
    protected int mana;
    protected int defense;
    protected volatile boolean myTurn = false; // Cờ kiểm soát lượt
    protected volatile boolean running = true;
    protected Arena arena;
    protected List<Card> hand = new ArrayList<>();
    private final Object turnMonitor = new Object();
    
    public Entity(String name, int hp, int mana) {
        this.name = name;
        this.hp = hp;
        this.maxHp = hp;
        this.mana = mana;
    }

    public synchronized int takeDamage(int damage) {
        int blockedDamage = Math.min(defense, damage);
        defense -= blockedDamage;

        int actualDamage = damage - blockedDamage;
        hp -= actualDamage;
        return actualDamage;
    }

    public synchronized int addDefense(int defendPower) {
        int blockedDamage = defendPower / 2;
        defense += blockedDamage;
        return blockedDamage;
    }

    public void heal(int amount) { this.hp = Math.min(hp + amount, maxHp); }
    public boolean isAlive() { return hp > 0; }
    public void useMana(int amount) {
        this.mana -= amount;
    }
   
    public void drawCard(Deck deck) {
        Card card = deck.drawCard();
        if (card != null) {
            hand.add(card);
            System.out.println(name + " đã rút kỹ năng: " + card.getName());
        }
    }

    public void setArena(Arena arena) {
        this.arena = arena;
    }

    public void startTurn() {
        synchronized (turnMonitor) {
            myTurn = true;
            turnMonitor.notifyAll();
        }
    }

    protected void waitForTurn() {
        synchronized (turnMonitor) {
            while (running && !myTurn) {
                try {
                    turnMonitor.wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    running = false;
                }
            }
        }
    }

    protected void finishTurn() {
        myTurn = false;
        if (arena != null) {
            arena.entityTurnFinished(this);
        }
    }

    public void stopRunning() {
        synchronized (turnMonitor) {
            running = false;
            turnMonitor.notifyAll();
        }
    }

    @Override
    public abstract void run();
    
    public String getName() { return name; }
    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public int getMana() { return mana; }
    public int getDefense() { return defense; }
    public List<Card> getHand() { return hand; }
    public boolean isMyTurn() { return myTurn; }
    public boolean isRunning() { return running; }

    public void setMyTurn(boolean turn) { this.myTurn = turn; }
}
