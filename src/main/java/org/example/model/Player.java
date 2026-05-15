package org.example.model;

public class Player extends Entity {
    public Player(String name, int hp, int mana) {
        super(name, hp, mana);
    }

    public boolean canUseSkill(Card card) {
        if (this.mana >= card.getManaCost()) {
            return true;
        }
        System.out.println("Cạn kiệt năng lượng! Không thể dùng " + card.getName());
        return false;
    }

    @Override
    public void run() {
        while (running && hp > 0) {
            waitForTurn();
            if (running && myTurn && arena != null) {
                arena.processPlayerTurn(this);
                finishTurn();
            }
        }
    }
}
