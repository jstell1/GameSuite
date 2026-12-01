package gamesuite.boardgame.control;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
//import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import gamesuite.core.control.GameManager;
import gamesuite.core.model.GamePiece;
import gamesuite.core.model.GameState;
import gamesuite.core.model.GameBoard;
import gamesuite.core.model.Move;
import gamesuite.core.model.Player;
import gamesuite.core.model.DataFactory;
import gamesuite.core.model.PromoteRequester;
import gamesuite.core.model.rules.Effect;
import gamesuite.core.model.rules.Updatable;
import gamesuite.core.model.rules.Updater;
import gamesuite.core.utils.NodeReader;

public class BoardGameManager implements GameManager, Updater {
    private MoveController moveController;
    private GameState game;
    private GameBoard board;
    public static final String name = "BoardGameEngine";
    private List<String> sessionPlayerMap;
    //private Map<String, BoardGamePiece.Builder> pieceList;
    private int[][] attackVectors;
    private Effect turnControl;
    private String ui;
    private boolean override;
    private PromoteRequester requester;
    private List<Updatable> updatees;
    private JsonNode move;
    private String gameId;
    private DataFactory dataFactory;
    private NodeReader nodeReader;

    
    public BoardGameManager(GameBoard board, GameState game, MoveController moveController) {
        this.board = board;
        this.game = game;
        this.moveController = moveController;
        this.sessionPlayerMap = new ArrayList<>();
        this.override = false;
    }

    public void setNodeReader(NodeReader reader) {
        this.nodeReader = reader;
    }
    public void setUI(String ui) { this.ui = ui; }
  
    @Override
    public String getUI() { return this.ui; };

    public void setAttackVectors(JsonNode vects) {
        int[][] vectArr = new int[vects.size()][2];
        int i = 0;
        for(JsonNode node : vects) {
            int x = node.get("x").asInt();
            int y = node.get("y").asInt();
            vectArr[i][0] = x;
            vectArr[i][1] = y;
            i++;
        }
    }

    public void setTurnControl(Effect turnControl) {
        this.turnControl = turnControl;
    }

    public void setPromoteRequester(PromoteRequester requester) {
        this.requester = requester;
    }

    @Override
    public void setGameId(String gameId) {
        this.gameId = gameId;
    }

    @Override
    public boolean getOverride() {
        return this.override;
    }

    @Override 
    public boolean checkPlayerSession(String playerId) {

         int turn = this.game.getTurn();
        if(this.sessionPlayerMap.get(turn - 1).equals(playerId)) {
            return true;
        }
        return false;
    }

    public void setDataFactory(DataFactory dataFactory) {
        this.dataFactory = dataFactory;
    }

    //public void setPieceList(Map<String, BoardGamePiece.Builder> list) {
    //    this.pieceList = list;
    //}
    
    @Override
    public GamePiece buildPiece(String type, String team) {
        //BoardGamePiece.Builder tmp = this.pieceList.get(type);
        //tmp.setTeam(team).setName(team + type);
        return this.dataFactory.createGamePiece(type, team);//tmp.build();
    }

    public void mapSessionPlayer(String sessionId) {
        this.sessionPlayerMap.add(sessionId);
    }

    @Override
    public String getName() {
        return name;
    } 

    @Override
    public boolean sendMove(ObjectNode move, String playerId) throws Exception {
        if(override) {
            return false;
        }

        this.game.resetChangedPos();
        this.game.setLastJumped(false);
        if(gameOver()) {
            return false;
        }

        move.put("playerId", playerId);
        

        boolean result = this.moveController.gameCheck(move); 
        
        if(result) {
            result = this.moveController.moveCheck(move);
        }

        if(result) {
            this.moveController.applyEffects(move);
        }
        this.moveController.clearEffects();

        boolean postCheck = false;
        if(result) {
            postCheck = this.moveController.postCheck(move);
        }
        
        if(postCheck) {
            this.moveController.applyEffects(move);
        }
        this.moveController.clearEffects();
        
        if(override) {
            return false;
        }
        boolean endCheck = false;
        if(result) {
            endCheck = this.moveController.endCheck(move);
        }


        if(endCheck) {
            this.moveController.applyEffects(move);
        }
        this.moveController.clearEffects();

        if(result) {
            this.turnControl.updateState(move);
        }
            
      

        return result;
       
    }

