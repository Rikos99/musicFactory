package musicFactory;

import javafx.scene.canvas.GraphicsContext;

import java.io.Serializable;

public interface DrawableSimulable extends Serializable
{
    void draw(GraphicsContext gc);
    void simulate(double deltaTime);
}
