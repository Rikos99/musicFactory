package musicFactory.UI;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.*;
import javafx.geometry.Point2D;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.paint.Color;
import musicFactory.*;
import musicFactory.Blocks.PlaceableBlock;
import musicFactory.Blocks.Splitter;
import musicFactory.Blocks.Staff;
import musicFactory.Blocks.Trash;
import musicFactory.Notes.Note;


public class GameController extends Controller
{
    private Main main;

    private static Renderer renderer;

    @FXML
    private ResourceBundle resources;

    @FXML
    private URL location;

    @FXML
    private Canvas gameCanvas;

    @FXML
    private Label gameDebugInfo;

    @FXML
    private Label gameNotesLeft;

    @FXML
    private ToggleGroup hotbar;

    private Direction placeDirection = Direction.right;

    @FXML
    private ToggleButton splitterButton;

    @FXML
    void initialize()
    {
        assert gameCanvas != null : "fx:id=\"gameCanvas\" was not injected: check your FXML file 'game.fxml'.";
        assert gameDebugInfo != null : "fx:id=\"gameDebugInfo\" was not injected: check your FXML file 'game.fxml'.";
        assert gameNotesLeft != null : "fx:id=\"gameNotesLeft\" was not injected: check your FXML file 'game.fxml'.";

        gameCanvas.setHeight(Settings.getScreenHeight());
        gameCanvas.setWidth(Settings.getScreenWidth());
        updateArrows();
    }

    public void stop()
    {
        InputHandler.clearStates();
        renderer.stop();
        try {
            main.switchToMenu();
            World.getWorld().saveWorld();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static Renderer getRenderer()
    {
        return renderer;
    }

    public void updateDebugLabel(Point2D worldPosition)
    {
        gameDebugInfo.setText(String.format("x: %.2f, y: %.2f", worldPosition.getX(), worldPosition.getY()));
    }

    public void updateNotesLeft()
    {
        World world = World.getWorld();
        splitterButton.setDisable(!world.isSplitterUnlocked());
        if(world.getCurrentGoal().isEmpty())
        {
            gameNotesLeft.setText("You win!");
            return;
        }
        StringBuilder text = new StringBuilder("Level " + (world.getLevel() + 1));
        for (Class<? extends Note> type : world.getCurrentGoal().keySet())
        {
            text.append(" | ").
                append(type.getSimpleName().replace("Note", "")).
                append(": ").append(world.getNotesLeft(type)).
                append(" left");
        }
        gameNotesLeft.setText(text.toString());
    }

    public void startGame()
    {
        renderer = new Renderer(gameCanvas);
        renderer.start();
    }

    public void setMain(Main main)
    {
        this.main = main;
    }

    private PlaceableBlock selected;

    @FXML
    void canvasPressed(MouseEvent event)
    {
        World world = World.getWorld();
        Player player = world.getPlayer();
        // screenPos -> tile
        Point2D pos = new Point2D(event.getX(), event.getY())
                .subtract(player.getScreenPosition())
                .multiply(1.0 / WorldObject.spriteSize)
                .add(player.getWorldPosition());
        Point2D tile = new Point2D(Math.floor(pos.getX()), Math.floor(pos.getY()));
        // remove tile
        if (event.getButton() == MouseButton.SECONDARY) {
            world.removeAt(tile);
            if(selected != null && selected.getWorldPosition().equals(tile)) {
                selected = null;
            }
            return;
        }
        if (event.getButton() != MouseButton.PRIMARY) {
            return;
        }
        // select tile
        WorldObject clicked = world.getObjectAt(tile);
        if(clicked != null) {
            selected = clicked instanceof PlaceableBlock b && b != selected ? b : null;
            placeDirection = clicked.getDirection();
            updateArrows();
            return;
        }
        selected = null;

        if(hotbar.getSelectedToggle() == null) {
            return;
        }
        PlaceableBlock block = createBlock((String) hotbar.getSelectedToggle().getUserData(), tile);

        Point2D playerPos = player.getWorldPosition();
        boolean onPlayer = block.getTiles().stream().anyMatch(t ->
                new Rectangle2D(playerPos.getX(), playerPos.getY(), 1, 1).intersects(t.getX(), t.getY(), 1, 1));

        if(!onPlayer && world.isFree(block)) {
            world.getWorldObjects().add(block);
        }
    }
    // TODO přidat case pro nové blocky
    private PlaceableBlock createBlock(String type, Point2D tile)
    {
        return switch (type) {
            case "staff" -> new Staff(tile, placeDirection);
            case "splitter" -> new Splitter(tile, placeDirection);
            case "trash" -> new Trash(tile, placeDirection);
            default -> throw new IllegalArgumentException("Invalid block type: " + type);
        };
    }

    private void rotate(boolean counter) {
        if(selected != null) {
            selected.rotate(counter);
            return;
        }
        placeDirection = counter ? placeDirection.rotateCounter() : placeDirection.rotate();
        updateArrows();
    }

    private void updateArrows() {
        String arrow = switch (placeDirection) {
            case up -> "↑";
            case down -> "↓";
            case left -> "←";
            default -> "→";
        };
        for (Toggle toggle : hotbar.getToggles()) {
            ToggleButton toggleButton = (ToggleButton) toggle;
            toggleButton.setGraphic(new Label(arrow));
            toggleButton.setContentDisplay(ContentDisplay.RIGHT);
        }
    }

    private boolean rotateWasDown;

    public void handleInput()
    {
        selectByKey();

        boolean rotateDown = InputHandler.isKeyDown(Settings.RegisteredKeybinds.rotate);
        if (rotateDown && !rotateWasDown)
        {
            rotate(InputHandler.isKeyDown(Settings.RegisteredKeybinds.rotateModifier));
        }
        rotateWasDown = rotateDown;
    }

    public void drawSelection(GraphicsContext gc)
    {
        if(selected == null) {
            return;
        }
        Point2D position = selected.getScreenPosition();
        gc.save();
        gc.setStroke(Color.RED);
        gc.setLineWidth(3);

        for (Point2D tile : selected.getTiles()) {
            Point2D corner = position.add(tile.subtract(selected.getWorldPosition()).multiply(WorldObject.spriteSize));
            gc.strokeRect(corner.getX(), corner.getY(), WorldObject.spriteSize, WorldObject.spriteSize);
        }

        gc.restore();
    }

    private int heldSlot = -1;

    private void selectByKey() {
        Settings.RegisteredKeybinds[] keys = {
                Settings.RegisteredKeybinds.hotbar1,
                Settings.RegisteredKeybinds.hotbar2,
                Settings.RegisteredKeybinds.hotbar3,
                Settings.RegisteredKeybinds.hotbar4,
                Settings.RegisteredKeybinds.hotbar5
        };

        int pressed = -1;
        for(int i = 0; i < keys.length; i++) {
            if(InputHandler.isKeyDown(keys[i])) {
                pressed = i;
            }
        }

        if(pressed != heldSlot && pressed >= 0 && pressed < hotbar.getToggles().size()) {
            ToggleButton button = (ToggleButton) hotbar.getToggles().get(pressed);
            if(!button.isDisable()) {
                button.setSelected(!button.isSelected());
            }
        }
        heldSlot = pressed;
    }
}
