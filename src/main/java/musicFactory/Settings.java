package musicFactory;


import javafx.scene.input.KeyCode;

import java.io.*;

public class Settings
{
    public static final int DEBUG = 1;

    public static final String settingsFileName = "settings.txt";

    private static int screenWidth = 1280;
    private static int screenHeight = 720;

    private static KeyCode moveUpKey = KeyCode.W;
    private static KeyCode moveDownKey = KeyCode.S;
    private static KeyCode moveLeftKey  = KeyCode.A;
    private static KeyCode moveRightKey  = KeyCode.D;

    public static int getScreenWidth() { return screenWidth; }
    public static void setScreenWidth(int screenWidth) { Settings.screenWidth = screenWidth; }
    public static int getScreenHeight() { return screenHeight; }
    public static void setScreenHeight(int screenHeight) { Settings.screenHeight = screenHeight; }
    public static KeyCode getMoveUpKey() { return moveUpKey; }
    public static void setMoveUpKey(KeyCode moveUpKey) { Settings.moveUpKey = moveUpKey; }
    public static KeyCode getMoveDownKey() { return moveDownKey; }
    public static void setMoveDownKey(KeyCode moveDownKey) { Settings.moveDownKey = moveDownKey; }
    public static KeyCode getMoveLeftKey() { return moveLeftKey; }
    public static void setMoveLeftKey(KeyCode moveLeftKey) { Settings.moveLeftKey = moveLeftKey; }
    public static KeyCode getMoveRightKey() { return moveRightKey; }
    public static void setMoveRightKey(KeyCode moveRightKey) { Settings.moveRightKey = moveRightKey; }

    public static void saveSettings()
    {
        try(BufferedWriter bw = new BufferedWriter(new FileWriter(settingsFileName)))
        {
            bw.write(String.format("ScreenWidth:%d\n", screenWidth));
            bw.write(String.format("ScreenHeight:%d\n", screenHeight));
            bw.write(String.format("MoveUpKey:%s\n", moveUpKey.toString()));
            bw.write(String.format("MoveDownKey:%s\n", moveDownKey.toString()));
            bw.write(String.format("MoveLeftKey:%s\n", moveLeftKey.toString()));
            bw.write(String.format("MoveRightKey:%s\n", moveRightKey.toString()));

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
                String[] split = line.split(":");
                if(split.length != 2)
                {
                    throw new Exception(String.format("An error occured during loading score. On line %d should be 2 values but %d values were provided.", lineNumber, split.length));
                }
                switch(split[0])
                {
                    case "ScreenWidth" -> { screenWidth = Integer.parseInt(split[1]); }
                    case "ScreenHeight" -> { screenHeight = Integer.parseInt(split[1]); }
                    case "MoveUpKey" -> { moveUpKey = KeyCode.valueOf(split[1]); }
                    case "MoveDownKey" -> { moveDownKey = KeyCode.valueOf(split[1]); }
                    case "MoveLeftKey" -> { moveLeftKey = KeyCode.valueOf(split[1]); }
                    case "MoveRightKey" -> { moveRightKey = KeyCode.valueOf(split[1]); }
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
