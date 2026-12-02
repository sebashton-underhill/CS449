package model;

import java.util.*;

public abstract class Board {

    protected final BoardType type;
    protected final int size;

    protected final Set<Position> validPositions;
    protected final Set<Position> pegs;

    protected Board(BoardType type, int size) {

        if (type == null) {
            throw new IllegalArgumentException(
                    "Board type cannot be null."
            );
        }

        if (size < 3 || size % 2 == 0) {
            throw new IllegalArgumentException(
                    "Board size must be odd and at least 3."
            );
        }

        this.type = type;
        this.size = size;

        this.validPositions = new HashSet<>();
        this.pegs = new HashSet<>();

        createPositions();
        initializeBoard();
    }

    protected abstract boolean isValidCell(int row, int col);

    private void createPositions() {

        for (int row = 0; row < size; row++) {

            for (int col = 0; col < size; col++) {

                if (isValidCell(row, col)) {
                    validPositions.add(
                            new Position(row, col)
                    );
                }
            }
        }
    }

    public BoardType getType() {
        return type;
    }

    public int getSize() {
        return size;
    }

    public Set<Position> getValidPositions() {
        return Collections.unmodifiableSet(validPositions);
    }

    public Set<Position> getPegs() {
        return Collections.unmodifiableSet(pegs);
    }

    public int getPegCount() {
        return pegs.size();
    }

    public void initializeBoard() {

        pegs.clear();

        pegs.addAll(validPositions);

        Position center = new Position(
                size / 2,
                size / 2
        );

        pegs.remove(center);
    }

    public boolean isValidPosition(Position position) {

        return position != null
                && validPositions.contains(position);
    }

    public boolean hasPeg(Position position) {

        return pegs.contains(position);
    }

    public boolean isValidMove(Position from, Position to) {

        if (from == null || to == null) {
            return false;
        }

        if (!isValidPosition(from)
                || !isValidPosition(to)) {
            return false;
        }

        if (!pegs.contains(from) || pegs.contains(to)) {
            return false;
        }

        int rowDifference = to.row() - from.row();
        int colDifference = to.col() - from.col();

        // A move must travel exactly two positions
        // horizontally, vertically, or diagonally.

        boolean validDirection =
                (Math.abs(rowDifference) == 2
                        && colDifference == 0)
                ||
                (Math.abs(colDifference) == 2
                        && rowDifference == 0)
                ||
                (Math.abs(rowDifference) == 2
                        && Math.abs(colDifference) == 2);

        if (!validDirection) {
            return false;
        }

        Position middle = new Position(
                from.row() + rowDifference / 2,
                from.col() + colDifference / 2
        );

        return pegs.contains(middle)
                && isValidPosition(middle);
    }

    public boolean makeMove(Position from, Position to) {

        if (!isValidMove(from, to)) {
            return false;
        }

        Position middle = new Position(
                (from.row() + to.row()) / 2,
                (from.col() + to.col()) / 2
        );

        pegs.remove(from);
        pegs.remove(middle);
        pegs.add(to);

        return true;
    }

    public List<Move> legalMoves() {

        List<Move> moves = new ArrayList<>();

        int[][] directions = {
                {-2, 0},
                {2, 0},
                {0, -2},
                {0, 2},
                {-2, -2},
                {-2, 2},
                {2, -2},
                {2, 2}
        };

        for (Position from : pegs) {

            for (int[] direction : directions) {

                Position to = new Position(
                        from.row() + direction[0],
                        from.col() + direction[1]
                );

                if (isValidMove(from, to)) {
                    moves.add(new Move(from, to));
                }
            }
        }

        return moves;
    }

    public boolean isGameWon() {
        return pegs.size() == 1;
    }

    public boolean isGameLost() {

        return !isGameWon()
                && legalMoves().isEmpty();
    }

    public boolean isGameOver() {
        return isGameWon() || isGameLost();
    }

    public void randomize(Random random) {

        if (random == null) {
            throw new IllegalArgumentException(
                    "Random cannot be null."
            );
        }

        randomizePegs(random, pegs.size());
    }

    public void randomizePegs(
            Random random,
            int pegCount
    ) {

        if (random == null) {
            throw new IllegalArgumentException(
                    "Random cannot be null."
            );
        }

        if (pegCount < 0
                || pegCount > validPositions.size()) {

            throw new IllegalArgumentException(
                    "Invalid peg count."
            );
        }

        List<Position> positions =
                new ArrayList<>(validPositions);

        Collections.shuffle(positions, random);

        pegs.clear();

        for (int i = 0; i < pegCount; i++) {
            pegs.add(positions.get(i));
        }
    }

    public void setPegs(Collection<Position> newPegs) {

        if (newPegs == null) {
            throw new IllegalArgumentException(
                    "Peg collection cannot be null."
            );
        }

        if (newPegs.size() > validPositions.size()
                || !validPositions.containsAll(newPegs)) {

            throw new IllegalArgumentException(
                    "Invalid peg positions."
            );
        }

        if (newPegs.contains(null)) {
            throw new IllegalArgumentException(
                    "Peg positions cannot contain null."
            );
        }

        pegs.clear();
        pegs.addAll(newPegs);
    }
}