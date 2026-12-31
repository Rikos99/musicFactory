package musicFactory;

import javafx.scene.image.Image;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class ResourceManager
{
    private static Map<String, Image> sprites = new HashMap<>();

    public static Image getSprite(Class<?> className, String spriteName)
    {
        spriteName = "sprites/" + spriteName;
        if(sprites.containsKey(spriteName))
        {
            return sprites.get(spriteName);
        }
        else
        {
            Image sprite = new Image(Objects.requireNonNull(className.getResourceAsStream(spriteName)));
            sprites.put(spriteName, sprite);
            return sprite;
        }
    }
}
