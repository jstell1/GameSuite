package gamesuite.core.control;

import java.io.IOException;
import java.util.List;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import gamesuite.core.model.GameBoard;
import gamesuite.core.model.GameState;
import gamesuite.core.model.Move;
import gamesuite.core.model.Player;
import gamesuite.core.model.GamePiece;
import gamesuite.core.model.PromoteRequester;

public interface GameManager {

    
    public JsonNode joinGame(String player, String playerId);
    public void sendMove(Move move);
    public boolean sendMove(ObjectNode move, String playerId) throws Exception;
    public boolean addPlayer(String player);
    public boolean isGameReady();
    public String getBoardString();
    public Player getWinner();
    public GameBoard getBoard();
    public boolean gameOver();
    public boolean initBoard();
    public int getTurn();
    public GameState getGameState();
    public JsonNode getGameStateJson();
    public GameState quitGame(String playerId);
    public int getNumPlayers();
    public String getName();
    public boolean checkPlayerSession(String playerId);
    public List<String> getUserIdList();
    public int getNumMappedPlayers();
    public String getUI();
	public void sendPromotionChoice(String type) throws Exception;
    public void sendPromotionRequest(JsonNode move, JsonNode choices);
    public void setPromoteRequester(PromoteRequester requester);
    public void setGameId(String gameId);
    public boolean getOverride();

    public GamePiece buildPiece(String type, String team);
}
