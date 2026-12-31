package musicFactory.Notes;

public class QuarterNote extends Note
{
    public  QuarterNote() {
        super("notes/quarter.png");
    }

    @Override
    public Note split() {
        return new EighthNote();
    }
}
