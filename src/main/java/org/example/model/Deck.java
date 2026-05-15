package org.example.model;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Stack;

public class Deck {
    private Stack<Card> cards;
    private int totalCards;
    private int maxCopiesPerCard;

    public Deck() {
        
        this.cards = new Stack<>();
        loadCardsFromCSV("/src/main/resources/CardDatabase.csv");
    }

    public Deck(int totalCards, int maxCopiesPerCard) {
        this.cards = new Stack<>();
        this.totalCards = totalCards;
        this.maxCopiesPerCard = maxCopiesPerCard;
        loadCardsFromCSV("src/main/resources/CardDatabase.csv");
    }

    public void loadCardsFromCSV(String filePath) {
        String line = "";
        List<Card> cardTypes = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            br.readLine(); 
            
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                
                String name = data[0];
                int mana = Integer.parseInt(data[1]);
                int power = Integer.parseInt(data[2]);
                CardType type = CardType.valueOf(data[3].trim()); 
                
                cardTypes.add(new Card(name, mana, power, type));
            }
        } catch (IOException e) {
            System.err.println("Lỗi đọc file database: " + e.getMessage());
        }

        List<Card> cardPool = buildRandomCardPool(cardTypes);
        Collections.shuffle(cardPool);

        for (Card c : cardPool) {
            cards.push(c);
        }
    }

    private List<Card> buildRandomCardPool(List<Card> cardTypes) {
        List<Card> cardPool = new ArrayList<>();

        if (cardTypes.isEmpty() || totalCards <= 0 || maxCopiesPerCard<= 0) {
            return cardPool;
        }

        int deckLimit = Math.min(totalCards, cardTypes.size() * maxCopiesPerCard);
        int[] copyCounts = new int[cardTypes.size()];
        Random random = new Random();

        while (cardPool.size() < deckLimit) {
            List<Integer> availableIndexes = new ArrayList<>();
            for (int i = 0; i < cardTypes.size(); i++) {
                if (copyCounts[i] < maxCopiesPerCard) {
                    availableIndexes.add(i);
                }
            }

            if (availableIndexes.isEmpty()) {
                break;
            }

            int selectedIndex = availableIndexes.get(random.nextInt(availableIndexes.size()));
            Card selectedCard = cardTypes.get(selectedIndex);
            cardPool.add(new Card(
                    selectedCard.getName(),
                    selectedCard.getManaCost(),
                    selectedCard.getPower(),
                    selectedCard.getType()
            ));
            copyCounts[selectedIndex]++;
        }

        return cardPool;
    }

    public synchronized Card drawCard() {
        if (cards.isEmpty()) {
            System.out.println("Bộ bài đã hết! Đang nạp lại...");
            return null; 
        }
        return cards.pop();
    }
}
