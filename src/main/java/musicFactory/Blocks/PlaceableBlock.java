package musicFactory.Blocks;

import javafx.geometry.Point2D;
import musicFactory.Direction;
import musicFactory.World;
import musicFactory.WorldObject;

public abstract class PlaceableBlock extends WorldObject
{
    protected PlaceableBlock(String spriteName, Point2D position, Direction direction, int zIndex) {
        super(spriteName, position, direction, zIndex);
    }

    public void rotate(boolean counter) {
        Direction old = direction;
        direction = counter ? direction.rotateCounter() : direction.rotate();
        if(!World.getWorld().isFree(this)) {
            direction = old;
        }
    }
}
