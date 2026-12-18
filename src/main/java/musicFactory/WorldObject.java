package musicFactory;

import javafx.geometry.Point2D;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

public abstract class WorldObject implements DrawableSimulable, Serializable
{
    public static final int spriteSize = 64;
    protected transient Image sprite;
    protected Point2D screenPosition;
    protected Point2D worldPosition;
    protected Direction direction;

    protected WorldObject(Image sprite, Point2D screenPosition, Point2D worldPosition, Direction direction)
    {
        this(sprite, worldPosition, direction);
        this.screenPosition = screenPosition;
    }
    protected WorldObject(Image sprite, Point2D worldPosition, Direction direction)
    {
        this.sprite = sprite;
        this.worldPosition = worldPosition;
        this.direction = direction != null ? direction : Direction.down;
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
    }

    public Rectangle2D getBoundingBox()
    {
        return new Rectangle2D(screenPosition.getX(), screenPosition.getY(), sprite.getWidth(), sprite.getHeight());
    }

    protected abstract void drawInternal(GraphicsContext gc);

    public Image getSprite() { return sprite; }
    public Point2D getScreenPosition() { return screenPosition; }
    public Point2D getWorldPosition() { return worldPosition; }

    private void writeObject(ObjectOutputStream stream) throws IOException
    {
        stream.defaultWriteObject();
    }
    private void readObject(ObjectInputStream stream) throws IOException, ClassNotFoundException
    {
        stream.defaultReadObject();
    }
}
