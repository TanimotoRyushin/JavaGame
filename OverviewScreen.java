import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.input.KeyCode;
import javafx.scene.image.Image;

/**
 * ゲームの概要説明画面クラス。
 */
class OverviewScreen extends Screen {
    private Image overviewImage;

    public OverviewScreen(int width, int height, ScreenSwitcher switcher) {
        super(width, height, switcher);
        overviewImage = new Image("img/overview.png");
    }

    @Override
    public void update() {
    }

    @Override
    public void render(GraphicsContext gc) {
        // 背景
        gc.setFill(Color.LIGHTGRAY);
        gc.fillRect(0, 0, width, height);

        // 画像描画
        gc.drawImage(overviewImage, 0, 0, width, height);

        // 戻るメッセージ
        gc.setFill(Color.BLACK);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        String msg = "Press ENTER to Return";
        gc.fillText(msg, width / 2.0 - 5 * msg.length(), height - 20);
    }

    @Override
    public void handleKeyPressed(KeyCode code) {
        if (code == KeyCode.ENTER || code == KeyCode.ESCAPE) {
            switcher.changeScreen(new MenuScreen(width, height, switcher));
        }
    }

    @Override
    public void handleKeyReleased(KeyCode code) {
    }
}