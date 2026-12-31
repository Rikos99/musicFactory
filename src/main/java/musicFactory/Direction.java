package musicFactory;

import javafx.geometry.Point2D;

import java.io.Serializable;

public enum Direction implements Serializable
{
    up,
    down,
    left,
    right,

    up_right,
    up_left,
    down_right,
    down_left,

    neutral;

    public Point2D step() {
        return switch (this) {
            case up -> new Point2D(0, -1);
            case down -> new Point2D(0, 1);
            case left -> new Point2D(-1, 0);
            case right -> new Point2D(1, 0);
            default -> Point2D.ZERO;
        };
    }
    public Direction rotate() {
        return switch (this) {
            case right -> down;
            case down -> left;
            case left -> up;
            default -> right;
        };
    }
    public Direction rotateCounter() {
        return switch (this) {
            case right -> up;
            case up -> left;
            case left -> down;
            default -> right;
        };
    }
    public double angle() {
        return switch (this) { case down -> 90; case left -> 180; case up -> 270; default -> 0; };
    }
}
