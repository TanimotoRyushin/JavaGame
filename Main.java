import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.Group;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.animation.AnimationTimer;

public class Main extends Application implements ScreenSwitcher {
    private static final int SCENE_WIDTH = 800;
    private static final int SCENE_HEIGHT = 600;

    private Screen currentScreen;
    private GraphicsContext gc;

    @Override
    public void start(Stage st) throws Exception {
        Group root = new Group();
        Scene scene = new Scene(root, SCENE_WIDTH, SCENE_HEIGHT, Color.WHITE);
        Canvas canvas = new Canvas(SCENE_WIDTH, SCENE_HEIGHT);
        gc = canvas.getGraphicsContext2D();
        root.getChildren().add(canvas);

        // 最初の画面をセット
        changeScreen(new MenuScreen(SCENE_WIDTH, SCENE_HEIGHT, this));

        // 入力イベントを現在の画面に委譲
        scene.setOnKeyPressed(e -> {
            if (currentScreen != null)
                currentScreen.handleKeyPressed(e.getCode());
        });
        scene.setOnKeyReleased(e -> {
            if (currentScreen != null)
                currentScreen.handleKeyReleased(e.getCode());
        });

        // ゲームループ
        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (currentScreen != null) {
                    // 1. ロジック更新
                    currentScreen.update();

                    // 2. 画面クリア
                    gc.clearRect(0, 0, SCENE_WIDTH, SCENE_HEIGHT);

                    // 3. 描画更新
                    currentScreen.render(gc);
                }
            }
        };
        timer.start();

        st.setTitle("Mario Scroll Refactored");
        st.setScene(scene);
        st.show();
    }

    // ScreenSwitcherインターフェースの実装
    @Override
    public void changeScreen(Screen newScreen) {
        this.currentScreen = newScreen;
    }

    public static void main(String[] args) {
        launch(args);
    }
}