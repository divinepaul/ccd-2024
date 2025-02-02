import React, { useEffect, useRef, useState } from 'react';
import { HexCell, Piece } from '@/lib/types.d';
import HexBoard from '@/lib/HexBoard';

/**
 * Props for the ChessBoard component.
 */
interface ChessBoardProps {
  /**
   * Size of the hexagonal chess board. Defaults to 9.
   */
  size?: number;
  /**
   * Current state of game pieces on the board.
   */
  gameState: Piece[] | undefined;
  /**
   * Callback triggered when a cell is selected.
   */
  onCellSelect: (_cell: HexCell) => void;
  /**
   * Cells where pieces can move.
   */
  movableCells: HexCell[];
}

/**
 * ChessBoard component that renders an interactive hexagonal chess board.
 * @param size - The size of the board.
 * @param gameState - State of the pieces on the board.
 * @param movableCells - Cells where pieces can move.
 * @param onCellSelect - Callback for cell selection.
 */
const ChessBoard: React.FC<ChessBoardProps> = ({ size = 9, gameState, movableCells = [], onCellSelect }) => {
  const canvasRef = useRef<HTMLCanvasElement>(null);
  const [selected, setSelected] = useState<HexCell | null>(null);

  const hexBoard = new HexBoard(size);

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;

    const context = canvas.getContext('2d');
    if (!context) return;

    /**
     * Resizes the canvas and redraws the board.
     */
    const resize = () => {
      canvas.width = window.innerWidth;
      canvas.height = window.innerHeight;
      drawBoard(context);
    };

    /**
     * Handles canvas click events to select cells.
     * @param event - Mouse click event.
     */
    const onClick = (event: MouseEvent) => {
      if (!canvas) return;
      const rect = canvas.getBoundingClientRect();
      const mouseX = event.clientX - rect.left;
      const mouseY = event.clientY - rect.top;

      let minCell: HexCell | null = null;
      let minDistance = Number.MAX_VALUE;

      for (const cell of hexBoard.cells) {
        const point = domainToScreen(cell, canvas);
        const distance = Math.pow(point.x - mouseX, 2) + Math.pow(point.y - mouseY, 2);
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
    /**
     * Animates the board by continuously redrawing it.
     */
    const animate = () => {
      drawBoard(context);
      animationId = requestAnimationFrame(animate);
    };

    window.addEventListener('resize', resize);
    canvas.addEventListener('click', onClick);
    resize();
    animate();

    return () => {
      window.removeEventListener('resize', resize);
      canvas.removeEventListener('click', onClick);
      cancelAnimationFrame(animationId);
    };
  }, [hexBoard, gameState, movableCells]);

  /**
   * Normalizes a value based on the board's triangular size.
   * @param value - The value to normalize.
   * @returns Normalized value.
   */
  const normalize = (value: number) => {
    return value / hexBoard.triSize;
  };

  /**
   * Converts domain coordinates to screen coordinates.
   * @param cell - Hexagonal cell.
   * @param canvas - Canvas element.
   * @returns Screen coordinates for the given cell.
   */
  const domainToScreen = (cell: HexCell, canvas: HTMLCanvasElement) => {
    const panelSize = Math.min(canvas.width, canvas.height);
    const cellSize = panelSize / hexBoard.triSize;
    const offsetY = panelSize * (Math.sqrt(3) / 2);
    const x = normalize(cell.a) * panelSize + (cell.b * cellSize) / 2;
    const y = (1 - normalize(cell.b)) * offsetY;
    return { x, y };
  };

  /**
   * Computes vertices of a hexagon.
   * @param center - Center point of the hexagon.
   * @param size - Size of the hexagon.
   * @returns Array of vertices.
   */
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

  /**
   * Draws the hexagonal board.
   * @param context - Canvas rendering context.
   */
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
        color = '#bbbbbb';
      } else if (sum % 3 === 1) {
        color = '#999999';
      } else {
        color = '#555555';
      }

      const alpha = hexBoard.isInBounds(cell) ? 1 : 0;
      if (alpha) {
        context.fillStyle = color;
        context.strokeStyle = 'black';
      } else {
        context.fillStyle = 'transparent';
        context.strokeStyle = 'transparent';
      }
      if (
        selected &&
        cell.a === selected.a &&
        cell.b === selected.b &&
        cell.c === selected.c &&
        hexBoard.isInBounds(selected)
      ) {
        context.fillStyle = 'pink';
      }

      movableCells.forEach((movaableCell) => {
        if (cell.a == movaableCell.a && cell.b == movaableCell.b && cell.c == movaableCell.c) {
          context.fillStyle = 'orange';
        }
      });

      drawHexagon(context, point, cellSize);

      if (gameState) {
        gameState.forEach((piece) => {
          if (HexBoard.isCellEqual(piece.cell, cell)) {
            const image = new Image();
            image.src = getPieceImage(piece);
            image.style.objectFit = 'cover';
            const imageSize = 28;
            context.drawImage(
              image,
              point.x - imageSize / 2, // centering x
              point.y - imageSize / 2, // centering y
              imageSize, // height
              imageSize // width
            );
          }
        });
      }

      context.fillStyle = 'red';
    }

    if (selected) {
      context.fillStyle = 'black';

      if (hexBoard.isInBounds(selected)) {
        context.fillText(`Selected: (${selected.a}, ${selected.b}, ${selected.c})`, 10, 20);
      }
    }
  };

  /**
   * Gets the image path for a game piece.
   * @param piece - Game piece.
   * @returns Image path for the piece.
   */
  const getPieceImage = (piece: Piece) => {
    const color = piece.color.toString();
    /**
     * Capitalizes the first letter of a string.
     * @param val - The string to capitalize.
     * @returns Capitalized string.
     */
    function capitalizeFirstLetter(val: string) {
      return String(val).charAt(0).toUpperCase() + String(val).slice(1);
    }
    const type = capitalizeFirstLetter(piece.type.toString().toLowerCase());
    return `/${color}/${type}.png`;
  };

  /**
   * Draws a hexagon on the canvas.
   * @param context - Canvas rendering context.
   * @param center - Center point of the hexagon.
   * @param size - Size of the hexagon.
   */
  const drawHexagon = (context: CanvasRenderingContext2D, center: { x: number; y: number }, size: number) => {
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

  return <canvas ref={canvasRef} style={{ display: 'block', margin: 'auto', backgroundColor: '#ffffff' }} />;
};

export default ChessBoard;
