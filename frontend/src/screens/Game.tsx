import { useContext, useEffect,  useState } from "react"
import { Navigate, useParams } from "react-router-dom"
import LobbyContext from "@/lib/lobbyContext"
import PlayerTitle from "@/components/PlayerTitle";
import ChessBoard from "@/components/ChessBoard";
import { Color, HexCell, Piece, PieceType } from "@/lib/types.d";
import UserContext from "@/lib/userContext";
import { toast } from "sonner";


function Game() {

    // let [user, _setUser] = useContext(UserContext);
    // let [lobby, setLobby] = useContext(LobbyContext);

    const _cell: HexCell = { a: 1, b: 1, c: 1 };
    const [user, _setUser] = useContext(UserContext);
    const [lobby, _setLobby] = useContext(LobbyContext);
    const [gameState, setgameState] = useState<Piece[]>();
    const [movableCells,setMovableCells] = useState<HexCell[]>([]);
    const [lastSelectedCell,setLastSelectedCell] = useState<HexCell|null>();
    const params = useParams()
    const gameId = params.gameId;

    const getColor = (gameDetails:any,userId:number) => {
        if(gameDetails.userIdWhite == userId) {
            return Color.WHITE;
        } else if(gameDetails.userIdRed == userId){
            return Color.RED;
        } else {
            return Color.BLACK;
        }
    }

    useEffect(() => {
        const socket = new WebSocket("/3chess/socket/game/" + gameId);
        socket.onopen = () => console.log("Game socket opened");
        socket.onclose = ()=> console.log("game socket closed");
        socket.onmessage = (ev: MessageEvent) => {
            type SocketMessage = {
                type: string,
                payload: any
            }
            console.log("message: " + ev.data);
            const message: SocketMessage = JSON.parse(ev.data);
            console.log(message)
             if (message.type == "GAME_START" || message.type == "GAME_UPDATE") {
                const gameDetails = message.payload;
                const pieces: Piece[] = [];
                gameDetails.occupiedCells.forEach((cell:any) => {
                    const piece: Piece = { 
                        cell: {a:cell.a,b: cell.b, c: cell.c},
                        type: PieceType[cell.piece.piece as keyof typeof PieceType],
                        color: getColor(gameDetails,cell.piece.userId) 
                    };
                    pieces.push(piece);
                });
                setgameState(pieces);
             } 
           }
    },[gameId])


    const onCellSelect = async (cell:HexCell) => {
        console.log("selected: ",cell);
        for (let i = 0; i < movableCells!.length; i++) {
            const availableCell = movableCells![i];
            if(availableCell.a == cell.a && availableCell.b == cell.b && availableCell.c == cell.c){
                const res = await fetch("/3chess/api/game/moves/select", {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json"
                    },
                    body: JSON.stringify({
                        auth: user.auth,
                        gameId: Number(gameId),
                        userId: user.id,
                        origin: lastSelectedCell,
                        target: cell 
                    })
                });
                const json = await res.json();
                console.log(json)
                if (res.status == 200) {
                    setLastSelectedCell(null);
                    setMovableCells([]);
                }
                return;
            }
        }
        const res = await fetch("/3chess/api/game/moves/search", {
            method: "POST",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify({
                auth: user.auth,
                gameId: Number(gameId),
                cell: cell,
                userId: user.id
            })
        });
        const json = await res.json();
        console.log(json)
        if (res.status == 200) {
            setLastSelectedCell(cell);
            setMovableCells(json.targets);
        } else {
            toast.warning("Not your turn yet!")
        }
    }


    return <div className="w-full h-full flex items-center justify-center flex-col">
        {!lobby ? <Navigate to="/lobby" />
            :
            <div className="flex justify-center items-center">
                <div className="w-full">
                    <ChessBoard gameState={gameState} onCellSelect={onCellSelect} movableCells={movableCells!} />
                </div>
                <div className="w-1/4 absolute top-0 right-0">
                    <div className="flex">
                        {lobby.members.map((member: number, i: number) => {
                            return <PlayerTitle key={i} userId={member} />
                        })}
                    </div>
                </div>
            </div>
        }
    </div>

}


export default Game;
