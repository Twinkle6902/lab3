package player;


import java.util.List;
import model.Track;
import strategy.PlayStrategy;
import state.PlayerState;
import sort.TrackSortStrategy;

import java.util.ArrayList;

public class Player {
    private PlayerState state;
    private PlayStrategy strategy;
    private List<Track> tracks;
    private int currentIndex;
    private TrackSortStrategy sortStrategy;

    public synchronized void play() {
        state.play(this);
    }

    public synchronized void next() {

        if (tracks == null || tracks.isEmpty()) {
            System.out.println("Плейлист пуст");
            return;
        }

        Track nextTrack = strategy.next(tracks, currentIndex);

        if (nextTrack == null) {
            return;
        }

        currentIndex = tracks.indexOf(nextTrack);

        System.out.println("Сейчас играет: "
                + nextTrack.getTitle());
    }

    public synchronized void setTracks(List<Track> tracks) {

        this.tracks = new ArrayList<>(tracks);

        currentIndex = 0;
    }

    public synchronized void setState(PlayerState state) {
        this.state = state;
    }

    public synchronized void setStrategy(PlayStrategy strategy) {
        this.strategy = strategy;
    }

    public synchronized void setSortStrategy(TrackSortStrategy sortStrategy) {
        this.sortStrategy = sortStrategy;
    }

    public synchronized void pause() {
        state.pause(this);
    }

    public synchronized void stop() {
        state.stop(this);
    }

    public synchronized void previous() {

        if (tracks == null || tracks.isEmpty()) {
            System.out.println("Плейлист пуст");
            return;
        }

        currentIndex--;

        if (currentIndex < 0) {
            currentIndex = tracks.size() - 1;
        }

        Track track = tracks.get(currentIndex);

        System.out.println("Сейчас играет: " + track.getTitle());
    }

    public synchronized void sortCurrentPlaylist() {
        if (sortStrategy == null) return;

        sortStrategy.sort(tracks);

        System.out.println("Треки отсортированны");
    }
}