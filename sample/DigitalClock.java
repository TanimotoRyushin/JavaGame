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

public class DigitalClock extends Application {
  private int initialSceneWidth = 300;
  private int initialSceneHeight = 150;

  @Override
  public void start(Stage st) throws Exception {
    Group root = new Group();

    Canvas canvas = new Canvas(initialSceneWidth, initialSceneHeight);
    GraphicsContext gc = canvas.getGraphicsContext2D();
    drawClock(gc);

    root.getChildren().add(canvas);

    Scene scene = new Scene(root, initialSceneWidth, initialSceneHeight, Color.rgb(255, 255, 255));
    st.setTitle("Digital Clock");
    st.setScene(scene);
    st.show();

    // 再描画（1/60秒）時間ごとの処理を定義
    AnimationTimer timer = new AnimationTimer() {
      @Override
      public void handle(long t) { // tは現在時刻（ナノ秒）を表す（時間に応じた処理を定義するなら使う）
        gc.clearRect(0, 0, canvas.getWidth(), canvas.getHeight());
        drawClock(gc);
      }
    };

    timer.start();
  }

  public void drawClock(GraphicsContext gc) {
    gc.fillText(new Date().toString(), 10, 50);
  }
}