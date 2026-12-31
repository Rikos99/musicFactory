package musicFactory.Blocks;

import javafx.geometry.Point2D;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import musicFactory.*;
import musicFactory.Notes.Note;
import musicFactory.Notes.NoteReceiver;

public class Staff extends PlaceableBlock implements NoteReceiver {
    private Note note;
    private double progress;
    public Staff(Point2D position, Direction direction) {
        super("blocks/staff.png", position, direction, 1);
    }

    @Override
    public boolean acceptNote(Note incoming, Point2D tile, Direction movingTo) {
        if(note != null) {
            return false;
        }
        note = incoming;
        progress = 0;
        return true;
    }

    @Override
    public void simulate(double deltaTime) {
        if (note == null) {
            return;
        }
        progress = Math.min(1, progress + deltaTime);
        if (progress >= 1
                && World.getWorld().getObjectAt(worldPosition.add(direction.step())) instanceof NoteReceiver next
                && next.acceptNote(note, worldPosition.add(direction.step()), direction)) {
            note = null;
        }
    }

    @Override
    protected void drawInternal(GraphicsContext gc) {
        gc.translate(screenPosition.getX() + 32, screenPosition.getY() + 32);
        gc.rotate(direction.angle());
        gc.drawImage(getSprite(), -32, -32);
    }

    public void drawNote(GraphicsContext gc) {
        if (note == null) {
            return;
        }
        Point2D position = screenPosition.add(32, 32).add(direction.step().multiply((progress - 0.5) * 64));
        note.draw(gc, position.getX(), position.getY());
    }
}
