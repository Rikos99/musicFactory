package musicFactory.Blocks;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import musicFactory.Direction;
import musicFactory.Notes.Note;
import musicFactory.Notes.NoteReceiver;
import musicFactory.World;

import java.util.List;

public class Splitter extends PlaceableBlock implements NoteReceiver
{
    private Note first, second;
    private double progress;

    public Splitter(Point2D position, Direction direction) {
        super("blocks/crescendo-splitter.png", position, direction, 1);
    }

    @Override
    public List<Point2D> getTiles() {
        return List.of(worldPosition, sideTile());
    }

    private Point2D sideTile() {
        return worldPosition.add(direction.rotateCounter().step());
    }

    @Override
    public boolean isSolid() {
        return true;
    }

    @Override
    public boolean acceptNote(Note note, Point2D tile, Direction movingTo) {
        if(first != null || second != null || note.split() == null
                || !tile.equals(worldPosition) || movingTo != direction) {
            return false;
        }
        first = note.split();
        second = note.split();
        progress = 0;
        return true;
    }

    @Override
    public void simulate(double deltaTime) {
        progress = Math.min(1, progress + deltaTime);
        if(progress < 1) {
            return;
        }
        if(first != null && push(first, worldPosition)) {
            first = null;
        }
        if(second != null && push(second, sideTile())) {
            second = null;
        }
    }

    private boolean push(Note note, Point2D from) {
        Point2D target = from.add(direction.step());
        return World.getWorld().getObjectAt(target) instanceof NoteReceiver r
                && r.acceptNote(note, target, direction);
    }

    @Override
    protected void drawInternal(GraphicsContext gc) {
        Point2D center = screenPosition.add(32, 32).add(direction.rotateCounter().step().multiply(32));
        gc.translate(center.getX(), center.getY());
        gc.rotate(direction.angle());
        gc.drawImage(getSprite(), -32, -64, 64, 128);
    }

}
