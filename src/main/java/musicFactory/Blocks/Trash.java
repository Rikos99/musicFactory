package musicFactory.Blocks;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import musicFactory.Direction;
import musicFactory.Notes.Note;
import musicFactory.Notes.NoteReceiver;

public class Trash extends PlaceableBlock implements NoteReceiver
{
    public Trash(Point2D position, Direction direction) {
        super("blocks/trash.png", position, direction, 1);
    }

    @Override
    public boolean isSolid() {
        return true;
    }

    @Override
    public boolean acceptNote(Note note, Point2D tile, Direction movingTo) {
        return true;
    }

    @Override
    protected void drawInternal(GraphicsContext gc) {
        gc.drawImage(getSprite(), screenPosition.getX(), screenPosition.getY());
    }

    @Override
    public void simulate(double deltaTime) {

    }
}
