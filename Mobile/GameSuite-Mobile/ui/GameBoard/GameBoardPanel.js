
import { useEffect, useState, useContext } from 'react';
import { 
  StyleSheet, Text,  
  View, Button,
  Pressable, Dimensions,
  Platform } from 'react-native';
import { GameContext } from '../../Global';
import { GestureDetector, usePinchGesture, usePanGesture, useSimultaneousGestures, GestureHandlerRootView } from 'react-native-gesture-handler';
import Reanimated, { useSharedValue, useAnimatedStyle } from 'react-native-reanimated';

const { width } = Dimensions.get('window');
const BOARD_SIZE = Platform.OS === "web" ? Math.min(width * 0.8, 480) : width;
const squareSize = BOARD_SIZE / 8;

export default function GameBoardPanel({navigation, route}) {
    const { resetGame } = useContext(GameContext);
    const MIN_SCALE = 0.5; // furthest zoom out
    const MAX_SCALE = 8;   // furthest zoom in

// Keeps a number between min and max
    function clamp(num, min, max) {
        'worklet'; // runs on the UI thread with the gestures
        return Math.min(Math.max(num, min), max);
    }

// Stops the board from being dragged past its edge
    function clampOffset(offset, zoom) {
        'worklet';
        const limit = Math.max(0, (BOARD_SIZE * (zoom - 1)) / 2);
        return clamp(offset, -limit, limit);
    }
  const {gameBoard , setGameBoard} = useContext(GameContext);
  const { resetSocket} = useContext(GameContext);
  const [board,setBoard] = useState(null); //() => initBoardData(gameBoard));
  const [highlights, setHighlights] = useState([]);
  const [numClicks, setNumClicks] = useState(0);
  const [start, setStart] = useState(null);
  const {game, setGame} = useContext(GameContext);
  const { isClickable, setIsClickable } = useContext(GameContext);
  const { playerTurn } = useContext(GameContext);
  const {gameTurn } = useContext(GameContext); //string for displaying on screen
  const { ws } = useContext(GameContext);
  const { currGameId, setCurrGameId } = useContext(GameContext);
  //console.log("");

  useEffect(() => {
    if(!game) return;
    console.log("curr game turn: " + game.turn);

    if(game.turn === playerTurn.current) {
      console.log("my turn");
      setIsClickable(true);
    }
  }, [playerTurn, game]);

  useEffect(() => {
    console.log(gameBoard);
    if(!gameBoard) return;
    console.log("not supposed to be here if null");
    setBoard(() => initBoardData(gameBoard));
  }, [gameBoard]);

  //setBoard(() => initBoardData());

    // Runs whenever this screen is closed: Home button or Android back
    useEffect(
        () => navigation.addListener('beforeRemove', resetGame),
        [navigation, resetGame]
    );

// The Home button only needs to navigate
    useEffect(() => {
        navigation.setOptions({
            headerLeft: () => (
                <Button title="Home" onPress={() => navigation.popToTop()} />
            ),
        });
    }, [navigation]);

  useEffect(() => {
    //console.log("updating board");
    if (game?.changedPos) {
      applyChanges(game.changedPos);
    }
  }, [game]);

  function applyChanges(changedPos) {
    if(!board) return;
    console.log("applying changes");
    const newBoard = board.map(row => [...row]);
    changedPos.forEach((pos) => {
      if(pos.piece !== null) {
        let color;
        if(pos.piece.team === "R")
          color = "red";
        else
          color = "black"
        
        newBoard[pos.x][pos.y] = {color: color, type: pos.piece.type};
      } else {
        newBoard[pos.x][pos.y] = null;
      }
    });
    setBoard(newBoard);
  }

  function initBoardData(gameBoard) {
    const arr = [];
    for (let row = 0; row < 8; row++) {
      const rowArr = [];
      for (let col = 0; col < 8; col++) {
        let piece = null;
        let tmp = gameBoard[row][col]["piece"];
        let name = tmp != null ? tmp["team"] : null;

        if(name != null && name === "B")
          piece = { color: "black", type: "C" };
        else if(name != null && name === "R")
          piece = { color: "red", type: "C" };

        rowArr.push(piece);
      }
      arr.push(rowArr);
    }
    return arr;
  }

  async function handlePress(row, col) {
    console.log("in handlePress");
    if(isClickable === false) return;
    console.log("isClickable");
    if (numClicks === 0) {
      setStart({ row, col });
      setHighlights([{ row, col }]);
      setNumClicks(1);
    } else if (numClicks === 1) {
      const end = { row, col };
      
      //console.log("Move:", start, "->", end);
      let movMessage;
      //console.log(currGameId);
      try {
        
        movMessage = {
          moveRequest: {
            gameId: currGameId,
            move: {
              startX: highlights[0].row,
              startY: highlights[0].col,
              endX: end.row,
              endY: end.col
            }
          }
        };
      } catch (error) {
        console.log(error);
      }
      //console.log(movMessage);
      //console.log("right after");
      setHighlights([]);
      setNumClicks(0);
      setStart(null);
      setIsClickable(false);
      //console.log("sending");
      ws.current.send(JSON.stringify(movMessage));
     // console.log("sent");
    }
  }

    const scale = useSharedValue(1);      // current zoom
    const startScale = useSharedValue(1); // zoom when pinch began
    const x = useSharedValue(0);          // current shift
    const y = useSharedValue(0);
    const startX = useSharedValue(0);     // shift when drag began
    const startY = useSharedValue(0);

    // Two fingers: zoom
    const pinch = usePinchGesture({
        onActivate: () => {
            startScale.value = scale.value;
        },
        onUpdate: (e) => {
            scale.value = clamp(startScale.value * e.scale, MIN_SCALE, MAX_SCALE);
            x.value = clampOffset(x.value, scale.value);
            y.value = clampOffset(y.value, scale.value);
        },
    });

    // Drag: move around the zoomed board
    const pan = usePanGesture({
        minDistance: 10, // small wobbles still count as taps
        onActivate: () => {
            startX.value = x.value;
            startY.value = y.value;
        },
        onUpdate: (e) => {
            x.value = clampOffset(startX.value + e.translationX, scale.value);
            y.value = clampOffset(startY.value + e.translationY, scale.value);
        },
    });

    const gestures = useSimultaneousGestures(pinch, pan);

    const zoomStyle = useAnimatedStyle(() => ({
        transform: [
            { translateX: x.value },
            { translateY: y.value },
            { scale: scale.value },
        ],
    }));

  return (
    <View style={styles.container}>
      <Text>{gameTurn}</Text>
        <GestureDetector gesture={gestures}>
      <View style={styles.board} collapsable={false}>
          <Reanimated.View style={[styles.board,zoomStyle]}>
        {board
         ? board.map((rowArr, row) =>
          rowArr.map((piece, col) => {  
            const highlighted = highlights.some(h => h.row === row && h.col === col);
            return ( 
              <Square
                key={`${row}-${col}`}
                row={row}
                col={col}
                piece={piece}
                onPress={handlePress}
                highlighted={highlighted}
              />
            );
          })
        ): <Text>Loading..</Text>}
        </Reanimated.View>
      </View>
        </GestureDetector>
    </View>
  );
}




