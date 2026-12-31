package musicFactory;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import musicFactory.UI.GameController;
import musicFactory.UI.MainMenuController;

import java.io.File;
import java.io.IOException;
import java.net.URL;

public class Main extends Application
{
    public static void main(String[] args) {
        // Fix for black frames with FPS limiter turned on
        System.setProperty("prism.forceUploadingPainter", "true");
        launch(args);
    }

    private MainMenuController mainMenuController;
    private GameController gameController;
    private Stage primaryStage;
    private boolean inGame = false;

    @Override
    public void start(Stage primaryStage) throws Exception
    {
        // TODO move to settings menu
        Settings.init();
        if(!new File(Settings.settingsFileName).exists())
        {
            Settings.saveSettings();
        }

        Settings.loadSettings();

        this.primaryStage = primaryStage;
        try
        {
            switchToMenu();
            primaryStage.resizableProperty().set(false);
            primaryStage.setTitle("Music Factory - The Game");
            primaryStage.show();
            
            MainMenuController.setPrimaryStage(primaryStage);
            primaryStage.setOnCloseRequest(this::exitProgram);
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    public void stop() throws Exception
    {
        gameController.stop();
        super.stop();
    }

    private void exitProgram(WindowEvent evt)
    {
        /*
        if(inGame)
        {
            World.getWorld().saveWorld();
        }
         */
        System.exit(0);
    }

    public void switchToGame() throws IOException
    {
        inGame = true;
        World.getWorld().setMain(this);
        FXMLLoader gameLoader = new FXMLLoader(getClass().getResource("/musicFactory/game.fxml"));
        Parent root = gameLoader.load();
        gameController = gameLoader.getController();
        gameController.setMain(this);
        Scene scene = new Scene(root, Settings.getScreenWidth(), Settings.getScreenHeight());
        URL cssUrl = getClass().getResource("/musicFactory/application.css");
        scene.getStylesheets().add(cssUrl.toString());
        primaryStage.setScene(scene);
        gameController.startGame();

        scene.setOnKeyPressed(InputHandler::handlePress);
        scene.setOnKeyReleased(InputHandler::handleRelease);
    }

    public void switchToMenu() throws IOException
    {
        inGame = false;
        FXMLLoader menuLoader = new FXMLLoader(getClass().getResource("/musicFactory/mainMenu.fxml"));
        Parent root = menuLoader.load();
        mainMenuController = menuLoader.getController();
        mainMenuController.setMain(this);
        Scene scene = new Scene(root, Settings.getScreenWidth(), Settings.getScreenHeight());
        URL cssUrl = getClass().getResource("/musicFactory/application.css");
        scene.getStylesheets().add(cssUrl.toString());
        primaryStage.setScene(scene);

        scene.setOnKeyPressed(null);
        scene.setOnKeyReleased(null);
    }

    public GameController getGameController()
    {
        return gameController;
    }
}
