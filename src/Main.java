import command.*;
import composite.*;
import model.Track;
import player.Player;
import state.StoppedState;
import strategy.*;
import sort.SortByDuration;
import concurrency.*;

import java.util.*;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        int globalRequestId = 1;

        Playlist rootPlaylist = new Playlist("Main");
        Playlist currentPlaylist = rootPlaylist;

        PlayerServer server = new PlayerServer();
        Thread serverThread = new Thread(server, "Server-Thread");
        serverThread.start();

        Player player = new Player();
        player.setState(new StoppedState());
        player.setStrategy(new SequentialStrategy());

        server.addRequest(
                new CommandRequest(
                        globalRequestId++,
                        "Локальный (Вы)",
                        new SetTracksCommand(
                                player,
                                currentPlaylist.getAllTracks()
                        )
                )
        );

        boolean running = true;

        while (running) {

            try { Thread.sleep(200); } catch (InterruptedException ignored) {}

            System.out.println("\nМузыкальный плеер");
            System.out.println("1. Создать плейлист (в корень)");
            System.out.println("2. Создать вложенный плейлист");
            System.out.println("3. Добавить трек в плейлист");
            System.out.println("4. Показать структуру плейлистов");
            System.out.println("5. Выбрать плейлист");
            System.out.println("6. Воспроизвести");
            System.out.println("7. Пауза");
            System.out.println("8. Стоп");
            System.out.println("9. Следующий");
            System.out.println("10. Предыдущий");
            System.out.println("11. Последовательный режим");
            System.out.println("12. Случайный режим");
            System.out.println("13. Повторять один трек");
            System.out.println("14. Повторять весь плейлист");
            System.out.println("15. Сортировка по длительности");
            System.out.println("16. Подключить друга (Бот-клиент в фоне)");
            System.out.println("0. Выход");

            int choice = scanner.nextInt();
            scanner.nextLine();

            switch (choice) {
                case 1:
                    System.out.print("Имя плейлиста: ");
                    String playlistName = scanner.nextLine();
                    Playlist newPlaylist = new Playlist(playlistName);
                    rootPlaylist.add(newPlaylist);
                    System.out.println("Плейлист создан в корне");
                    break;

                case 2:
                    System.out.print("Имя родительского плейлиста: ");
                    String parentName = scanner.nextLine();
                    Playlist parent = rootPlaylist.findPlaylist(parentName);

                    if (parent == null) {
                        System.out.println("Плейлист не найден");
                        break;
                    }

                    System.out.print("Имя нового вложенного плейлиста: ");
                    String nestedName = scanner.nextLine();
                    parent.add(new Playlist(nestedName));
                    System.out.println("Вложенный плейлист добавлен");
                    break;

                case 3:
                    System.out.print("В какой плейлист добавить трек?: ");
                    String targetName = scanner.nextLine();
                    Playlist target = rootPlaylist.findPlaylist(targetName);

                    if (target == null) {
                        System.out.println("Плейлист не найден");
                        break;
                    }

                    System.out.print("Название: "); String title = scanner.nextLine();
                    System.out.print("Исполнитель: "); String artist = scanner.nextLine();
                    System.out.print("Жанр: "); String genre = scanner.nextLine();
                    System.out.print("Продолжительность (сек): "); int duration = scanner.nextInt();
                    System.out.print("Битрейт: "); int bitrate = scanner.nextInt();
                    scanner.nextLine();

                    Track track = new Track.Builder()
                            .setTitle(title)
                            .setArtist(artist)
                            .setGenre(genre)
                            .setDuration(duration)
                            .setBitrate(bitrate)
                            .build();

                    target.add(new TrackLeaf(track));

                    server.addRequest(
                            new CommandRequest(
                                    globalRequestId++,
                                    "Локальный (Вы)",
                                    new SetTracksCommand(
                                            player,
                                            currentPlaylist.getAllTracks()
                                    )
                            )
                    );
                    System.out.println("Трек успешно добавлен");
                    break;

                case 4:
                    System.out.println("\nСтруктура библиотеки:");
                    rootPlaylist.showStructure("");
                    break;

                case 5:
                    System.out.print("Введите имя плейлиста для переключения: ");
                    String selectedName = scanner.nextLine();
                    Playlist selected = rootPlaylist.findPlaylist(selectedName);

                    if (selected == null) {
                        System.out.println("Плейлист не найден");
                        break;
                    }

                    currentPlaylist = selected;
                    server.addRequest(
                            new CommandRequest(globalRequestId++, "Локальный (Вы)",
                                    new SetTracksCommand(player, currentPlaylist.getAllTracks()
                                    )
                            )
                    );
                    System.out.println("Переключено на плейлист: " + selectedName);
                    break;

                case 6:
                    server.addRequest(new CommandRequest(globalRequestId++, "Локальный (Вы)", new PlayCommand(player)));
                    break;
                case 7:
                    server.addRequest(new CommandRequest(globalRequestId++, "Локальный (Вы)", new PauseCommand(player)));
                    break;
                case 8:
                    server.addRequest(new CommandRequest(globalRequestId++, "Локальный (Вы)", new StopCommand(player)));
                    break;
                case 9:
                    server.addRequest(new CommandRequest(globalRequestId++, "Локальный (Вы)", new NextCommand(player)));
                    break;
                case 10:
                    server.addRequest(new CommandRequest(globalRequestId++, "Локальный (Вы)", new PreviousCommand(player)));
                    break;

                case 11:
                    server.addRequest(
                            new CommandRequest(
                                    globalRequestId++,
                                    "Локальный (Вы)",
                                    new SetStrategyCommand(
                                            player,
                                            new SequentialStrategy()
                                    )
                            )
                    );
                    System.out.println("Режим: Последовательно");
                    break;

                case 12:
                    server.addRequest(
                            new CommandRequest(
                                    globalRequestId++,
                                    "Локальный (Вы)",
                                    new SetStrategyCommand(
                                            player,
                                            new RandomStrategy()
                                    )
                            )
                    );
                    System.out.println("Режим: Случайно");
                    break;

                case 13:
                    server.addRequest(
                            new CommandRequest(
                                    globalRequestId++,
                                    "Локальный (Вы)",
                                    new SetStrategyCommand(
                                            player,
                                            new RepeatOneStrategy()
                                    )
                            )
                    );
                    System.out.println("Режим: Повтор одного трека");
                    break;

                case 14:
                    server.addRequest(
                            new CommandRequest(
                                    globalRequestId++,
                                    "Локальный (Вы)",
                                    new SetStrategyCommand(
                                            player,
                                            new RepeatAllStrategy()
                                    )
                            )
                    );
                    System.out.println("Режим: Повтор плейлиста");
                    break;

                case 15:
                    server.addRequest(
                            new CommandRequest(
                                    globalRequestId++,
                                    "Локальный (Вы)",
                                    new SortCommand(
                                            player,
                                            new SortByDuration()
                                    )
                            )
                    );
                    System.out.println("\nОтсортированные треки в текущем плейлисте:");
                    for (Track t : currentPlaylist.getAllTracks()) {
                        System.out.println(t.getTitle() + " [" + t.getDuration() + " сек]");
                    }
                    break;

                case 16:
                    System.out.println("\nЗапуск многопоточной симуляции");

                    List<Thread> clientThreads = new ArrayList<>();

                    int numberOfClients = 3;
                    int requestsPerClient = 4;

                    for (int i = 1; i <= numberOfClients; i++) {

                        RemoteClient client =
                                new RemoteClient("Бот-" + i, server, player, requestsPerClient);

                        Thread clientThread =
                                new Thread(client, "Client-" + i);

                        clientThreads.add(clientThread);
                        clientThread.start();
                    }

                    for (Thread t : clientThreads) {
                        try {
                            t.join();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    }

                    System.out.println("[MAIN] Все клиенты завершили отправку запросов.");

                    server.stopAccepting();

                    try {
                        serverThread.join();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }

                    System.out.println("[MAIN] Сервер полностью завершил обработку.");

                    break;

                case 0:
                    running = false;
                    System.out.println("Завершение работы...");
                    server.stopServer();
                    serverThread.interrupt();
                    break;

                default:
                    System.out.println("Неверный ввод");
            }
        }
    }
}