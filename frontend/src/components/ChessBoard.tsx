import React, { useEffect, useRef, useState } from "react";
import { HexCell, Piece } from "@/lib/types.d";

class HexBoard {
    size: number;
    triSize: number;
    cells: HexCell[];

    constructor(size: number) {
        this.size = size;
        this.triSize = 3 * size - 2;
        this.cells = [];

        for (let a = 0; a < this.triSize; a++) {
            for (let b = 0; b < this.triSize - a; b++) {
                this.cells.push({ a, b, c: this.triSize - a - b - 1 });
            }
        }
    }

    isInBounds(cell: HexCell): boolean {
        return (
            !this.isOutOfBounds(cell.a) &&
            !this.isOutOfBounds(cell.b) &&
            !this.isOutOfBounds(cell.c)
        );
    }
    static isCellEqual(first: HexCell, second: HexCell) {
        if (first.a != second.a ||
            first.b != second.b ||
            first.c != second.c) {
            return false;
        }
        return true;
    }

    private isOutOfBounds(i: number): boolean {
        return i > 2 * this.size - 2;
    }
}

interface ChessBoardProps {
    size?: number;
    gameState: Piece[] | undefined
    onCellSelect: (cell: HexCell) => void; // Add this callback function
    movableCells: HexCell[]
}

const ChessBoard: React.FC<ChessBoardProps> = ({ size = 9, gameState, movableCells = [], onCellSelect }) => {
    const canvasRef = useRef<HTMLCanvasElement>(null);
    const [selected, setSelected] = useState<HexCell | null>(null);

    const hexBoard = new HexBoard(size);

    useEffect(() => {
        const canvas = canvasRef.current;
        if (!canvas) return;

        const context = canvas.getContext("2d");
        if (!context) return;

        const resize = () => {
            canvas.width = window.innerWidth;
            canvas.height = window.innerHeight;
            drawBoard(context);
        };

        const onClick = (event: MouseEvent) => {
            if (!canvas) return;
            const rect = canvas.getBoundingClientRect();
            const mouseX = event.clientX - rect.left;
            const mouseY = event.clientY - rect.top;

            let minCell: HexCell | null = null;
            let minDistance = Number.MAX_VALUE;

            for (const cell of hexBoard.cells) {
                const point = domainToScreen(cell, canvas);
                const distance =
                    Math.pow(point.x - mouseX, 2) + Math.pow(point.y - mouseY, 2);
                if (distance < minDistance) {
                    minCell = cell;
                    minDistance = distance;
                }
            }

            setSelected(minCell);
            if (minCell && hexBoard.isInBounds(minCell)) {
                onCellSelect(minCell);
            }

        };

        let animationId: number;
        const animate = () => {
            drawBoard(context);
            animationId = requestAnimationFrame(animate);
        };

        window.addEventListener("resize", resize);
        canvas.addEventListener("click", onClick);
        resize();
        animate();

        return () => {
            window.removeEventListener("resize", resize);
            canvas.removeEventListener("click", onClick);
            cancelAnimationFrame(animationId);
        };
    }, [hexBoard, gameState,movableCells]);


    const normalize = (value: number) => {
        return value / hexBoard.triSize;
    };

    const domainToScreen = (cell: HexCell, canvas: HTMLCanvasElement) => {
        const panelSize = Math.min(canvas.width, canvas.height);
        const cellSize = panelSize / hexBoard.triSize;
        const offsetY = panelSize * (Math.sqrt(3) / 2);
        const x = normalize(cell.a) * panelSize + cell.b * cellSize / 2;
        const y = (1 - normalize(cell.b)) * offsetY;
        return { x, y };
    };

    const getHexagonVertices = (center: { x: number; y: number }, size: number) => {
        const vertices = [];
        for (let i = 0; i < 6; i++) {
            const angle = (Math.PI / 3) * i - Math.PI / 2; // Rotate by 90 degrees
            const x = center.x + size * Math.cos(angle);
            const y = center.y + size * Math.sin(angle);
            vertices.push({ x, y });
        }
        return vertices;
    };

    const drawBoard = (context: CanvasRenderingContext2D) => {
        if (!canvasRef.current) return;

        const canvas = canvasRef.current;
        const panelSize = Math.min(canvas.width, canvas.height);
        const cellSize = panelSize / (hexBoard.triSize * 1.7);
        context.clearRect(0, 0, canvas.width, canvas.height);


        for (const cell of hexBoard.cells) {
            const point = domainToScreen(cell, canvas);

            const sum = cell.a + cell.b * 2;
            let color;
            if (sum % 3 === 0) {
                color = "#bbbbbb";
            } else if (sum % 3 === 1) {
                color = "#999999";
            } else {
                color = "#555555";
            }

            const alpha = hexBoard.isInBounds(cell) ? 1 : 0;
            if (alpha) {
                context.fillStyle = color;
            } else {
                context.fillStyle = "transparent";
                context.strokeStyle = "transparent";
            }
            if (
                selected &&
                cell.a === selected.a &&
                cell.b === selected.b &&
                cell.c === selected.c &&
                hexBoard.isInBounds(selected)
            ){
                context.fillStyle = "pink"
            }

            movableCells.forEach(movaableCell=>{
                if(cell.a == movaableCell.a && cell.b == movaableCell.b && cell.c == movaableCell.c){
                    context.fillStyle = "orange"
                }
            });

            drawHexagon(context, point, cellSize);

            if (gameState) {
                gameState.forEach(piece => {
                    if (HexBoard.isCellEqual(piece.cell, cell)) {
                        const image = new Image();
                        image.src = getPieceImage(piece);
                        image.style.objectFit = "cover";
                        const imageSize = 28;
                        context.drawImage(
                            image,
                            point.x - (imageSize / 2),  // centering x
                            point.y - (imageSize / 2),  // centering y
                            imageSize, // height
                            imageSize  // width
                        );
                    }
                })
            }

            context.fillStyle = "red"
        }

        if (selected) {
            context.fillStyle = "black";

            if(hexBoard.isInBounds(selected)){
                context.fillText(
                    `Selected: (${selected.a}, ${selected.b}, ${selected.c})`,
                    10,
                    20
                );
            }
        }
    };
    const getPieceImage = (piece: Piece) => {
        const color = piece.color.toString()
        // TODO: clean up file names
        function capitalizeFirstLetter(val:string) {
            return String(val).charAt(0).toUpperCase() + String(val).slice(1);
        }
        const type = capitalizeFirstLetter(piece.type.toString().toLowerCase());
        return `/${color}/${type}.png`
    }



    const drawHexagon = (
        context: CanvasRenderingContext2D,
        center: { x: number; y: number },
        size: number
    ) => {
        const vertices = getHexagonVertices(center, size);
        context.beginPath();
        context.moveTo(vertices[0].x, vertices[0].y);
        for (let i = 1; i < vertices.length; i++) {
            context.lineTo(vertices[i].x, vertices[i].y);
        }
        context.closePath();
        context.fill();
        context.stroke();
    };

    return <canvas ref={canvasRef} style={{ display: "block", margin: "auto", backgroundColor: "#ffffff" }} />;
};

export default ChessBoard;
