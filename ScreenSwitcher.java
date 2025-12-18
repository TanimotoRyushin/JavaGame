public interface ScreenSwitcher {

    void changeScreen(Screen newScreen);

    TileMap getTileMap();

    ScoreManager getScoreManager();

}