package concurrency;

import command.Command;

public class CommandRequest {
    private final int requestId;
    private final String clientName;
    private final Command command;

    public CommandRequest(int requestId, String clientName, Command command) {
        this.requestId = requestId;
        this.clientName = clientName;
        this.command = command;
    }

    public int getRequestId() {
        return requestId;
    }

    public String getClientName() {
        return clientName;
    }

    public Command getCommand() {
        return command;
    }

    @Override
    public String toString() {
        return "Запрос #" + requestId + " от [" + clientName + "] - Команда: " + command.getClass().getSimpleName();
    }
}