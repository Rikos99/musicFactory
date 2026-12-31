package musicFactory.Notes;

public class HalfNote extends Note
{
    public HalfNote() {
        super("notes/half.png");
    }

    @Override
    public Note split() {
        return new QuarterNote();
    }
}
