
import { createContext } from "react";
import { Platform } from "react-native";

export const GameContext = createContext({});

// Read from your .env
const SERVER_HOST = process.env.EXPO_PUBLIC_SERVER_IP;

const isWeb = Platform.OS === "web";

// If it's a local IP (like 192.168...), use standard http/ws
const isDomain = !SERVER_HOST.includes("192.168") && !SERVER_HOST.includes("localhost");

const httpProtocol = isDomain ? "https" : "http";
const wsProtocol = isDomain ? "wss" : "ws";

const host = isWeb && typeof window !== "undefined" ? window.location.host : SERVER_HOST;

/*
Base URLs
*/
export const API_HOST = `${httpProtocol}://${host}`;
export const WS_HOST = `${wsProtocol}://${host}/ingame`;
export const gamesListURI = `${httpProtocol}://${host}/games`;