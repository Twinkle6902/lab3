package command;

import model.Track;
import player.Player;

import java.util.List;

public class SetTracksCommand implements Command {

    private final Player player;
    private final List<Track> tracks;

    public SetTracksCommand(Player player,
                            List<Track> tracks) {
        this.player = player;
        this.tracks = tracks;
    }

    @Override
    public void execute() {
        player.setTracks(tracks);

        System.out.println(
                "Текущий плейлист обновлён"
        );
    }
}