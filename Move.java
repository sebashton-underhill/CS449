package model;

public record Move(Position from, Position to) {

    public Move {
        if (from == null || to == null) {
            throw new IllegalArgumentException(
                    "Move positions cannot be null."
            );
        }
    }
}