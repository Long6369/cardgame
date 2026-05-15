package org.example.controller;

import org.example.model.Player;
import org.example.model.Boss;
import org.example.model.Card;
import org.example.model.CardType;
import org.example.view.GameView;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class GameController {
    private Player player;
    private Boss boss;
    private static final BufferedReader INPUT = new BufferedReader(new InputStreamReader(System.in));

    public GameController(Player player, Boss boss) {
        this.player = player;
        this.boss = boss;
    }

    public void processPlayerTurn(int timeLimitSeconds) {
        GameView.displayMessage("\n--- LƯỢT CỦA BẠN ---");

        if (player.getHand().isEmpty()) {
            GameView.displayMessage("Bạn không có bài trên tay. Mất lượt.");
            return;
        }

        for (int i = 0; i < player.getHand().size(); i++) {
            System.out.println(i + ". " + player.getHand().get(i));
        }

        Integer choice = readPlayerChoice(timeLimitSeconds);
        if (choice == null) {
            GameView.displayMessage("Hết thời gian. Bạn bị mất lượt.");
            return;
        }

        if (choice >= 0 && choice < player.getHand().size()) {
            Card selected = player.getHand().get(choice);
            
            if (player.canUseSkill(selected)) {
                player.useMana(selected.getManaCost());
                GameView.displayMessage(player.getName() + " sử dụng " + selected.getName() + "!");
                
                // Thực hiện hiệu ứng dựa trên loại bài 
                applyCardEffect(selected);
                
                player.getHand().remove(selected); // Dùng xong thì bỏ bài
            }
        } else {
            GameView.displayMessage("Lựa chọn không hợp lệ. Bạn bị mất lượt.");
        }
    }

    private Integer readPlayerChoice(int timeLimitSeconds) {
        System.out.print("Chọn kỹ năng để thi triển trong " + timeLimitSeconds + " giây: ");

        long deadline = System.currentTimeMillis() + timeLimitSeconds * 1000L;
        int lastSecondShown = timeLimitSeconds + 1;

        while (System.currentTimeMillis() < deadline) {
            int secondsLeft = (int) Math.ceil((deadline - System.currentTimeMillis()) / 1000.0);
            if (secondsLeft <= 5 && secondsLeft > 0 && secondsLeft != lastSecondShown) {
                System.out.println("\nCòn " + secondsLeft + " giây.");
                lastSecondShown = secondsLeft;
            }

            try {
                if (System.in.available() > 0) {
                    String input = INPUT.readLine();
                    return Integer.parseInt(input.trim());
                }
                Thread.sleep(100);
            } catch (IOException e) {
                GameView.displayMessage("Không đọc được lựa chọn. Bạn bị mất lượt.");
                return null;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return null;
            } catch (NumberFormatException e) {
                GameView.displayMessage("Lựa chọn không hợp lệ. Bạn bị mất lượt.");
                return null;
            }
        }

        return null;
    }

    private void applyCardEffect(Card card) {
        if (card.getType() == CardType.ATTACK) {
            int actualDamage = boss.takeDamage(card.getPower());
            GameView.displayMessage(boss.getName() + " bị mất " + actualDamage + " HP!");
        } else if (card.getType() == CardType.HEAL) {
            player.heal(card.getPower());
            GameView.displayMessage("Hồi phục " + card.getPower() + " HP!");
        } else if (card.getType() == CardType.DEFEND) {
            int blockedDamage = player.addDefense(card.getPower());
            GameView.displayMessage("Bạn tạo phòng thủ chặn được " + blockedDamage + " sát thương.");
        }
    }
}
