import { useContext, useEffect, useState } from "react";
import { Navigate, useParams } from "react-router-dom";
import LobbyContext from "@/lib/lobbyContext";
import PlayerTitle from "@/components/PlayerTitle";
import ChessBoard from "@/components/ChessBoard";
import { Color, HexCell, Piece, PieceType } from "@/lib/types.d";
import UserContext from "@/lib/userContext";
import { toast } from "sonner";

function Game() {
    const _cell: HexCell = { a: 1, b: 1, c: 1 };
    const [user, _setUser] = useContext(UserContext);
    const [lobby, _setLobby] = useContext(LobbyContext);
    const [gameState, setgameState] = useState<Piece[]>();
    const [movableCells, setMovableCells] = useState<HexCell[]>([]);
    const [lastSelectedCell, setLastSelectedCell] = useState<HexCell | null>();
    const [activeUserId, setActiveUserId] = useState<number| null>();

    const [whitePlayerId, setWhitePlayerId] = useState<number| null>();
    const [blackPlayerId, setBlackPlayerId] = useState<number| null>();
    const [redPlayerId, setRedPlayerId] = useState<number| null>();

    let socket: WebSocket | null = null;

    const params = useParams();
    const gameId = params.gameId;
    
    const socketUrl = `/3chess/socket/game/${gameId}`;
    let reconnectAttempts = 0;
    const maxReconnectAttempts = 10;
    const reconnectDelay = 2000;

    function connectSocket() {
        socket = new WebSocket(socketUrl);

        socket.onopen = () => {
            console.log("Game socket opened");
            reconnectAttempts = 0;
        };

        socket.onclose = (event) => {
            console.log("Game socket closed", event);
            if (!event.wasClean) {
                attemptReconnect();
            }
        };

        socket.onmessage = (ev: MessageEvent) => {
            type SocketMessage = {
                type: string;
                payload: any;
            };
            console.log("message: " + ev.data);
            const message: SocketMessage = JSON.parse(ev.data);
            console.log(message);
            if (message.type === "GAME_START" || message.type === "GAME_UPDATE") {
                const gameDetails = message.payload;
                const pieces: Piece[] = [];
                gameDetails.occupiedCells.forEach((cell: any) => {
                    const piece: Piece = {
                        cell: { a: cell.a, b: cell.b, c: cell.c },
                        type: PieceType[cell.piece.piece as keyof typeof PieceType],
                        color: getColor(gameDetails, cell.piece.userId),
                    };
                    pieces.push(piece);
                });
                setgameState(pieces);
                setActiveUserId(gameDetails.activeUserId);
                setRedPlayerId(gameDetails.userIdRed);
                setBlackPlayerId(gameDetails.userIdBlack);
                setWhitePlayerId(gameDetails.userIdWhite);
            } else if(message.type == "GAME_END"){
                // TODO: show who won
                toast.info("GAME END");
            }
        };

        socket.onerror = (error) => {
            console.error("WebSocket error:", error);
            socket?.close();
        };
    }

    const userIdtoColor = (userId:number): Color => {
        if(userId == whitePlayerId) {
            return Color.WHITE;
        } else if(userId == blackPlayerId){
            return Color.BLACK;
        } else {
            return Color.RED;
        }
    }

    function attemptReconnect() {
        if (reconnectAttempts < maxReconnectAttempts) {
            reconnectAttempts++;
            console.log(`Reconnecting attempt ${reconnectAttempts}/${maxReconnectAttempts}...`);
            setTimeout(connectSocket, reconnectDelay);
        } else {
            toast.error("Server Connection lost");
        }
    }

    useEffect(() => {
        connectSocket();
    }, [gameId]);

    const getColor = (gameDetails: any, userId: number) => {
        if (gameDetails.userIdWhite === userId) {
            return Color.WHITE;
        } else if (gameDetails.userIdRed === userId) {
            return Color.RED;
        } else {
            return Color.BLACK;
        }
    };

    const onCellSelect = async (cell: HexCell) => {
        console.log("selected: ", cell);
        for (let i = 0; i < movableCells!.length; i++) {
            const availableCell = movableCells![i];
            if (availableCell.a === cell.a && availableCell.b === cell.b && availableCell.c === cell.c) {
                const res = await fetch("/3chess/api/game/moves/select", {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json",
                    },
                    body: JSON.stringify({
                        auth: user.auth,
                        gameId: Number(gameId),
                        userId: user.id,
                        origin: lastSelectedCell,
                        target: cell,
                    }),
                });
                const json = await res.json();
                console.log(json);
                if (res.status === 200) {
                    setLastSelectedCell(null);
                    setMovableCells([]);
                }
                return;
            }
        }
        const res = await fetch("/3chess/api/game/moves/search", {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
            },
            body: JSON.stringify({
                auth: user.auth,
                gameId: Number(gameId),
                cell: cell,
                userId: user.id,
            }),
        });
        const json = await res.json();
        console.log(json);
        if (res.status === 200) {
            setLastSelectedCell(cell);
            setMovableCells(json.targets);
        } else {
            toast.warning("Not your turn yet!");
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
                            {lobby.members.map((member: number, i: number) => (
                                <PlayerTitle key={i} isActivePlayer={activeUserId == member} color={userIdtoColor(member)} userId={member} />
                            ))}
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
}

export default Game;
