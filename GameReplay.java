
package model;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class GameReplay {

    private final SolitaireGame game;
    private final List<String> events;

    private int currentEvent;

    private GameReplay(
            SolitaireGame game,
            List<String> events
    ) {
        this.game = game;
        this.events = events;
        this.currentEvent = 0;
    }

    public static GameReplay load(Path file)
            throws IOException {

        if (file == null) {
            throw new IllegalArgumentException(
                    "File cannot be null."
            );
        }

        List<String> lines = Files.readAllLines(file);

        BoardType boardType = null;
        int boardSize = 0;

        Set<Position> initialPegs = null;
        List<String> events = new ArrayList<>();

        for (String line : lines) {

            if (line.startsWith("BOARD=")) {

                boardType = BoardType.valueOf(
                        line.substring(6)
                );

            } else if (line.startsWith("SIZE=")) {

                boardSize = Integer.parseInt(
                        line.substring(5)
                );

            } else if (line.startsWith("INITIAL=")) {

                initialPegs = decodePositions(
                        line.substring(8)
                );

            } else if (line.startsWith("MOVE=")
                    || line.startsWith("RANDOMIZE=")) {

                events.add(line);
            }
        }

        if (boardType == null
                || boardSize < 3
                || boardSize % 2 == 0
                || initialPegs == null) {

            throw new IOException(
                    "Invalid recording file."
            );
        }

        SolitaireGame game =
                new SolitaireGame(boardType, boardSize);

        try {
            game.getBoard().setPegs(initialPegs);
        } catch (IllegalArgumentException exception) {
            throw new IOException(
                    "Invalid initial board state.",
                    exception
            );
        }

        return new GameReplay(game, events);
    }

    public SolitaireGame getGame() {
        return game;
    }

    // Applies exactly one recorded event.
    public boolean step() {

        if (currentEvent >= events.size()) {
            return false;
        }

        String event = events.get(currentEvent);

        if (event.startsWith("MOVE=")) {

            replayMove(event);

        } else if (event.startsWith("RANDOMIZE=")) {

            replayRandomization(event);
        }

        currentEvent++;

        return true;
    }

    public void replayAll() {

        while (step()) {
            // Replay all remaining events.
        }
    }

    public boolean hasMoreEvents() {
        return currentEvent < events.size();
    }

    private void replayMove(String event) {

        String data = event.substring(5);
        String[] positions = data.split(";");

        if (positions.length != 2) {
            throw new IllegalArgumentException(
                    "Invalid recorded move."
            );
        }

        Position from = decodePosition(positions[0]);
        Position to = decodePosition(positions[1]);

        if (!game.makeMove(from, to)) {
            throw new IllegalStateException(
                    "Recorded move is invalid: " + event
            );
        }
    }

    private void replayRandomization(String event) {

        Set<Position> positions = decodePositions(
                event.substring("RANDOMIZE=".length())
        );

        game.getBoard().setPegs(positions);
    }

    private static Set<Position> decodePositions(
            String data
    ) {

        Set<Position> positions = new HashSet<>();

        if (data == null || data.isEmpty()) {
            return positions;
        }

        String[] values = data.split("\\|");

        for (String value : values) {

            Position position = decodePosition(value);

            if (!positions.add(position)) {
                throw new IllegalArgumentException(
                        "Duplicate peg position."
                );
            }
        }

        return positions;
    }

    private static Position decodePosition(
            String encoded
    ) {

        String[] coordinates = encoded.split(",");

        if (coordinates.length != 2) {
            throw new IllegalArgumentException(
                    "Invalid position: " + encoded
            );
        }

        return new Position(
                Integer.parseInt(coordinates[0]),
                Integer.parseInt(coordinates[1])
        );
    }
}
