import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.input.KeyCode;

/**
 * 操作説明画面クラス。
 */
class InstructionScreen extends Screen {

    public InstructionScreen(int width, int height, ScreenSwitcher switcher) {
        super(width, height, switcher);
    }

    @Override
    public void update() {
    }

    @Override
    public void render(GraphicsContext gc) {
        // 背景
        gc.setFill(Color.LIGHTGRAY);
        gc.fillRect(0, 0, width, height);

        // タイトル
        gc.setFill(Color.BLACK);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 40));
        String title = "How to Play";
        gc.fillText(title, width / 2.0 - 10 * title.length(), height / 4.0);

        // 操作説明
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        int startY = height / 2 - 50;
        int lineHeight = 40;

        gc.fillText("Move Left : A", width / 2.0 - 80, startY);
        gc.fillText("Move Right : D", width / 2.0 - 80, startY + lineHeight);
        gc.fillText("Jump : SPACE", width / 2.0 - 80, startY + lineHeight * 2);

        // 戻るメッセージ
        gc.setFont(Font.font("Arial", FontWeight.NORMAL, 20));
        String msg = "Press ENTER to Return";
        gc.fillText(msg, width / 2.0 - 5 * msg.length(), height - 100);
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