package model;

public class EnglishBoard extends Board {

    public EnglishBoard(int size) {
        super(BoardType.ENGLISH, size);
    }

    @Override
    protected boolean isValidCell(int row, int col) {

        int center = size / 2;

        return (row >= center - 1
                && row <= center + 1)
                ||
                (col >= center - 1
                && col <= center + 1);
    }
}