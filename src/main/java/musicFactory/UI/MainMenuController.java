package musicFactory.UI;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.stage.StageStyle;
import musicFactory.Main;
import musicFactory.Settings;
import musicFactory.World;

public class MainMenuController extends Controller
{
    private Main main;

    @FXML
    private ResourceBundle resources;

    @FXML
    private URL location;

    @FXML
    private Button mainMenuButtonPlay;

    @FXML
    private Button mainMenuButtonQuit;

    @FXML
    private Button mainMenuButtonDeleteSave;

    @FXML
    private TextField mainMenuNickname;

    @FXML
    void mainMenuStartGame(ActionEvent event)
    {
        if(new File(World.worldSaveFileName).exists())
        {
            World.getWorld().loadWorld();
        }
        else
        {
            World.getWorld().generateWorld();
        }

        String name = mainMenuNickname.getText().strip();
        if(!name.equals(Settings.getNickname()))
        {
            Settings.setNickname(name);
            Settings.saveSettings();

            if(!name.isEmpty())
            {
                System.out.println(name);
                System.out.println(regexTestName(name));
            }
        }

        try
        {
            main.switchToGame();
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }

    }

    @FXML
    void mainMenuQuitGame(ActionEvent event)
    {
        System.exit(0);
    }

    @FXML
    void initialize()
    {
        assert mainMenuButtonPlay != null : "fx:id=\"buttonPlay\" was not injected: check your FXML file 'mainMenu.fxml'.";
        assert mainMenuButtonQuit != null : "fx:id=\"buttonQuit\" was not injected: check your FXML file 'mainMenu.fxml'.";

        boolean debug = Settings.DEBUG == 1;
        mainMenuButtonDeleteSave.setVisible(debug);
        mainMenuButtonDeleteSave.setManaged(debug);

        mainMenuNickname.setText(Settings.getNickname());
    }

    public void setMain(Main main)
    {
        this.main = main;
    }

    private boolean regexTestName(String name)
    {
        if(!name.isEmpty())
        {
            String url="https://www.fei.vsb.cz/460/cs/kontakt/lide/";
            try (BufferedReader in = new BufferedReader(new InputStreamReader(new URI(url).toURL().openStream())))
            {
                String fileContent = in.lines().collect(Collectors.joining("\n"));

                Pattern pattern = Pattern.compile(name);
                Matcher matcher = pattern.matcher(fileContent);
                if(matcher.find())
                {
                    return true;
                }
            }
            catch (IOException | URISyntaxException e)
            {
                e.printStackTrace();
            }
        }
        return false;
    }

    @FXML
    void mainMenuDeleteSave(ActionEvent event) {
        try {
            boolean deleted = Files.deleteIfExists(Path.of(World.worldSaveFileName));
            System.out.println(deleted ? "World save deleted" : "No world save to delete");
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }
}