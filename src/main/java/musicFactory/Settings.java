package musicFactory;


import javafx.scene.input.KeyCode;

import java.io.*;
import java.util.HashMap;

public class Settings
{
    public static final int DEBUG = 1;

    public static final String settingsFileName = "settings.txt";

    private static int screenWidth = 1280;
    private static int screenHeight = 720;

    private static String nickname = "";

    private static int targetFps = 60;

    private static HashMap<String, KeyCode> keyBinds = new HashMap<>();

    public enum RegisteredKeybinds
    {
        moveUp,
        moveDown,
        moveLeft,
        moveRight,
        openMenu,
        rotate,
        rotateModifier,
        hotbar1,
        hotbar2,
        hotbar3,
        hotbar4,
        hotbar5
    }

    public static void init()
    {
        keyBinds.put(RegisteredKeybinds.moveUp.name(), KeyCode.W);
        keyBinds.put(RegisteredKeybinds.moveDown.name(), KeyCode.S);
        keyBinds.put(RegisteredKeybinds.moveLeft.name(), KeyCode.A);
        keyBinds.put(RegisteredKeybinds.moveRight.name(), KeyCode.D);
        keyBinds.put(RegisteredKeybinds.openMenu.name(), KeyCode.ESCAPE);
        keyBinds.put(RegisteredKeybinds.rotate.name(), KeyCode.R);
        keyBinds.put(RegisteredKeybinds.rotateModifier.name(), KeyCode.SHIFT);
        keyBinds.put(RegisteredKeybinds.hotbar1.name(), KeyCode.DIGIT1);
        keyBinds.put(RegisteredKeybinds.hotbar2.name(), KeyCode.DIGIT2);
        keyBinds.put(RegisteredKeybinds.hotbar3.name(), KeyCode.DIGIT3);
        keyBinds.put(RegisteredKeybinds.hotbar4.name(), KeyCode.DIGIT4);
        keyBinds.put(RegisteredKeybinds.hotbar5.name(), KeyCode.DIGIT5);

        for(KeyCode keyCode : keyBinds.values())
        {
            InputHandler.initKey(keyCode);
        }
    }

    public static int getScreenWidth() {
        return screenWidth;
    }
    public static void setScreenWidth(int screenWidth) {
        Settings.screenWidth = screenWidth;
    }
    public static int getScreenHeight() {
        return screenHeight; }
    public static void setScreenHeight(int screenHeight) {
        Settings.screenHeight = screenHeight;
    }
    public static KeyCode getKeyCode(String key) {
        return keyBinds.get(key);
    }
    public static void setKeyCode(String key, KeyCode keyCode) {
        keyBinds.replace(key, keyCode);
    }
    public static KeyCode getKeyCode(RegisteredKeybinds keybind) {
        return keyBinds.get(keybind.name());
    }
    public static void setKeyCode(RegisteredKeybinds keybind, KeyCode keyCode) {
        keyBinds.replace(keybind.name(), keyCode);
    }
    public static String getNickname() {
        return nickname;
    }
    public static void setNickname(String nickname) {
        Settings.nickname = nickname;
    }
    public static int getTargetFps() {
        return targetFps;
    }
    public static void setTargetFps(int targetFps) {
        Settings.targetFps = targetFps;
    }

    public static void saveSettings()
    {
        try(BufferedWriter bw = new BufferedWriter(new FileWriter(settingsFileName)))
        {
            bw.write(String.format("ScreenWidth:%d\n", screenWidth));
            bw.write(String.format("ScreenHeight:%d\n", screenHeight));
            bw.write(String.format("Nickname:%s\n", nickname));
            bw.write(String.format("TargetFPS:%d\n", targetFps));
            for (String key : keyBinds.keySet())
            {
                bw.write(key + ":" + keyBinds.get(key) + "\n");
            }

            System.out.println("Settings saved");
        }
        catch (IOException e)
        {
            e.printStackTrace();
        }
    }

    public static void loadSettings()
    {
        int lineNumber = -1;

        try(BufferedReader br = new BufferedReader(new FileReader(settingsFileName)))
        {
            lineNumber = 1;
            String line = br.readLine();
            while (line != null)
            {
                String[] split = line.split(":", 2);
                if(split.length != 2)
                {
                    throw new Exception(String.format("An error occured during loading score. On line %d should be 2 values but %d values were provided.", lineNumber, split.length));
                }
                switch(split[0])
                {
                    case "ScreenWidth" -> { screenWidth = Integer.parseInt(split[1]); }
                    case "ScreenHeight" -> { screenHeight = Integer.parseInt(split[1]); }
                    case "Nickname" -> { nickname = split[1]; }
                    case "TargetFPS" -> { targetFps = Integer.parseInt(split[1]); }
                    default -> { keyBinds.replace(split[0], KeyCode.valueOf(split[1])); }
                }
                line = br.readLine();
                lineNumber++;
            }

            System.out.println("Settings loaded");
        }
        catch (IOException e)
        {
            e.printStackTrace();
        }
        catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // TODO Settings check method: if match -> no save
}
