package gamesuite.core.model;

public interface DataFactory {
    public GameBoard createGameBoard();
    public GamePiece createGamePiece(String type, String team);
    public GameState createGameState();
    public Move createMove(int startX, int startY, int endX, int endY);
    public Player createPlayer(String name, int turn, int points);
    public CoordPair createCoordPair();
}
