package musicFactory.Notes;

import javafx.geometry.Point2D;
import musicFactory.Direction;

public interface NoteReceiver
{
    boolean acceptNote(Note note, Point2D tile, Direction movingTo);
}
