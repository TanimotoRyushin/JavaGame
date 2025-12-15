import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import java.util.Date;

public class Dr25 extends Application {
    private int initialSceneWidth = 400;
    private int initialSceneHeight = 400;

    private Scene scene;
    private ImageView imgView;
    private double ax = 1.2, ay = 1.0;

    @Override
    public void start(Stage st) throws Exception {
        Group root = new Group();

        Image image = new Image("./hikoboshi.gif");
        imgView = new ImageView(image);
        imgView.setX(initialSceneWidth / 2);
        imgView.setY(initialSceneHeight / 2);

        root.getChildren().add(imgView);

        scene = new Scene(root, initialSceneWidth, initialSceneHeight, Color.rgb(255, 255, 255));
        st.setTitle("Character Move");
        st.setScene(scene);
        st.show();

        // 再描画（1/60秒）時間ごとの処理を定義
        AnimationTimer timer = new AnimationTimer() {
            @Override
            public void handle(long t) { // tは現在時刻（ナノ秒）を表す（時間に応じた処理を定義するなら使う）
                moveImage();
            }
        };

        timer.start();
    }

    public static void main(String[] a) {
        launch(a);
    }

    public void moveImage() {
        double x = imgView.getX();
        double y = imgView.getY();
        x = x + ax;
        y = y + ay;
        if (x < 0 || x > scene.getWidth() - imgView.getImage().getWidth()) {
            ax = -ax;
            x += 2 * ax;
        }
        ;
        if (y < 0 || y > scene.getHeight() - imgView.getImage().getHeight()) {
            ay = -ay;
            y += 2 * ay;
        }
        ;
        imgView.setX(x);
        imgView.setY(y);
    }
}