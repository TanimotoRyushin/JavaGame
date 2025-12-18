import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;

interface ScreenSwitcher {
    void changeScreen(Screen newScreen);

    TileMap getTileMap();

    ScoreManager getScoreManager();
}

// 共通の画面基底クラス
abstract class Screen {
    protected int width, height;
    protected ScreenSwitcher switcher;

    public Screen(int width, int height, ScreenSwitcher switcher) {
        this.width = width;
        this.height = height;
        this.switcher = switcher;
    }

    public abstract void update();

    public abstract void render(GraphicsContext gc);

    public abstract void handleKeyPressed(KeyCode code);

    public abstract void handleKeyReleased(KeyCode code);

    public void handleMousePressed(double x, double y) {
    }
}