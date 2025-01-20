import {
    Card,
    CardContent,
    CardHeader,
    CardTitle,
} from "@/components/ui/card"
import { useContext, useEffect,  useState } from "react"
import { Navigate } from "react-router-dom"
import LobbyContext from "@/lib/lobbyContext"
import PlayerTitle from "@/components/PlayerTitle";
import ChessBoard from "@/components/ChessBoard";
import { Color, HexCell, Piece, PieceType } from "@/lib/types.d";


function Game() {

    const _cell: HexCell = { a: 1, b: 1, c: 1 };
    //let [user, setUser] = useContext(UserContext);
    const [lobby, _setLobby] = useContext(LobbyContext);
    const [gameState, setgameState] = useState<Piece[]>();

    useEffect(() => {
        // gen white pieces
        const pieces: Piece[] = [];
        for (let a = 7, c = 16; a <= 16; a++, c--) {
            pieces.push({
                cell: { a: a, c: c, b: 1 },
                color: Color.WHITE,
                type: PieceType.PAWN
            })
        }
        for (let a = 7, c = 15; a <= 15; a++, c--) {
            pieces.push({
                cell: { a: a, c: c, b: 2 },
                color: Color.WHITE,
                type: PieceType.PAWN
            })
        }
        // gen black ones
        for (let b = 7, c = 16; b <= 16; b++, c--) {
            pieces.push({
                cell: { a: 1, c: c, b: b },
                color: Color.BLACK,
                type: PieceType.PAWN
            })
        }
        for (let b = 7, c = 15; b <= 15; b++, c--) {
            pieces.push({
                cell: { a: 2, c: c, b: b },
                color: Color.BLACK,
                type: PieceType.PAWN
            })
        }
        //gen red ones
        for (let a = 7, b = 16; a <= 16; a++, b--) {
            pieces.push({
                cell: { a: a, c: 1, b: b },
                color: Color.RED,
                type: PieceType.PAWN
            })
        }
        for (let a = 7, b = 15; a <= 15; a++, b--) {
            pieces.push({
                cell: { a: a, c: 2, b: b },
                color: Color.RED,
                type: PieceType.PAWN
            })
        }

        setgameState(pieces);
    },[])



    return <div className="w-full h-full flex items-center justify-center flex-col">
        {!lobby ? <Navigate to="/lobby" />
            :
            <div className="flex justify-center items-center">
                <div className="w-1/2">
                    <ChessBoard gameState={gameState} />
                </div>
                <Card className="w-1/4">
                    <CardHeader>
                        <CardTitle>Players</CardTitle>
                    </CardHeader>
                    <CardContent>
                        {lobby.members.map((member: any, _i: number) => {
                            return <PlayerTitle userId={member} />
                        })}
                    </CardContent>
                </Card>
            </div>
        }
    </div>

}


export default Game;
