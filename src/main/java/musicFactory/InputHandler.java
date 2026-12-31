package musicFactory;

import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

import java.util.HashMap;

public class InputHandler
{
    private static HashMap<KeyCode, Boolean> keyState = new HashMap<>();

    public static void initKey(KeyCode keyCode)
    {
        keyState.put(keyCode, false);
    }

    public static void handlePress(KeyEvent keyEvent)
    {
        keyState.replace(resolve(keyEvent), true);
    }
    public static void handleRelease(KeyEvent keyEvent)
    {
        keyState.replace(resolve(keyEvent), false);
        if(keyEvent.getCode() == Settings.getKeyCode(Settings.RegisteredKeybinds.moveUp) ||
            keyEvent.getCode() == Settings.getKeyCode(Settings.RegisteredKeybinds.moveDown) ||
            keyEvent.getCode() == Settings.getKeyCode(Settings.RegisteredKeybinds.moveRight) ||
            keyEvent.getCode() == Settings.getKeyCode(Settings.RegisteredKeybinds.moveLeft)) {
            World.getWorld().getPlayer().setDirection(Direction.down);
        }
    }
    public static boolean isKeyDown(Settings.RegisteredKeybinds keybind)
    {
        return keyState.get(Settings.getKeyCode(keybind));
    }
    public static boolean isMove()
    {
        return InputHandler.isKeyDown(Settings.RegisteredKeybinds.moveUp) ||
                InputHandler.isKeyDown(Settings.RegisteredKeybinds.moveRight) ||
                InputHandler.isKeyDown(Settings.RegisteredKeybinds.moveLeft) ||
                InputHandler.isKeyDown(Settings.RegisteredKeybinds.moveDown);
    }
    public static void clearStates()
    {
        for (KeyCode keyCode : keyState.keySet())
        {
            keyState.replace(keyCode, false);
        }
    }

    private static KeyCode resolve(KeyEvent keyEvent) {
        String text = keyEvent.getText().toLowerCase();
        if(text.length() == 1)
        {
            int index = "+ěščřžýáíé".indexOf(text);
            if(index >= 0) {
                return KeyCode.valueOf("DIGIT" + (index + 1));
            }
        }
        return keyEvent.getCode();
    }
}
