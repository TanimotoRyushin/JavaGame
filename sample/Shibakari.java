import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.Group;
import javafx.scene.paint.Color;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;

import javafx.animation.AnimationTimer;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Line;
import javafx.scene.text.Text;
import javafx.scene.text.Font;

import javafx.scene.input.KeyEvent;
import javafx.scene.input.KeyCode;

import java.util.ArrayList;
import java.util.List;

import java.util.*;
import java.awt.*;

public class Shibakari extends Application {
    private int initialSceneWidth = 400;
    private int initialSceneHeight = 400;

    private MapAndChars mapAndChars;

    public double passedTime;

    @Override
    public void start(Stage st) throws Exception {
        Group root = new Group();

        Scene scene = new Scene(root, initialSceneWidth, initialSceneHeight, Color.rgb(120, 200, 0));
        st.setTitle("ShibakariGame");
        st.setScene(scene);
        st.show();

        scene.setOnKeyPressed(this::keyPressed);

        mapAndChars = new MapAndChars(root);

        mapAndChars.drawScreen(30, 0);

        // 再描画（1/60秒）時間ごとの処理を定義
        AnimationTimer timer = new AnimationTimer() {
            long startTime = 0;

            @Override
            public void handle(long t) { // tは現在時刻（ナノ秒）を表す（時間に応じた処理を定義するなら使う）
                if (startTime == 0) {
                    startTime = t;
                }
                passedTime = (t - startTime) / (double) 1000000000;
                mapAndChars.drawScreen(10 - (int) ((t - startTime) / 1000000000), passedTime);
            }
        };

        timer.start();
    }

    public static void main(String[] a) {
        launch(a);
    }

    public void keyPressed(KeyEvent e) {
        KeyCode key = e.getCode();
        int dir = -1;
        switch (key) {
            case LEFT:
            case A:
                dir = 2;
                break;// left
            case RIGHT:
            case D:
                dir = 0;
                break;// right
            case UP:
            case W:
                dir = 1;
                break;// up
            case DOWN:
            case S:
                dir = 3;
                break;// down
        }
        if (dir >= 0)
            mapAndChars.boyMove(dir);
    }
}

class MapAndChars {
    // 二次元マップの準備
    private char[][] map;

    // ルンバが芝を踏んだ場所のリスト
    List<Integer> mowY = new ArrayList<Integer>();
    List<Integer> mowX = new ArrayList<Integer>();

    private int MX = 6, MY = 6;
    private String[] initialMap = { "W   W ",
            "B BBBW",
            " WBW  ",
            "W WB B",
            " WB  W",
            "BWBWMB" };

    // 獲得した草の数をカウントするための変数
    private int numW = 0;

    // 配置用（草）
    private int wX, wY;
    private Image grassImage;
    private ImageView grassView;

    // 配置用（石）
    private Image stoneImage;
    private ImageView stoneView;

    // キャラクタ配置用（芝ルンバ）
    private int boyX, boyY;
    private ImageView boyView;
    private double boySize = 39;
    private Line erase1, erase2;
    private Rectangle bar1, bar2;

    // time
    private boolean gameover = false;
    private Text timeText;

    // numTextW（獲得した草の数の表示）
    private Text numTextW;

    // ProgressBarの進捗位置
    private int lengthLine = 0;
    private Image akarunbaImage;
    private ImageView akarunbaView;

    // コンストラクタ
    MapAndChars(Group root) {
        // マップの周囲を見えない壁で囲む
        map = new char[MY + 2][MX + 2];
        for (int x = 0; x <= MX + 1; x++) {
            map[0][x] = 'B';
            map[MY + 1][x] = 'B';
        }
        for (int y = 0; y <= MY + 1; y++) {
            map[y][0] = 'B';
            map[y][MX + 1] = 'B';
        }
        // マップデータの読み込み
        for (int y = 1; y <= MY; y++) {
            for (int x = 1; x <= MX; x++) {
                map[y][x] = initialMap[y - 1].charAt(x - 1);
            }
        }

        drawInitialMapAndChars(root);
    }

    public void drawInitialMapAndChars(Group root) {
        Image image;
        timeText = new Text(55, 50, "Time: 10");
        timeText.setFont(new Font("TimeRoman", 18));
        timeText.setFill(Color.WHITE);
        root.getChildren().add(timeText);

        numTextW = new Text(250, 50, "たくさん芝を刈りましょう！");
        numTextW.setFont(new Font("Meiryo UI Bold", 18));
        numTextW.setFill(Color.WHITE);
        root.getChildren().add(numTextW);

        // ProgressBarの表示
        bar1 = new Rectangle(40, 350, 300, 10);
        bar1.setFill(Color.GRAY);
        root.getChildren().add(bar1);

        akarunbaImage = new Image("./images/akarunba.png");
        akarunbaView = new ImageView(akarunbaImage);
        akarunbaView.setRotate(90);
        root.getChildren().add(akarunbaView);

        erase1 = new Line(0, 0, 0, 0);
        erase2 = new Line(0, 0, 0, 0);
        erase1.setStroke(Color.CYAN);
        erase2.setStroke(Color.CYAN);
        root.getChildren().add(erase1);
        root.getChildren().add(erase2);

        for (int y = 1; y <= MY; y++) {
            for (int x = 1; x <= MX; x++) {
                int xx = 40 * x + 20, yy = 40 * y + 20;
                switch (map[y][x]) {

                    // 草の描画
                    case 'W':
                        grassImage = new Image("./images/grass_1s.gif");
                        grassView = new ImageView(grassImage);
                        wX = x;
                        wY = y;
                        drawGrass();
                        root.getChildren().add(grassView);
                        break;
                    // ブロックの描画
                    case 'B':
                        stoneImage = new Image("./images/stone.png");
                        stoneView = new ImageView(stoneImage);
                        stoneView.setX(xx);
                        stoneView.setY(yy);
                        stoneView.toFront();
                        root.getChildren().add(stoneView);
                        break;
                    // 芝ルンバの描画
                    case 'M':
                        image = new Image("./images/shibarunba.png");
                        boyView = new ImageView(image);
                        boyX = x;
                        boyY = y;
                        boyView.toFront();
                        drawBoy();
                        root.getChildren().add(boyView);
                        break;
                }
            }
        }
    }

