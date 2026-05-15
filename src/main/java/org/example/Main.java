package org.example;

import org.example.controller.Arena;
import org.example.model.*;
import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        //1. Khởi tạo dữ liệu (Model)
        Player user1 = new Player("Tài", 100, 50);
        Player user2 = new Player("Tủn", 100, 50);
        List<Player> players = new ArrayList<>();
        players.add(user1);
        players.add(user2);
        Boss darkLord = new Boss("Tao là Boss13", 1500, 300);
        Deck gameDeck = new Deck(30, 6);

        // System.out.println("Danh sách bài trong deck:");
        // int count = 1;
        // Card card;
        // while ((card = gameDeck.drawCard()) != null) {
        //     System.out.println(count + ". " + card);
        //     count++;
        // }

        // System.out.println("Tổng số lá trong deck: " + (count - 1));

        // 2. Khởi tạo bộ điều khiển (Controller)
        Arena battleArena = new Arena(players, darkLord, gameDeck, 5);

        // 3. Bắt đầu game
        battleArena.startBattle();
    }
}
