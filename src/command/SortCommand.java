package command;

import player.Player;
import sort.TrackSortStrategy;

public class SortCommand implements Command {

    private final Player player;
    private final TrackSortStrategy strategy;

    public SortCommand(Player player,
                       TrackSortStrategy strategy) {
        this.player = player;
        this.strategy = strategy;
    }

    @Override
    public void execute() {

        player.setSortStrategy(strategy);

        player.sortCurrentPlaylist();
    }
}