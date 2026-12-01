package gamesuite.core.utils;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import gamesuite.core.model.BoardGameState;
import gamesuite.core.model.CoordPairImpl;

public class NodeReaderImpl implements NodeReader {

    @Override
    public JsonNode getJson(Object obj) {
        JsonNode ret = null;
        if(obj instanceof BoardGameState) {
            ret = getGameStateJson((BoardGameState) obj);
        } else if(obj instanceof CoordPairImpl[][]) {
            ret = getBoardJson((CoordPairImpl[][]) obj);
        }
        return ret;
    }

    protected JsonNode getGameStateJson(BoardGameState gameState) {
        ObjectMapper mapper = new ObjectMapper();
        return mapper.valueToTree(gameState);
    }

    protected JsonNode getBoardJson(CoordPairImpl[][] board) {
        ObjectMapper mapper = new ObjectMapper();
        return mapper.valueToTree(board);
    }
}


