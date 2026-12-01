package gamesuite.core.model;

import java.util.Map;

public class DataFactoryImpl implements DataFactory {
    Map<String, BoardGamePiece.Builder> pieceList;
    public DataFactoryImpl(Map<String, BoardGamePiece.Builder> pieceList) {
        this.pieceList = pieceList;
    }

    @Override
    public GameBoard createGameBoard() {
        return null;
    }

    @Override
    public GamePiece createGamePiece(String type, String team) {
        BoardGamePiece.Builder b = this.pieceList.get(type);
        BoardGamePiece piece = b.setTeam(team).setName(team + type).build();
        return piece;
    }

    @Override
    public GameState createGameState() {
        return null;
    }

    @Override
    public Move createMove(int startX, int startY, int endX, int endY) {
        BoardGameMove m = new BoardGameMove(startX, startY, endX, endY);
        return m;
    }

    @Override
    public Player createPlayer(String name, int turn, int points) {
        BoardGamePlayer p = new BoardGamePlayer(name, points);
        p.setTurn(turn);
        return p;
    }

    @Override
    public CoordPair createCoordPair() {
        return null;
    }
}
