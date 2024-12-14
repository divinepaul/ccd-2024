import {
    Card,
    CardContent,
    CardHeader,
    CardTitle,
} from "@/components/ui/card"
import { useContext, useEffect, useRef } from "react"
import { Navigate } from "react-router-dom"
import LobbyContext from "@/lib/lobbyContext"
import PlayerTitle from "@/components/PlayerTitle";



type Point = {
    x: number;
    y: number;
};

type HexCell = {
    a: number;
    b: number;
    c: number;
};

type HexBoard = {
    cells: HexCell[];
    size: number;
    triSize: number;
};


function Game() {
    const canvasRef = useRef<HTMLCanvasElement | null>(null);
    const MARGIN = 0;
    const BOARD_COLORS = ['#eee', '#AAA', '#666'];
    const SELECTION_COLOR = '#f00';

    //let [user, setUser] = useContext(UserContext);
    let [lobby, _setLobby] = useContext(LobbyContext);

    let selected: HexCell | null = null;
    const createBoard = (size: number): HexBoard => {
        const cells: HexCell[] = [];
        const triSize = 3 * size - 2;

        for (let a = 0; a < triSize - size + 1; a++) {
            for (let b = 0; b < triSize - a; b++) {
                const c = triSize - a - b;
                if (b > 2 * size - 2 || c > 2 * size - 1) continue;
                cells.push({ a, b, c: triSize - a - b - 1 });
            }
        }

        return { size, cells, triSize };
    };
    let board: HexBoard = createBoard(9);

    const getPanelSize = (): number => {
        const canvas = canvasRef.current;
        return canvas ? Math.min(canvas.width, canvas.height) - 2 * MARGIN : 0;
    };

    const toScreenCoords = (cell: HexCell, hexSize: number, panelSize: number, cellSize: number): Point => {
        const yOffset = (Math.sqrt(3) / 2) * panelSize;

        const x = MARGIN + (cell.a / hexSize) * panelSize + (cell.b * cellSize) / 2 - (cellSize * hexSize) / 5;
        const y = MARGIN + (1 - cell.b / hexSize) * yOffset;

        return { x, y };
    };

    const distSq = (point1: Point, point2: Point): number => {
        const dx = point1.x - point2.x;
        const dy = point1.y - point2.y;
        return dx * dx + dy * dy;
    };

    const getClosestCell = (position: Point): HexCell | null => {
        const panelSize = getPanelSize();
        const cellSize = panelSize / (2 * board.size + 2);

        let minDist = Number.MAX_SAFE_INTEGER;
        let minCell: HexCell | null = null;

        board.cells.forEach((cell) => {
            const cellPosition = toScreenCoords(cell, board.size, panelSize, cellSize);
            const d = distSq(position, cellPosition);

            if (d < minDist) {
                minDist = d;
                minCell = cell;
            }
        });


        return minCell;
    };

    const onMouseClick = (event: MouseEvent) => {
        if (event.button !== 0 || !board) return;

        const canvas = canvasRef.current;
        if (canvas) {
            const rect = canvas.getBoundingClientRect();
            const position: Point = { x: event.clientX - rect.left, y: event.clientY - rect.top };

            selected = getClosestCell(position);
            drawBoard();
        }
    };

    const drawBoard = () => {
        const canvas = canvasRef.current;
        if (!canvas) return;

        canvas.width = window.innerWidth;
        canvas.height = window.innerHeight;

        const ctx = canvas.getContext('2d');
        if (!ctx) return;

        ctx.clearRect(0, 0, canvas.width, canvas.height);
        draw(ctx);
    };

    const draw = (ctx: CanvasRenderingContext2D) => {
        const panelSize = getPanelSize();
        const cellSize = panelSize / (2 * board.size);

        const radius = cellSize / 2;
        const ru = (Math.sqrt(3) / 2) * radius;

        board.cells.forEach((cell) => {
            const center = toScreenCoords(cell, 2 * board.size, panelSize, cellSize);
            ctx.fillStyle = BOARD_COLORS[(cell.a + cell.b * 2) % 3];

            if (cell === selected) {
                ctx.fillStyle = SELECTION_COLOR;
            }

            ctx.beginPath();

            for (let i = 29; i < 359; i += 60) {
                const x = (radius + radius - ru) * Math.cos((i * Math.PI) / 180) + center.x;
                const y = (radius + radius - ru) * Math.sin((i * Math.PI) / 180) + center.y;
                ctx.lineTo(x, y);
            }

            ctx.closePath();
            ctx.fill();

            if (cell === selected) {
                ctx.fillStyle = '#0f0';
                ctx.fillRect(center.x, center.y, 2, 2);
            }
        });
    };


    useEffect(() => {
        const canvas = canvasRef.current;
        if (canvas) {
            canvas.addEventListener('click', onMouseClick);
            drawBoard();
        }

        return () => {
            if (canvas) canvas.removeEventListener('click', onMouseClick);
        };
    }, []);

    return <div className="w-full h-full flex items-center justify-center flex-col">
        {!lobby ? <Navigate to="/lobby" />
            :
            <div className="flex justify-center items-center">
                <div className="w-1/2">
                    <canvas ref={canvasRef} />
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
