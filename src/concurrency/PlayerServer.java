package concurrency;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class PlayerServer implements Runnable {
    private final BlockingQueue<CommandRequest> requestQueue;
    private volatile boolean isRunning;

    public PlayerServer() {
        this.requestQueue = new LinkedBlockingQueue<>();
        this.isRunning = true;
    }

    public void addRequest(CommandRequest request) {
        try {
            requestQueue.put(request);
            System.out.println("[СЕРВЕР] Принят " + request);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("[СЕРВЕР] Ошибка при добавлении запроса.");
        }
    }

    public void stopServer() {
        isRunning = false;
    }

    @Override
    public void run() {
        System.out.println("[СЕРВЕР] Запущен и готов к обработке команд.");

        while (isRunning || !requestQueue.isEmpty()) {
            try {
                CommandRequest request = requestQueue.poll(500, java.util.concurrent.TimeUnit.MILLISECONDS);

                if (request != null) {
                    processRequest(request);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("[СЕРВЕР] Работа прервана.");
            }
        }
        System.out.println("[СЕРВЕР] Остановлен. Все запланированные запросы обработаны.");
    }

    private void processRequest(CommandRequest request) {
        System.out.println("\n[СЕРВЕР] Исполняет " + request);
        try {
            request.getCommand().execute();
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("[СЕРВЕР] Обработка прервана.");
        }
    }
}