function Square({ row, col, piece, onPress, highlighted }) {
  
  const isDark = (row + col) % 2 === 1;

  return (
    <Pressable
      onPress={() => onPress(row, col)}
      style={[
        styles.square,
        isDark ? styles.dark : styles.light,
        highlighted && styles.yellow,
      ]}
    >
      {piece && (
        <View
          style={[
            styles.piece,
            piece.color === "red" ? styles.red : styles.black,
            piece.type === "K" && styles.king,
          ]}
        />
      )}
    </Pressable>
  );
}


const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#fff',
    alignItems: 'center',
    justifyContent: 'center',
  },
  input: {
    height: 40,
    width: 300,
    margin: 12,
    borderWidth: 1,
    padding: 10,
  },
  board: {
    width: BOARD_SIZE,
    //aspectRatio: 1,
    flexDirection: "row",
    flexWrap: "wrap",
    overflow:'hidden'
  },
  square: {
    height: squareSize,
    width: squareSize,
    alignItems: "center",
    justifyContent: "center",
  },
  dark: { backgroundColor: "saddlebrown" },
  light: { backgroundColor: "lightgray" },
  yellow: { backgroundColor: "yellow" },
  piece: {
    width: "80%",
    height: "80%",
    borderRadius: 50,
  },
  red: { backgroundColor: "red" },
  black: { backgroundColor: "black" },
  king: {
    borderWidth: 2,
    borderColor: "gold",
  },
});
