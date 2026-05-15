package org.example.controller;

import org.example.model.*;
import org.example.view.GameView;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class Arena {
    private List<Player> players = new ArrayList<>();
    private Boss boss;
    private Deck deck;
    private List<Entity> turnOrder = new ArrayList<>();
//  private List<Thread> entityThreads = new ArrayList<>();
    private ExecutorService entityExecutor;
    private final Object turnLock = new Object();
    private int currentTurnIndex = 0;
    private int initialHandSize;
    private volatile boolean battleActive = false;

    // public Arena(List<Player> players, Boss boss, Deck deck) {
    //     this(players, boss, deck, 0);
    // }

    public Arena(List<Player> players, Boss boss, Deck deck, int initialHandSize) {
        if (players != null && !players.isEmpty()) {
            this.players = players;
        }
        this.boss = boss;
        this.deck = deck;
        this.initialHandSize = initialHandSize;
        for (Player player : this.players) {
            player.setArena(this);
        }
        if (this.boss != null) {
            this.boss.setArena(this);
        }
    }

    public void addPlayer(Player p) {
        if (p != null) {
            p.setArena(this);
            players.add(p);
        }
    }

    public void startBattle() {
        if (players.isEmpty()) {
            GameView.displayMessage("Không có người chơi trong đấu trường. Game kết thúc.");
            return;
        }

        GameView.displayMessage("Trận chiến bắt đầu! Đối đầu với Đại ma vương...");
        raceForTurnOrder();
        dealInitialHands();
        startEntityThreads();
        battleActive = true;

        while (anyPlayerAlive() && boss.isAlive()) {
            Entity current = getCurrentTurnEntity();
            if (current == null || !current.isAlive()) {
                advanceToNextTurn();
                continue;
            }

            current.startTurn();
            waitForEntityTurn(current);
            advanceToNextTurn();
        }

        stopEntityThreads();

        if (anyPlayerAlive()) {
            GameView.displayMessage("CHÚC MỪNG! Bạn đã đánh bại " + boss.getName());
        } else {
            GameView.displayMessage("BẠN ĐÃ TỬ TRẬN... Game Over.");
        }
    }

    private void startEntityThreads() {
        // entityThreads.clear();
        // for (Entity entity : turnOrder) {
        //     Thread thread = new Thread(entity, entity.getName() + "-main-thread");
        //     entityThreads.add(thread);
        //     thread.start();
        // }

        // ExecutorService chạy luồng chính cho từng entity.

        entityExecutor = Executors.newFixedThreadPool(turnOrder.size());
        for (Entity entity : turnOrder) {
            entityExecutor.submit(entity);
        }
    }

    private void stopEntityThreads() {
        battleActive = false;
        for (Entity entity : turnOrder) {
            entity.stopRunning();
        }

        // for (Thread thread : entityThreads) {
        //     try {
        //         thread.join(1000);
        //     } catch (InterruptedException e) {
        //         Thread.currentThread().interrupt();
        //     }
        // }

        if (entityExecutor == null) {
            return;
        }

        entityExecutor.shutdown();
        try {
            if (!entityExecutor.awaitTermination(1000, TimeUnit.MILLISECONDS)) {
                entityExecutor.shutdownNow();
            }
        } catch (InterruptedException e) {
            entityExecutor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }

    private void waitForFutures(List<Future<?>> futures) {
        for (Future<?> future : futures) {
            try {
                future.get();
            } catch (Exception e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private void waitForEntityTurn(Entity entity) {
        synchronized (turnLock) {
            while (battleActive && entity.isMyTurn()) {
                try {
                    turnLock.wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
    }

    public void entityTurnFinished(Entity entity) {
        synchronized (turnLock) {
            turnLock.notifyAll();
        }
    }

    public boolean isBattleActive() {
        return battleActive;
    }

    private void raceForTurnOrder() {
        turnOrder.clear();
        List<Entity> raceEntities = new ArrayList<>();

        for (Player player : players) {
            raceEntities.add(player);
        }

        raceEntities.add(boss);

        GameView.displayMessage(" ...ĐĐĐang tranh thứ tự lượt.........");

        // List<Thread> threads = new ArrayList<>();
        // for (Entity entity : raceEntities) {
        //     threads.add(createTurnRaceThread(entity));
        // }
        // for (Thread thread : threads) {
        //     thread.start();
        // }
        // for (Thread thread : threads) {
        //     try {
        //         thread.join();
        //     } catch (InterruptedException e) {
        //         Thread.currentThread().interrupt();
        //     }
        // }

        // ExecutorService tạo thread pool cho các task tranh thứ tự lượt.
        ExecutorService raceExecutor = Executors.newFixedThreadPool(raceEntities.size());
        List<Future<?>> futures = new ArrayList<>();

        for (Entity entity : raceEntities) {
            futures.add(raceExecutor.submit(createTurnRaceTask(entity)));
        }

        waitForFutures(futures);
        raceExecutor.shutdown();
        try {
            if (!raceExecutor.awaitTermination(1000, TimeUnit.MILLISECONDS)) {
                raceExecutor.shutdownNow();
            }
        } catch (InterruptedException e) {
            raceExecutor.shutdownNow();
            Thread.currentThread().interrupt();
        }

        showTurnOrder();
    }

    private Runnable createTurnRaceTask(Entity entity) {
        return () -> {
            try {
                Thread.sleep(new Random().nextInt(50));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            registerTurnOrder(entity);
        };
    }

    // private Thread createTurnRaceThread(Entity entity) {
    //     return new Thread(() -> {
    //         registerTurnOrder(entity);
    //     }, entity.getName());
    // }

    private synchronized void registerTurnOrder(Entity entity) {
        turnOrder.add(entity);
        System.out.println(entity.getName() + " nhận số thứ tự lượt: " + turnOrder.size());
    }

    private void showTurnOrder() {
        System.out.println("Thứ tự lượt chơi:");
        for (int i = 0; i < turnOrder.size(); i++) {
            System.out.println((i + 1) + ". " + turnOrder.get(i).getName());
        }
    }

    private void dealInitialHands() {
        if (initialHandSize <= 0) {
            return;
        }

        GameView.displayMessage("Chia bài đầu ván...");

        while (!allInitialHandsReady()) {
            boolean drewAnyCard = false;

            for (Entity entity : turnOrder) {
                if (entity.getHand().size() < initialHandSize) {
                    int handSizeBeforeDraw = entity.getHand().size();
                    entity.drawCard(deck);
                    if (entity.getHand().size() > handSizeBeforeDraw) {
                        drewAnyCard = true;
                    }
                }
            }

            if (!drewAnyCard) {
                break;
            }
        }
    }

    private boolean allInitialHandsReady() {
        for (Entity entity : turnOrder) {
            if (entity.getHand().size() < initialHandSize) {
                return false;
            }
        }

        return true;
    }

    private boolean anyPlayerAlive() {
        for (Player player : players) {
            if (player.isAlive()) {
                return true;
            }
        }
        return false;
    }

    private Entity getCurrentTurnEntity() {
        if (turnOrder.isEmpty() || currentTurnIndex < 0 || currentTurnIndex >= turnOrder.size()) {
            return null;
        }
        return turnOrder.get(currentTurnIndex);
    }

    private Player getBossTarget() {
        List<Player> alivePlayers = new ArrayList<>();
        for (Player player : players) {
            if (player.isAlive()) {
                alivePlayers.add(player);
            }
        }

        if (alivePlayers.isEmpty()) {
            return null;
        }

        Random random = new Random();
        return alivePlayers.get(random.nextInt(alivePlayers.size()));
    }

    private void advanceToNextTurn() {
        if (turnOrder.isEmpty()) {
            return;
        }

        currentTurnIndex = (currentTurnIndex + 1) % turnOrder.size();
    }

    public void processPlayerTurn(Player player) {
        GameView.showStatus(player.getName(), player.getHp(), player.getMana());

        GameController controller = new GameController(player, boss);
        controller.processPlayerTurn(20);
    }

    public void processBossTurn(Boss activeBoss) {
        GameView.displayMessage("\n--- LƯỢT CỦA " + boss.getName().toUpperCase() + " ---");

        try {
            Thread.sleep(1500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        Card chosen = activeBoss.autoSelectCard();
        if (chosen != null) {
            activeBoss.useMana(chosen.getManaCost());
            GameView.displayMessage(activeBoss.getName() + " thi triển: " + chosen.getName());

            if (chosen.getType() == CardType.ATTACK) {
                Player target = getBossTarget();
                if (target != null) {
                    int actualDamage = target.takeDamage(chosen.getPower());
                    GameView.displayMessage(target.getName() + " bị mất " + actualDamage + " HP!");
                    if (!target.isAlive()) {
                        GameView.displayMessage(target.getName() + " đã bị hạ gục!");
                    }
                }
            } else if (chosen.getType() == CardType.HEAL) {
                activeBoss.heal(chosen.getPower());
                GameView.displayMessage(activeBoss.getName() + " hồi phục " + chosen.getPower() + " HP!");
            } else if (chosen.getType() == CardType.DEFEND) {
                int blockedDamage = activeBoss.addDefense(chosen.getPower());
                GameView.displayMessage(activeBoss.getName() + " tạo phòng thủ chặn được " + blockedDamage + " sát thương.");
            }
        } else {
            GameView.displayMessage(activeBoss.getName() + " không đủ năng lượng và bỏ lượt.");
        }
    }
}
