package musicFactory;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

import java.io.IOException;
import java.util.Objects;

public class Main extends Application
{
    public static void main(String[] args) { launch(args); }

    private MainMenuController mainMenuController;
    private GameController gameController;
    private Stage primaryStage;

    @Override
    public void start(Stage primaryStage) throws Exception
    {
        try
        {
            this.primaryStage  = primaryStage;

            primaryStage.setScene(mainMenuScene);
            primaryStage.resizableProperty().set(false);
            primaryStage.setTitle("Music Factory - The Game");
            primaryStage.show();
            
            MainMenuController.setPrimaryStage(primaryStage);
            MainMenuController.setMainMenuScene(mainMenuScene);
            MainMenuController.setGameScene(gameScene);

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

    private void exitProgram(WindowEvent evt) { System.exit(0); }

    public void switchToGame() throws IOException
    {
        FXMLLoader gameLoader = new FXMLLoader(getClass().getResource("/musicFactory/game.fxml"));
        Parent gameRoot = gameLoader.load();
        Scene gameScene = new Scene(gameRoot, Settings.getScreenWidth(), Settings.getScreenHeight());
        gameScene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("application.css")).toExternalForm());
        gameController = gameLoader.getController();

        primaryStage.setScene(gameScene);
        gameController.startGame();

        gameScene.setOnKeyPressed(InputHandler::handlePress);
        gameScene.setOnKeyReleased(InputHandler::handleRelease);
    }

    private void switchToMenu() throws IOException
    {
        FXMLLoader mainMenuLoader = new FXMLLoader(getClass().getResource("/musicFactory/mainMenu.fxml"));
        Parent mainMenuRoot = mainMenuLoader.load();
        Scene mainMenuScene = new Scene(mainMenuRoot, Settings.getScreenWidth(), Settings.getScreenHeight());
        mainMenuScene.getStylesheets().add(Objects.requireNonNull(getClass().getResource("application.css")).toExternalForm());
        mainMenuController = mainMenuLoader.getController();
        mainMenuController.setMain(this);
        primaryStage.setScene(mainMenuScene);
    }

    public GameController getGameController()
    {
        return gameController;
    }
}