    public boolean addPlayer(Player player) {
        mapSessionPlayer(player.getUserId());
        return this.game.addPlayer(player);
    }

    public boolean addPlayer(String name) {
        Player player = this.dataFactory.createPlayer(name, getTurn(), 0);//new BoardGamePlayer(name, getTurn());
        return this.game.addPlayer(player);
    }

    public boolean isGameReady() {
        return this.game.isBoardInit();
    }

    public String getBoardString() { return this.board.toString(); }

    public Player getWinner() {
        if(this.game.getWinner() != null) 
            return this.game.getWinner();
        return null; 
    }

    public GameBoard getBoard() { return this.board; }

    public boolean gameOver() {
        if(this.game.getWinner() != null)
            return true;
        return false;
    }
    
    public boolean initBoard() { 
        if(this.game.getNumPlayers() == 2) {
             if(this.game.isBoardInit())
                return false;
            this.game.setBoardInit();
            return true;
        }
        return false;
    }

    public int getTurn() { return this.game.getTurn(); }

    @Override
    public List<String> getUserIdList() {
        return this.sessionPlayerMap;
    }

    public GameState quitGame(String playerId) {

        int playerNum = this.game.getPlayerById(playerId).getTurn();
        if(this.game.getWinner() == null) {
            this.game.setWinnerNum(playerNum % 2 + 1);
        }
        playerNum = this.sessionPlayerMap.indexOf(playerId);
        this.sessionPlayerMap.remove(playerNum);
        this.game.setGameOver(true);
        return this.game;
    }

    @Override
    public JsonNode getGameStateJson() {
        //ObjectMapper mapper = new ObjectMapper();
        JsonNode json = this.nodeReader.getJson(this.game);//mapper.valueToTree(this.game);
        return json;
    }

    @Override
    public int getNumMappedPlayers() {
        return this.sessionPlayerMap.size();
    }

    @Override
    public int getNumPlayers() {
        return this.game.getNumPlayers();
    }

    @Override
    public JsonNode joinGame(String player, String playerId) {
        Player p = this.dataFactory.createPlayer(player, 2, 0);//new BoardGamePlayer(player, 0);
        p.setUserId(playerId);
        //p.setTurn(2);
        if(p != null) {

            boolean added = addPlayer(p);
            if(added) {
                initBoard();
                //ObjectMapper mapper = new ObjectMapper();
                JsonNode b = this.nodeReader.getJson(this.board.getBoard());//mapper.valueToTree(this.board.getBoard());
                return b;
            }
        }
        return null;
    }

    @Override
    public void sendMove(Move move) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'sendMove'");
    }

    @Override
    public GameState getGameState() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'getGameState'");
    }

    @Override
    public void sendPromotionRequest(JsonNode move, JsonNode choices) {
        this.move = move;
        this.override = true;
        int turn = this.game.getTurn();
        String sessionId = this.sessionPlayerMap.get(turn - 1);
        ObjectMapper mapper = new ObjectMapper();
        ObjectNode node = mapper.createObjectNode();
        node.put("id", sessionId);
        node.set("choices", choices);
        System.out.println(node);
        this.requester.requestPromoteChoice(node);
    }

    @Override
    public void sendPromotionChoice(String type) throws Exception {
        Updatable u = this.updatees.get(0);
        ObjectMapper mapper = new ObjectMapper();
        JsonNode node = mapper.createObjectNode().put("type", type);
        int turn = this.game.getTurn();
        String sessionId = this.sessionPlayerMap.get(turn - 1);
        u.update(node);
        this.override = false;
        Move move = this.dataFactory.createMove(this.move.get("startX").asInt(), this.move.get("startY").asInt(), this.move.get("endX").asInt(), this.move.get("endY").asInt());
        ObjectNode m = mapper.valueToTree(move);
        m.put("promote", type);
        this.move = null;
        sendMove(m, sessionId);
        ObjectNode n = mapper.createObjectNode().put("gameId", this.gameId);
        n.set("gameState", getGameStateJson());
        this.requester.sendUpdate(n);
    }

    @Override
    public void addUpdatables(List<Updatable> updatees) {
        this.updatees = updatees;
    }
}
