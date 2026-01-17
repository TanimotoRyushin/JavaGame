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
     * スコアを加算
     */
    public void addScore(int points) {
        score += points;
    }

    public void setInitialScore(int points) {
        initialScore += points;
    }

    /**
     * スコアをリセット
     */
    public void reset() {
        score = initialScore;
    }

    /**
     * スコアと初期スコアを0にリセット
     */
    public void resetAll() {
        score = 0;
        initialScore = 0;
    }

    /**
     * 現在のスコアを取得
     */
    public int getScore() {
        return score;
    }

    /**
     * スコアを画面に描画
     */
    public void render(GraphicsContext gc) {
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        gc.fillText("SCORE: " + score, 650, 30);
    }
}