    public void drawScreen(int t, double passedTime) {
        if (boySize < -5)
            return;
        drawBoy();
        drawGrass();
        displayTime(t);
        displayNumW();
        displayProgressBar(passedTime);
    }

    public void drawGrass() {
        int xx = 40 * wX + 20, yy = 40 * wY + 20;
        if (mowY.size() <= 0) {
            switch (map[wY][wX]) {
                // 草の描画
                case 'W':
                    grassView.setX(xx);
                    grassView.setY(yy);
                    grassView.toFront();
            }
        } else {
            for (int my = 0; my < mowY.size(); my++) {
                if (wY != mowY.get(my) || wX != mowX.get(my)) {
                    switch (map[wY][wX]) {
                        // 草の描画
                        case 'W':
                            grassView.setX(xx);
                            grassView.setY(yy);
                            grassView.toFront();
                    }
                }
            }
        }

    }

    public void drawBoy() {
        if (gameover)
            boySize -= 0.25;
        switch ((int) boySize) {
            case 39:
                boyView.setX(40 * boyX + 20);
                boyView.setY(40 * boyY + 20);
                boyView.toFront();
                break;
            case 0:
                boyView.setImage(null);
            case -1:
            case -2:
            case -3:
            case -4:
            case -5:
                int xx = 40 * boyX + 20 + 10, yy = 40 * boyY + 20 + 20;
                erase1.setStartX(xx + boySize);
                erase1.setStartY(yy + boySize);
                erase1.setEndX(xx - boySize);
                erase1.setEndY(yy - boySize);
                erase2.setStartX(xx - boySize);
                erase2.setStartY(yy + boySize);
                erase2.setEndX(xx + boySize);
                erase2.setEndY(yy - boySize);
                break;
            default:
                boyView.setFitHeight(boySize);
                boyView.setFitWidth(boySize / 2);
                boyView.setX(40 * boyX + 120 + (10 - boySize / 4));
                boyView.setY(40 * boyY + 20 + (20 - boySize / 2));
        }
    }

    public void boyMove(int dir) {
        int dx = 0, dy = 0;
        switch (dir) {
            case 0:
                dx = 1;
                boyView.setRotate(90);
                break; // right
            case 1:
                dy = -1;
                boyView.setRotate(0);
                break; // up
            case 2:
                dx = -1;
                boyView.setRotate(-90);
                break; // left
            case 3:
                dy = 1;
                boyView.setRotate(180);
                break; // down
        }
        if (dx == 0 && dy == 0)
            return;
        if (map[boyY + dy][boyX + dx] == 'B')
            return; // block
        boyX += dx;
        boyY += dy;
        // ルンバが草を踏んでいるなら履歴リスト行き
        if (map[boyY][boyX] == 'W') {
            mowY.add(boyY);
            mowX.add(boyX);
            numW++;
        }
    }

    public void displayTime(int t) {
        if (gameover) {
            timeText.setFill(Color.RED);
            timeText.setText("Time is Over");
        } else {
            timeText.setFill(Color.WHITE);
            timeText.setText("Time: " + t);
            if (t == 0)
                gameover = true;
        }
    }

    public void displayNumW() {
        numTextW.setFill(Color.BLUE);
        numTextW.setText("counter: " + numW);
    }

    public void displayProgressBar(double passedTime) {
        double rateTime = passedTime / 10;
        if (rateTime <= 1) {
            akarunbaView.setX((int) (300 * (double) rateTime + 20));
        }
        akarunbaView.setY(330);
        akarunbaView.toFront();
    }
}

abstract class Tile {
    protected Group parts;

    Tile(int x, int y) {
        parts = new Group();
        parts.setTranslateX(x);
        parts.setTranslateY(y);
        construct();
    }

    // public void setX(double x) {parts.setTranslateX(x)};
    // public void setY(double y) {parts.setTranslateY(y)};
    // public double getX() {return parts.getTranslateX()};
    // public double getY() {return parts.getTranslateY()};
    public Group getParts() {
        return parts;
    };

    abstract public void construct(); // 抽象メソッド

}