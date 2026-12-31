package musicFactory.Blocks;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import musicFactory.Direction;
import musicFactory.Notes.WholeNote;
import musicFactory.World;
import musicFactory.WorldObject;

public class Instrument extends WorldObject
{
    private double timer;

    public enum InstrumentType
    {
        guitar,
        bassguitar
    }

    public Instrument(InstrumentType instrumentType, Point2D worldPosition)
    {
        super("instruments/" + instrumentType.toString() + "Source.png", worldPosition, Direction.neutral, 0);
    }

    @Override
    public boolean isSolid() {
        return true;
    }

    @Override
    protected void drawInternal(GraphicsContext gc)
    {
        gc.drawImage(getSprite(), screenPosition.getX(), screenPosition.getY());
    }

    @Override
    public void simulate(double deltaTime)
    {
        timer = Math.min(1, timer + deltaTime);
        if(timer < 1) return;

        for (Direction direction : new Direction[] {Direction.up, Direction.right, Direction.down, Direction.left}) {
            if (World.getWorld().getObjectAt(worldPosition.add(direction.step())) instanceof Staff s
                    && s.getDirection() == direction
                    && s.acceptNote(new WholeNote(), s.getWorldPosition(), direction)) {
                timer = 0;
                return;
            }
        }
    }
}
