package org.example.view;

public class GameView {
    public static void displayMessage(String message) {
        Thread effectThread = new Thread(() -> {
            for (char c : message.toCharArray()) {
                System.out.print(c);
                try {
                    Thread.sleep(30); // Hiệu ứng chữ chạy
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            System.out.println();
        });
        effectThread.start();
        try {
            effectThread.join(); // Đợi hiệu ứng xong mới chạy tiếp logic
        } catch (InterruptedException e) {}
    }

    public static void showStatus(String name, int hp, int mana) {
        System.out.println("\n--- " + name.toUpperCase() + " ---");
        System.out.println("HP: " + hp + " | Mana: " + mana);
    }
}