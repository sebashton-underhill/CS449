package model;

public class SolitaireGame {

    private Board board;

    public SolitaireGame(BoardType type, int size) {
        newGame(type, size);
    }

    public void newGame(BoardType type, int size) {

        if (type == null) {
            throw new IllegalArgumentException(
                    "Board type cannot be null."
            );
        }

        switch (type) {

            case ENGLISH:
                board = new EnglishBoard(size);
                break;

            case HEXAGON:
                board = new HexagonBoard(size);
                break;

            case DIAMOND:
                board = new DiamondBoard(size);
                break;

            default:
                throw new IllegalArgumentException(
                        "Unsupported board type."
                );
        }
    }

    public Board getBoard() {
        return board;
    }

    public boolean makeMove(Position from, Position to) {
        return board.makeMove(from, to);
    }

    public boolean isGameWon() {
        return board.isGameWon();
    }

    public boolean isGameLost() {
        return board.isGameLost();
    }

    public boolean isGameOver() {
        return board.isGameOver();
    }

    public int getPegCount() {
        return board.getPegCount();
    }

    public String getRating() {

        int pegs = getPegCount();

        if (pegs == 1) {
            return "Outstanding";
        } else if (pegs == 2) {
            return "Very Good";
        } else if (pegs == 3) {
            return "Good";
        } else {
            return "Average";
        }
    }
}