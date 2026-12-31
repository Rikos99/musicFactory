package musicFactory.Notes;

import javafx.scene.canvas.GraphicsContext;
import musicFactory.ResourceManager;

import java.io.Serializable;

public abstract class Note implements Serializable
{
    private final String spriteName;

    protected Note(String spriteName) {
        this.spriteName = spriteName;
    }

    public void draw(GraphicsContext gc, double centerX,  double centerY) {
        gc.drawImage(ResourceManager.getSprite(musicFactory.World.class, spriteName), centerX - 24, centerY - 24, 48, 48);
    }
    public abstract Note split();
}
