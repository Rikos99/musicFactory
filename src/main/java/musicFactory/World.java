package musicFactory;

import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.io.*;
import java.util.*;

public class World implements DrawableSimulable
{
    private static World instance;

    private static String worldSaveFileName = "world.save";

    private Image backgroundTile;
    private Point2D backgroundOffset;
    private final List<WorldObject> worldObjects = new ArrayList<>();
    private Player player;
    private Main main;

    public final static Random random = new Random();

    private World()
    {
        backgroundTile = ResourceManager.getSprite(getClass(), "sprites/tileBG.png");
        backgroundOffset = new Point2D
        (
        64 - (((Settings.getScreenWidth() / 2F) - (WorldObject.spriteSize / 2F)) % 64),
        64 - (((Settings.getScreenHeight() / 2F) - (WorldObject.spriteSize / 2F)) % 64)
        );

        if(new File(worldSaveFileName).exists())
        {
            loadWorld();
        }
        else
        {
            generateWorld();
        }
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

        for (int x = (int) (0 - backgroundOffset.getX()); x < Settings.getScreenWidth(); x += 64)
        {
            for (int y = (int) (0 - backgroundOffset.getY()); y < Settings.getScreenWidth(); y += 64)
            {
                gc.drawImage(backgroundTile, x - playerOffset.getX() * WorldObject.spriteSize, y - playerOffset.getY() * WorldObject.spriteSize);
            }
        }
        for (DrawableSimulable worldObject : worldObjects)
        {
            worldObject.draw(gc);
        }
    }

    @Override
    public void simulate(double deltaTime)
    {
        for (DrawableSimulable object : worldObjects)
        {
            object.simulate(deltaTime);
        }

        for (DrawableSimulable o1 : worldObjects)
        {
            if(o1 instanceof Collidable c1)
            {
                for (DrawableSimulable o2 : worldObjects)
                {
                    if(!o1.equals(o2) && o2 instanceof Collidable c2)
                    {
                        if(c1.intersect(c2.getBoundingBox()))
                        {
                            c1.hitBy(c2);
                            c2.hitBy(c1);
                            // System.out.println(c1.getClass().getSimpleName() + " collided with " + c2.getClass().getSimpleName());
                        }
                    }
                }
            }
        }

        main.getGameController().updateDebugLabel(player.getWorldPosition());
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
                if(object instanceof Player p)
                {
                    player = new Player(p.worldPosition);
                    worldObjects.add(p);
                }
                else if(object instanceof WorldObject w)
                {
                    worldObjects.add();
                }

                object = ois.readObject();
            }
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

    private void generateWorld()
    {
        player = new Player();
        worldObjects.add(player);

        for (int i = 0; i < 5; i++)
        {
            Point2D randomPos;
            boolean exists;
            do
            {
                randomPos = new Point2D(random.nextInt(-5, 5), random.nextInt(-5, 5));
                exists = false;
                for (DrawableSimulable worldObject : worldObjects)
                {
                    if(((WorldObject) worldObject).getWorldPosition().equals(randomPos))
                    {
                        exists = true;
                    }
                }
            }
            while (exists);

            worldObjects.add(new Instrument(Instrument.InstrumentType.guitar, randomPos));
        }
    }
}
