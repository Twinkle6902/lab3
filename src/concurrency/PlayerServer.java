package concurrency;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public class PlayerServer implements Runnable {
    private final BlockingQueue<CommandRequest> requestQueue;
    private volatile boolean isRunning;
    private volatile boolean clientsFinished = false;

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

    public void stopAccepting() {
        clientsFinished = true;
    }

    public void stopServer() {
        isRunning = false;
    }

    @Override
    public void run() {
        System.out.println("[СЕРВЕР] Запущен");

        while (true) {

            try {
                CommandRequest request =
                        requestQueue.poll(500, TimeUnit.MILLISECONDS);

                if (request != null) {
                    processRequest(request);
                }

                if (clientsFinished && requestQueue.isEmpty()) {
                    break;
                }

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        System.out.println("[СЕРВЕР] Завершил обработку всех запросов");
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