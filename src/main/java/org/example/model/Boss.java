package org.example.model;

import java.util.ArrayList;
import java.util.Random;

public class Boss extends Entity {
    public Boss(String name, int hp, int mana) {
        super(name, hp, mana);
    }

    //Chọn ngẫu nhiên một lá bài trong tay mà đủ Mana để dùng
    public Card autoSelectCard() {
        ArrayList<Card> affordableCards = new ArrayList<>();
        for (Card c : hand) {
            if (c.getManaCost() <= this.mana) {
                affordableCards.add(c);
            }
        }

        if (affordableCards.isEmpty()) return null;

        Random rand = new Random();
        return affordableCards.get(rand.nextInt(affordableCards.size()));
    }
    @Override
    public void run() {
        while (running && hp > 0) {
            waitForTurn();
            if (running && myTurn && arena != null) {
                arena.processBossTurn(this);
                finishTurn();
            }
        }
    }
}
