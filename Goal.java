import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Goal {
    private double x, y;
    public static final double SIZE = 22;

    Goal(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public void render(GraphicsContext gc, double cameraX) {
        gc.setFill(Color.GREEN);
        gc.fillRect(x - cameraX, y, SIZE, SIZE);
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }
}