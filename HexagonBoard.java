package model;

public class HexagonBoard extends Board {

    public HexagonBoard(int size) {
        super(BoardType.HEXAGON, size);
    }

    @Override
    protected boolean isValidCell(int row, int col) {

        int center = size / 2;

        int rowDistance = Math.abs(row - center);
        int colDistance = Math.abs(col - center);

        return rowDistance <= center
                && colDistance <= center
                && Math.abs(
                        (row - center) + (col - center)
                ) <= center;
    }
}