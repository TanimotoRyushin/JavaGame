import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.input.KeyCode;

/**
 * メニュー画面クラス。
 */
class MenuScreen extends Screen {

    /**
     * メニュー画面を生成
     */
    public MenuScreen(int width, int height, ScreenSwitcher switcher) {
        super(width, height, switcher);
        switcher.generateNewMap();
    }

    @Override
    public void update() {
    }

    @Override
    public void render(GraphicsContext gc) {
        // 背景
        gc.setFill(Color.LIGHTGRAY);
        gc.fillRect(0, 0, width, height);

        // タイトル文字
        gc.setFill(Color.BLACK);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 40));
        String title = "Go For The Goal!";
        gc.fillText(title, width / 2.0 - 10 * title.length(), height / 3.0);

        // ガイドメッセージ
        gc.setFont(Font.font("Arial", FontWeight.NORMAL, 20));
        String msg = "Press ENTER to Start";
        gc.fillText(msg, width / 2.0 - 5 * msg.length(), height / 2.0);

        // ヘルプメッセージ
        String helpMsg = "Press H for Introduction";
        gc.fillText(helpMsg, width / 2.0 - 5 * helpMsg.length(), height / 2.0 + 40);

        // 概要メッセージ
        String overviewMsg = "Press O for Overview";
        gc.fillText(overviewMsg, width / 2.0 - 5 * overviewMsg.length(), height / 2.0 + 80);
    }

    @Override
    public void handleKeyPressed(KeyCode code) {
        switch (code) {
            case ENTER:
                switcher.changeScreen(new MakingScreen(width, height, switcher));
                break;
            case H:
                switcher.changeScreen(new InstructionScreen(width, height, switcher));
                break;
            case O:
                switcher.changeScreen(new OverviewScreen(width, height, switcher));
                break;
            default:
                break;
        }
    }

    @Override
    public void handleKeyReleased(KeyCode code) {
    }
}