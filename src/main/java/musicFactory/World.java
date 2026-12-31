package musicFactory;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import musicFactory.Blocks.Instrument;
import musicFactory.Blocks.PlaceableBlock;
import musicFactory.Blocks.Staff;
import musicFactory.Blocks.TrebleClef;
import musicFactory.Notes.*;

import java.io.*;
import java.util.*;

public class World implements DrawableSimulable, NoteDeliveredListener
{
    public final static Random RANDOM = new Random();
    private static World instance;

    public static String worldSaveFileName = "world.save";

    private final Image backgroundTile;
    private final Point2D backgroundOffset;

    private final List<WorldObject> worldObjects = new ArrayList<>();
    private Player player;
    private Main main;

    private final static List<Map<Class<? extends Note>, Integer>> LEVELS = List.of
    (
        Map.of(WholeNote.class, 10),
        Map.of(WholeNote.class, 10, HalfNote.class, 20),
        Map.of(HalfNote.class, 20, QuarterNote.class, 40),
        Map.of(QuarterNote.class, 40, EighthNote.class, 80)
    );
    private int level;
    private HashMap<Class<? extends Note>, Integer> delivered = new HashMap<>();

    private World()
    {
        backgroundTile = ResourceManager.getSprite(getClass(), "tileBG.png");
        backgroundOffset = new Point2D
        (
        64 - (((Settings.getScreenWidth() / 2F) - (WorldObject.spriteSize / 2F)) % 64),
        64 - (((Settings.getScreenHeight() / 2F) - (WorldObject.spriteSize / 2F)) % 64)
        );
    }

    public static World getWorld()
    {
        if(instance == null)
        {
            instance = new World();
        }
        return instance;
    }


    @Override
    public void draw(GraphicsContext gc)
    {
        Point2D playerPos = World.getWorld().getPlayer().getWorldPosition();
        Point2D playerOffset = new Point2D(playerPos.getX() - (int) playerPos.getX(), playerPos.getY() - (int) playerPos.getY());
        // System.out.println("Pos: " + playerPos.getX() + ":" + playerPos.getY() + " | Off : " + playerOffset.getX() + ":" + playerOffset.getY());

        for (int x = (int) (0 - backgroundOffset.getX() - 128); x < Settings.getScreenWidth() + 128; x += 64)
        {
            for (int y = (int) (0 - backgroundOffset.getY() - 128); y < Settings.getScreenWidth() + 128; y += 64)
            {
                gc.drawImage(backgroundTile, x - playerOffset.getX() * WorldObject.spriteSize, y - playerOffset.getY() * WorldObject.spriteSize);
            }
        }
        worldObjects.sort(Comparator.comparingInt(WorldObject::getZIndex));

        for (WorldObject o : worldObjects) {
            if (o.getZIndex() < player.getZIndex()) {
                o.draw(gc);
            }
        }
        for (WorldObject o : worldObjects) {
            if (o instanceof Staff s) {
                s.drawNote(gc);
            }
        }
        for (WorldObject o : worldObjects) {
            if (o.getZIndex() >= player.getZIndex()) {
                o.draw(gc);
            }
        }
        main.getGameController().drawSelection(gc);
    }

    @Override
    public void simulate(double deltaTime)
    {
        if(InputHandler.isKeyDown(Settings.RegisteredKeybinds.openMenu))
        {
            main.getGameController().stop();
        }

        for (DrawableSimulable object : worldObjects)
        {
            object.simulate(deltaTime);
        }

        main.getGameController().updateDebugLabel(player.getWorldPosition());
        main.getGameController().updateNotesLeft();
        main.getGameController().handleInput();
    }

    public List<WorldObject> getWorldObjects() { return worldObjects; }

    public Player getPlayer() { return player; }

    public void setMain(Main main) { this.main = main; }

    public void saveWorld()
    {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(worldSaveFileName)))
        {
            for (WorldObject worldObject : worldObjects)
            {
                oos.writeObject(worldObject);
            }
            oos.writeObject(null); // manuální EOF, aby při loadování nevyskakovala EOFException
            oos.writeInt(level);
            oos.writeObject(delivered);
            worldObjects.clear();
            System.out.println("World saved");
        }
        catch (IOException e)
        {
            e.printStackTrace();
        }
    }

    public void loadWorld()
    {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(worldSaveFileName)))
        {
            Object object = ois.readObject();
            while (object != null)
            {
                if(object instanceof WorldObject w)
                {
                    if(object instanceof Player p)
                    {
                        player = p;
                    }
                    worldObjects.add(w);
                }

                object = ois.readObject();
            }
            level = ois.readInt();
            delivered = (HashMap<Class<? extends Note>, Integer>) ois.readObject();
            System.out.println("World loaded");
        }
        catch(IOException e)
        {
            e.printStackTrace();
        }
        catch (ClassNotFoundException e)
        {
            throw new RuntimeException(e);
        }
    }

    public void generateWorld()
    {
        level = 0;
        delivered.clear();
        player = new Player();
        worldObjects.add(player);

        worldObjects.add(new TrebleClef(new Point2D(0, 0)));

        int instrumentCount = 20;
        for (int i = 0; i < instrumentCount; i++)
        {
            Point2D randomPos;
            boolean exists;
            do
            {
                int lowerBound = -25, upperBound = 25;
                randomPos = new Point2D(RANDOM.nextInt(lowerBound, upperBound), RANDOM.nextInt(lowerBound, upperBound));
                exists = false;
                for (WorldObject worldObject : worldObjects)
                {
                    if (worldObject.getWorldPosition().equals(randomPos))
                    {
                        exists = true;
                        break;
                    }
                }
            }
            while (exists);

            worldObjects.add(new Instrument(Instrument.InstrumentType.guitar, randomPos));
        }
    }

    public WorldObject getObjectAt(Point2D tile)
    {
        for (WorldObject o : worldObjects)
        {
            if (!(o instanceof Player) && o.occupies(tile)) {
                return o;
            }
        }
        return null;
    }
    public void removeAt(Point2D tile)
    {
        worldObjects.removeIf(o -> o instanceof PlaceableBlock
            && o.getWorldPosition().equals(tile));
    }

    public boolean isFree(PlaceableBlock block) {
        for (Point2D tile : block.getTiles()) {
            WorldObject other = getObjectAt(tile);
            if(other != null && other != block) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void noteDelivered(Note note) {
        if(level >= LEVELS.size()) {
            return;
        }
        // uloží 1 pro notu, jestli není přidaná, jinak přičte
        delivered.merge(note.getClass(), 1, Integer::sum);
        // posune se na další level, pokud jsou všechny potřebné noty posbírané
        if(getCurrentGoal().keySet().stream().allMatch(type -> getNotesLeft(type) == 0)) {
            level++;
            delivered.clear();
        }
    }

    public Map<Class<? extends Note>, Integer> getCurrentGoal() {
        // současný nebo prázdný level (po posledním)
        return level < LEVELS.size() ? LEVELS.get(level) : Map.of();
    }

    public int getNotesLeft(Class<? extends Note> type) {
        return Math.max(0, getCurrentGoal().getOrDefault(type, 0) - delivered.getOrDefault(type, 0));
    }
    public int getLevel() {
        return level;
    }

    public boolean isSplitterUnlocked() {
        return level >= 1;
    }
}
