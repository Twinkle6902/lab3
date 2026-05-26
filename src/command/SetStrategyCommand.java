package command;

import player.Player;
import strategy.PlayStrategy;

public class SetStrategyCommand implements Command {

    private final Player player;
    private final PlayStrategy strategy;

    public SetStrategyCommand(Player player,
                              PlayStrategy strategy) {
        this.player = player;
        this.strategy = strategy;
    }

    @Override
    public void execute() {
        player.setStrategy(strategy);

        System.out.println(
                "Стратегия изменена на "
                        + strategy.getClass().getSimpleName()
        );
    }
}