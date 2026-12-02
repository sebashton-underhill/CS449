package model;

import java.util.List;
import java.util.Random;

public class AutomatedPlayer {

    private final Random random;

    public AutomatedPlayer() {
        this(new Random());
    }

    public AutomatedPlayer(Random random) {

        if (random == null) {
            throw new IllegalArgumentException(
                    "Random cannot be null."
            );
        }

        this.random = random;
    }

    public Move chooseMove(SolitaireGame game) {

        if (game == null || game.isGameOver()) {
            return null;
        }

        List<Move> legalMoves =
                game.getBoard().legalMoves();

        if (legalMoves.isEmpty()) {
            return null;
        }

        return legalMoves.get(
                random.nextInt(legalMoves.size())
        );
    }

    public boolean makeNextMove(SolitaireGame game) {

        if (game == null || game.isGameOver()) {
            return false;
        }

        Move move = chooseMove(game);

        if (move == null) {
            return false;
        }

        return game.makeMove(
                move.from(),
                move.to()
        );
    }
}