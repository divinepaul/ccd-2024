import { useEffect, useState } from 'react';
import { Navigate, useNavigate, useParams } from 'react-router-dom';
import { useLobby } from '@/lib/lobbyContext';
import PlayerTitle from '@/components/PlayerTitle';
import ChessBoard from '@/components/ChessBoard';
import { Color, HexCell, Piece, PieceType } from '@/lib/types.d';
import { useUser } from '@/lib/userContext';
import { toast } from 'sonner';
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
} from '@/components/ui/alert-dialog';

/**
 * Type definition for game details received from the server.
 */
type GameDetails = {
  activeUserId: number;
  userIdRed: number;
  userIdBlack: number;
  userIdWhite: number;
  occupiedCells: {
    a: number;
    b: number;
    c: number;
    piece: {
      piece: string;
      userId: number;
    };
  }[];
};

/**
 * Main Game component for handling game logic, state, and user interactions.
 */
function Game() {
  const [user, _setUser] = useUser();
  const [lobby, setLobby] = useLobby();
  const [gameState, setgameState] = useState<Piece[]>();
  const [movableCells, setMovableCells] = useState<HexCell[]>([]);
  const [lastSelectedCell, setLastSelectedCell] = useState<HexCell | null>();
  const [activeUserId, setActiveUserId] = useState<number | null>();

  const [whitePlayerId, setWhitePlayerId] = useState<number | null>();
  const [blackPlayerId, setBlackPlayerId] = useState<number | null>();
  const [isGameOver, setGameOver] = useState<boolean>(false);
  const [leaderBoard, setLeaderBoard] = useState<number[] | null>(null);

  let socket: WebSocket | null = null;
  const navigate = useNavigate();
  const params = useParams();
  const gameId = params.gameId;

  const socketUrl = `/3chess/socket/game/${gameId}`;
  let reconnectAttempts = 0;
  const maxReconnectAttempts = 10;
  const reconnectDelay = 2000;

  /**
   * Establishes a WebSocket connection and handles incoming messages.
   */
  const connectSocket = (): void => {
    socket = new WebSocket(socketUrl);

    socket.onopen = () => {
      reconnectAttempts = 0;
    };

    socket.onclose = (event) => {
      if (!event.wasClean) {
        attemptReconnect();
      }
    };

    socket.onmessage = (ev: MessageEvent) => {
      type SocketMessage = {
        type: string;
      };
      const message: SocketMessage = JSON.parse(ev.data);

      if (message.type === 'GAME_START' || message.type === 'GAME_UPDATE') {
        type SocketMessageWithGameState = SocketMessage & { payload: GameDetails };
        const gameMessage: SocketMessageWithGameState = JSON.parse(ev.data);
        const gameDetails = gameMessage.payload;

        setActiveUserId(gameDetails.activeUserId);
        setBlackPlayerId(gameDetails.userIdBlack);
        setWhitePlayerId(gameDetails.userIdWhite);
        setPieces(gameDetails);
      } else if (message.type === 'GAME_OVER') {
        type GameDetailsWithPlayerIds = GameDetails & {
          checkingPlayerId: number;
          checkedPlayerId: number;
        };
        type SocketMessageWithGameState = SocketMessage & { payload: GameDetailsWithPlayerIds };
        const message: SocketMessageWithGameState = JSON.parse(ev.data);
        const gameDetails = message.payload;

        setPieces(gameDetails);

        const secondPlaceId = lobby!.userIds.find(
          (id) => id !== gameDetails.checkingPlayerId && id !== gameDetails.checkedPlayerId
        );

        const leaderBoard = [gameDetails.checkingPlayerId, secondPlaceId!, gameDetails.checkedPlayerId];
        setLeaderBoard(leaderBoard);
        setGameOver(true);
      }
    };

    socket.onerror = (error) => {
      console.error('WebSocket error:', error);
      socket?.close();
    };
  };

  /**
   * Updates the current game state with the provided game details.
   * @param gameDetails GameDetails containing updated game information.
   */
  const setPieces = (gameDetails: GameDetails): void => {
    const pieces: Piece[] = [];
    const userIdBlack = gameDetails.userIdBlack || blackPlayerId;
    const userIdWhite = gameDetails.userIdWhite || whitePlayerId;

    gameDetails.occupiedCells.forEach((cell) => {
      const piece: Piece = {
        cell: { a: cell.a, b: cell.b, c: cell.c },
        type: PieceType[cell.piece.piece as keyof typeof PieceType],
        color: userIdtoColor(cell.piece.userId, userIdWhite!, userIdBlack!),
      };
      pieces.push(piece);
    });
    setgameState(pieces);
  };

  /**
   * Converts userId to corresponding player color.
   * @param userId ID of the user.
   * @param whitePlayerId ID of the white player.
   * @param blackPlayerId ID of the black player.
   * @returns Corresponding player color.
   */
  const userIdtoColor = (userId: number, whitePlayerId: number, blackPlayerId: number): Color => {
    if (userId === whitePlayerId) {
      return Color.WHITE;
    } else if (userId === blackPlayerId) {
      return Color.BLACK;
    } else {
      return Color.RED;
    }
  };

  /**
   * Attempts to reconnect to the WebSocket server with exponential backoff.
   */
  const attemptReconnect = (): void => {
    if (reconnectAttempts < maxReconnectAttempts) {
      reconnectAttempts++;
      setTimeout(connectSocket, reconnectDelay);
    } else {
      toast.error('Server Connection lost');
    }
  };

  useEffect(() => {
    connectSocket();
  }, [gameId]);

  /**
   * Handles cell selection and sends requests to move pieces.
   * @param cell Selected HexCell.
   */
  const onCellSelect = async (cell: HexCell): Promise<void> => {
    for (let i = 0; i < movableCells.length; i++) {
      const availableCell = movableCells[i];
      if (availableCell.a === cell.a && availableCell.b === cell.b && availableCell.c === cell.c) {
        const res = await fetch('/3chess/api/game/moves/select', {
          method: 'POST',
          headers: {
            'Content-Type': 'application/json',
          },
          body: JSON.stringify({
            auth: user!.auth,
            gameId: Number(gameId),
            userId: user!.id,
            origin: lastSelectedCell,
            target: cell,
          }),
        });

        if (res.status === 200) {
          setLastSelectedCell(null);
          setMovableCells([]);
        }
        return;
      }
    }

    const res = await fetch('/3chess/api/game/moves/search', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        auth: user!.auth,
        gameId: Number(gameId),
        cell: cell,
        userId: user!.id,
      }),
    });

    const json = await res.json();
    if (res.status === 200) {
      setLastSelectedCell(cell);
      setMovableCells(json.targets);
    } else {
      toast.warning('Not your turn yet!');
    }
  };

  return (
    <div className="w-full h-full flex items-center justify-center flex-col">
      {!lobby ? (
        <Navigate to="/lobby" />
      ) : (
        <div className="flex justify-center items-center">
          <div className="w-full">
            <ChessBoard gameState={gameState} onCellSelect={onCellSelect} movableCells={movableCells!} />
          </div>
          <div className="w-1/4 absolute top-0 right-0">
            <div className="flex">
              {lobby.userIds.map((member: number, i: number) => (
                <PlayerTitle
                  key={i}
                  isActivePlayer={activeUserId === member}
                  color={userIdtoColor(member, whitePlayerId!, blackPlayerId!)}
                  userId={member}
                />
              ))}
            </div>
          </div>
        </div>
      )}
      {leaderBoard !== null ? (
        <AlertDialog open={isGameOver && leaderBoard !== null && leaderBoard!.length > 0}>
          <AlertDialogContent>
            <AlertDialogHeader>
              <AlertDialogTitle>Game Over!</AlertDialogTitle>
              <AlertDialogDescription>
                {leaderBoard.map((member: number, i: number) => (
                  <div className="flex items-center" key={i}>
                    <p className="font-bold">{i + 1}.</p>
                    <PlayerTitle
                      isActivePlayer={false}
                      color={userIdtoColor(member, whitePlayerId!, blackPlayerId!)}
                      userId={member}
                    />
                  </div>
                ))}
              </AlertDialogDescription>
            </AlertDialogHeader>
            <AlertDialogFooter>
              <AlertDialogAction
                onClick={() => {
                  setLobby(null);
                  navigate('/lobby');
                }}>
                New Game
              </AlertDialogAction>
            </AlertDialogFooter>
          </AlertDialogContent>
        </AlertDialog>
      ) : null}
    </div>
  );
}

export default Game;
