package concurrency;

import command.*;
import player.Player;

import java.util.Random;

public class RemoteClient implements Runnable {
    private final String clientName;
    private final PlayerServer server;
    private final Player player;
    private final int numberOfRequests;
    private final Random random;

    public RemoteClient(String clientName, PlayerServer server, Player player, int numberOfRequests) {
        this.clientName = clientName;
        this.server = server;
        this.player = player;
        this.numberOfRequests = numberOfRequests;
        this.random = new Random();
    }

    @Override
    public void run() {
        System.out.println("[" + clientName + "] подключился к плееру.");

        Command[] possibleCommands = {
                new PlayCommand(player),
                new PauseCommand(player),
                new NextCommand(player),
                new PreviousCommand(player),
                new StopCommand(player)
        };

        for (int i = 1; i <= numberOfRequests; i++) {
            Command randomCommand = possibleCommands[random.nextInt(possibleCommands.length)];
            CommandRequest request = new CommandRequest(i, clientName, randomCommand);

            server.addRequest(request);

            try {
                Thread.sleep(random.nextInt(1000) + 1500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("[" + clientName + "] отключился.");
                break;
            }
        }
        System.out.println("[" + clientName + "] завершил управление.");
    }
}