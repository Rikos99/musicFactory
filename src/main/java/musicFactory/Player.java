package musicFactory;

import javafx.geometry.Point2D;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
// import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public class Player extends WorldObject {
    private double speed;
    private String nickname;
    private double frameTime;

    public Player() {
        this(new Point2D(0, 1));
    }

    public Player(Point2D worldPosition)
    {
        super
        (
            "player/down.png",
            new Point2D
            (
                Settings.getScreenWidth() / 2F - spriteSize / 2F,
                Settings.getScreenHeight() / 2F - spriteSize / 2F
            ),
            worldPosition,
            Direction.down,
                5
        );
        speed = 5;
        nickname = "";
    }

    @Override
    public void drawInternal(GraphicsContext gc)
    {
        switch (direction)
        {
            case up -> {sprite = ResourceManager.getSprite(Player.class, "player/up.png");}
            case down -> {sprite = ResourceManager.getSprite(Player.class, "player/down.png");}
            case left -> {sprite = ResourceManager.getSprite(Player.class, "player/left.png");}
            case right -> {sprite = ResourceManager.getSprite(Player.class, "player/right.png");}
            case up_right -> {sprite = ResourceManager.getSprite(Player.class, "player/up_right.png");}
            case up_left -> {sprite = ResourceManager.getSprite(Player.class, "player/up_left.png");}
            case down_right -> {sprite = ResourceManager.getSprite(Player.class, "player/down_right.png");}
            case down_left -> {sprite = ResourceManager.getSprite(Player.class, "player/down_left.png");}
        }
        gc.drawImage(getSprite(), screenPosition.getX(), screenPosition.getY());
    }

    @Override
    public void simulate(double deltaTime)
    {
        frameTime = Math.min(deltaTime, 0.1);
        // Input processing
        if (InputHandler.isKeyDown(Settings.RegisteredKeybinds.moveUp) && InputHandler.isKeyDown(Settings.RegisteredKeybinds.moveRight))
        {
            direction = Direction.up_right;
        }
        else if (InputHandler.isKeyDown(Settings.RegisteredKeybinds.moveUp) && InputHandler.isKeyDown(Settings.RegisteredKeybinds.moveLeft))
        {
            direction = Direction.up_left;
        }
        else if (InputHandler.isKeyDown(Settings.RegisteredKeybinds.moveDown) && InputHandler.isKeyDown(Settings.RegisteredKeybinds.moveRight))
        {
            direction = Direction.down_right;
        }
        else if (InputHandler.isKeyDown(Settings.RegisteredKeybinds.moveDown) && InputHandler.isKeyDown(Settings.RegisteredKeybinds.moveLeft))
        {
            direction = Direction.down_left;
        }
        else if (InputHandler.isKeyDown(Settings.RegisteredKeybinds.moveUp))
        {
            direction = Direction.up;
        }
        else if (InputHandler.isKeyDown(Settings.RegisteredKeybinds.moveDown))
        {
            direction = Direction.down;
        }
        else if (InputHandler.isKeyDown(Settings.RegisteredKeybinds.moveRight))
        {
            direction = Direction.right;
        }
        else if (InputHandler.isKeyDown(Settings.RegisteredKeybinds.moveLeft))
        {
            direction = Direction.left;
        }

        if (InputHandler.isMove()) {
            move();
        }
    }

    private static final double diagonalScale = Math.sqrt(0.5);

    private Point2D getNewPos() {
        Point2D newPos = null;

        switch (direction) {
            case up -> {
                newPos = new Point2D(0, -speed);
            }
            case down -> {
                newPos = new Point2D(0, speed);
            }
            case left -> {
                newPos = new Point2D(-speed, 0);
            }
            case right -> {
                newPos = new Point2D(speed, 0);
            }
            case up_right -> {
                newPos = new Point2D(speed * diagonalScale, -speed * diagonalScale);
            }
            case up_left -> {
                newPos = new Point2D(-speed * diagonalScale, -speed * diagonalScale);
            }
            case down_right -> {
                newPos = new Point2D(speed * diagonalScale, speed * diagonalScale);
            }
            case down_left -> {
                newPos = new Point2D(-speed * diagonalScale, speed * diagonalScale);
            }
        }
        return newPos.multiply(frameTime);
    }

    private static final double MARGIN = 0.1; // 0.8 x 0.8 tile hitbox
    private static final double EPSILON = 1e-9; // dotknutí hrany =/= kolize

    public void move() {
        Point2D step = getNewPos();
        double x = worldPosition.getX() + step.getX();
        double y = worldPosition.getY();

        if(collides(x, y))
        {
            x = step.getX() > 0
                    ? Math.floor(x + 1 - MARGIN) - (1 - MARGIN)
                    : Math.floor(x + MARGIN) + 1 - MARGIN;
        }
        y += step.getY();
        if(collides(x, y))
        {
            y = step.getY() > 0
                    ? Math.floor(y + 1 - MARGIN) - (1 - MARGIN)
                    : Math.floor(y + MARGIN) + 1 - MARGIN;
        }
        worldPosition = new Point2D(x, y);
    }

    private boolean collides(double x, double y) {
        int lastX = (int) Math.floor(x + 1 - MARGIN - EPSILON);
        int lastY = (int) Math.floor(y + 1 - MARGIN - EPSILON);

        for (int i = (int) Math.floor(x + MARGIN + EPSILON); i <= lastX; i++) {
            for (int j = (int) Math.floor(y + MARGIN + EPSILON); j <= lastY; j++) {
                WorldObject object = World.getWorld().getObjectAt(new Point2D(i, j));
                if (object != null && object.isSolid()) {
                    return true;
                }
            }
        }
        return false;
    }

    public double getSpeed() {
        return speed;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }
}