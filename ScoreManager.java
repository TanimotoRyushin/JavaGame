import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * ゲームのスコアを管理するクラス。
 */
public class ScoreManager {
    private int score = 0;
    private int initialScore = 0;

    /**
     * スコアを加算します。
     * 
     * @param points 加算するポイント
     */
    public void addScore(int points) {
        score += points;
    }

    public void setInitialScore(int points) {
        initialScore += points;
    }

    /**
     * スコアをリセットします。
     */
    public void reset() {
        score = initialScore;
    }

    /**
     * 現在のスコアを取得します。
     * 
     * @return スコア
     */
    public int getScore() {
        return score;
    }

    /**
     * スコアを画面に描画します。
     * 
     * @param gc GraphicsContext
     */
    public void render(GraphicsContext gc) {
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        gc.fillText("SCORE: " + score, 650, 30);
    }
}