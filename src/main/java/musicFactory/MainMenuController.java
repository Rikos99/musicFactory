package musicFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.util.Optional;
import java.util.ResourceBundle;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.canvas.Canvas;
import javafx.scene.control.TextInputDialog;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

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
    void mainMenuStartGame(ActionEvent event)
    {
        TextInputDialog dialog = new TextInputDialog("");
        dialog.initStyle(StageStyle.UTILITY);
        dialog.setTitle("Přihlášení");
        dialog.setHeaderText("Zadejte své přihlašovací jméno.");
        dialog.setContentText("Jméno:");

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent())
        {
            System.out.println(result.get());
            System.out.println(regexTestName(result.get()) ? "FEI Person Found" : "FEI Person Not Found");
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
    }

    public void setMain(Main main)
    {
        this.main = main;
    }

    private boolean regexTestName(String name)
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
        return false;
    }
}