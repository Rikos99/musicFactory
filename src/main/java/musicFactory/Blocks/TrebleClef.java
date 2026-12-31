package musicFactory.Blocks;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import musicFactory.Direction;
import musicFactory.Notes.Note;
import musicFactory.Notes.NoteReceiver;
import musicFactory.World;
import musicFactory.WorldObject;

public class TrebleClef extends WorldObject implements NoteReceiver
{
    public TrebleClef(Point2D worldPosition) {
        super("blocks/trebleClef.png", worldPosition, Direction.neutral, 0);
    }

    @Override
    public boolean isSolid() {
        return true;
    }

    @Override
    protected void drawInternal(GraphicsContext gc) {
        gc.drawImage(getSprite(), screenPosition.getX(),  screenPosition.getY());
    }

    @Override
    public void simulate(double deltaTime) {

    }

    @Override
    public boolean acceptNote(Note note,  Point2D tile, Direction movingTo) {
        World.getWorld().noteDelivered(note);
        return true;
    }
}
