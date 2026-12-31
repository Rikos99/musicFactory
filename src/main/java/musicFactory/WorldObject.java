package musicFactory;

import javafx.geometry.Point2D;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.io.*;
import java.util.List;

public abstract class WorldObject implements DrawableSimulable, Serializable
{
    public static final int spriteSize = 64;
    protected transient Image sprite;
    private String spriteName;
    protected transient Point2D screenPosition;
    protected transient Point2D worldPosition;
    protected Direction direction;
    protected int zIndex;

    protected WorldObject(String spriteName, Point2D screenPosition, Point2D worldPosition, Direction direction, int zIndex)
    {
        this(spriteName, worldPosition, direction, zIndex);
        this.screenPosition = screenPosition;
    }
    protected WorldObject(String spriteName, Point2D worldPosition, Direction direction, int zIndex)
    {
        this.spriteName = spriteName;
        this.sprite = ResourceManager.getSprite(WorldObject.class, spriteName);
        this.worldPosition = worldPosition;
        this.direction = direction != null ? direction : Direction.down;
        this.zIndex = zIndex;
    }

    public boolean isSolid() {
        return false;
    }

    public List<Point2D> getTiles() {
        return List.of(worldPosition);
    }

    public boolean occupies(Point2D tile) {
        return getTiles().contains(tile);
    }

    @Override
    public final void draw(GraphicsContext gc)
    {
        gc.save();
        updateScreenPosition();
        drawInternal(gc);
        gc.restore();
    }

    private void updateScreenPosition()
    {
        if(!(this instanceof Player))
        {
            Player player = World.getWorld().getPlayer();
            screenPosition = player.getScreenPosition().add(worldPosition.subtract(player.getWorldPosition()).multiply(spriteSize));
        }
        else
        {
            screenPosition = new Point2D (Settings.getScreenWidth() / 2F - spriteSize / 2F,
                                        Settings.getScreenHeight() / 2F - spriteSize / 2F );
        }
    }

    public Rectangle2D getBoundingBox()
    {
        return new Rectangle2D(screenPosition.getX(), screenPosition.getY(), sprite.getWidth(), sprite.getHeight());
    }

    protected abstract void drawInternal(GraphicsContext gc);

    public Image getSprite() {
        return sprite;
    }
    public Point2D getScreenPosition() {
        return screenPosition;
    }
    public Point2D getWorldPosition() {
        return worldPosition;
    }
    public int getZIndex() {
        return zIndex;
    }
    public Direction getDirection() {
        return direction;
    }

    @Serial
    private void writeObject(ObjectOutputStream stream) throws IOException
    {
        stream.defaultWriteObject();
        stream.writeDouble(worldPosition.getX());
        stream.writeDouble(worldPosition.getY());
    }

    @Serial
    private void readObject(ObjectInputStream stream) throws IOException, ClassNotFoundException
    {
        stream.defaultReadObject();
        worldPosition = new Point2D(stream.readDouble(), stream.readDouble());
        sprite = ResourceManager.getSprite(WorldObject.class, spriteName);
        if(this instanceof Player)
        {
            updateScreenPosition();
        }
    }
}
