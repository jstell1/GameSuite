package gamesuite.core.utils;

import com.fasterxml.jackson.databind.JsonNode;

public interface NodeReader {

    public JsonNode getJson(Object obj);
}
