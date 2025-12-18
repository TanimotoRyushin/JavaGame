import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class ScoreManager {
    private int score = 0;

    public void addScore(int points) {
        score += points;
    }

    public void reset() {
        score = 0;
    }

    public int getScore() {
        return score;
    }

    public void render(GraphicsContext gc) {
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        gc.fillText("SCORE: " + score, 650, 30);
    }
}