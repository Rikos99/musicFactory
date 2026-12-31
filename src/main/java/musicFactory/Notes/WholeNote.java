package musicFactory.Notes;

public class WholeNote extends Note
{
    public WholeNote() {
        super("notes/whole.png");
    }

    @Override
    public Note split() {
        return new HalfNote();
    }
}
