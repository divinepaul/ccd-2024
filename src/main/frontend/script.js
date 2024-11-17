const MARGIN = 10;

const BOARD_COLORS = ['#fff', '#AAA', '#666'];

const SELECTION_COLOR = '#f00';

const Point = {
    x: 0,
    y: 0,
}

const HexCell = {
    a: -1,
    b: -1,
    c: -1,
}

const HexBoard = {
    /**@type {HexCell[]} */
    cells: [],
    size: 0,
    triSize: 0,
}

/**
 * @type {HexCell|null}
 */
let selected = null;

/**
 * @type {HexBoard}
 */
let board = createBoard(9);

/**
 * @param {MouseEvent} event
 */
function onMouseClick(event) {
    if (event.button !== 0) {
        return;
    }
    if (board == null) {
        return;
    }

    selected = getClosestCell({x: event.x, y: event.y});

    console.log(selected);

    drawBoard();
}

function getClosestCell(position) {
    const panelSize = getPanelSize();
    const cellSize = panelSize / (2 * board.size + 2);

    let minDist = Number.MAX_SAFE_INTEGER;
    let minCell = null;

    board.cells.forEach(cell => {
        const cellPosition = toScreenCoords(cell, board.size, panelSize, cellSize);
        const d = distSq(position, cellPosition);

        if (d < minDist) {
            minDist = d;
            minCell = cell;
        }
    });

    console.log(position.x + ", " + position.y);
    console.log(minDist);

    return minCell;
}

/**
 * @param {Point} point1
 * @param {Point} point2
 */
function distSq(point1, point2) {
    const dx = point1.x - point2.x;
    const dy = point1.y - point2.y;

    return dx * dx + dy * dy;
}

/**
 * @param {HexCell} cell
 * @param {number} hexSize
 * @param {number} panelSize
 * @param {number} cellSize
 * @returns {Point}
 */
function toScreenCoords(cell, hexSize, panelSize, cellSize) {
    const yOffset = (Math.sqrt(3) / 2) * panelSize;

    const x = MARGIN + (cell.a / hexSize) * panelSize + (cell.b * cellSize / 2) - (cellSize * hexSize / 5);
    const y = MARGIN + (1 - (cell.b / hexSize)) * yOffset;

    return {x: x, y: y};
}

/**
 * @returns {number}
 */
function getPanelSize() {
    const canvas = document.getElementById("board");
    return Math.min(canvas.width, canvas.height) - 2 * MARGIN;
}

function drawBoard() {
    /**@type {HTMLCanvasElement} */
    const canvas = document.getElementById("board");
    if (!canvas.getContext) {
        return;
    }

    canvas.width = window.innerWidth;
    canvas.height = window.innerHeight;

    /**@type {CanvasRenderingContext2D} */
    const ctx = canvas.getContext("2d");

    console.log(board);

    ctx.clearRect(0, 0, canvas.width, canvas.height);
    draw(ctx);
}

/**
 * @param {number} size
 * @returns {HexBoard}
 */
function createBoard(size) {
    /**@type {HexCell[]} */
    const cells = []
    const triSize = 3 * size - 2;


    for (let a = 0; a < triSize - size + 1; a++) {
        for (let b = 0; b < triSize - a; b++) {
            const c = triSize - a - b;
            if (b > 2 * size - 2) {
                continue;
            }
            if (c > 2 * size - 1) {
                continue;
            }
            let cell = {a: a, b: b, c: triSize - a - b - 1};
            cells.push(cell);
        }
    }

    let board = {size: size, cells: cells, triSize: triSize};
    board.size = size;
    board.cells = cells;
    board.triSize = triSize;

    return board;
}

/**
 * @param {CanvasRenderingContext2D} ctx
 */
function draw(ctx) {
    const panelSize = getPanelSize();
    const cellSize = panelSize / (2 * board.size);

    const radius = cellSize / 2;
    const ru = Math.sqrt(3) / 2 * radius;

    board.cells.forEach(cell => {
        const center = toScreenCoords(cell, (2 * board.size), panelSize, cellSize);
        ctx.fillStyle = BOARD_COLORS[(cell.a + cell.b * 2) % 3];

        if (cell === selected) {
            ctx.fillStyle = SELECTION_COLOR;
        }

        ctx.beginPath();

        for (let i = 29; i < 359; i += 60) {
            // double rad = Math.toRadians(i);

            // int x = (int) ((radius + radius - ru - margin) * Math.cos(rad) + p.x);
            const x = (radius + radius - ru) * Math.cos(i * Math.PI / 180) + center.x;
            const y = (radius + radius - ru) * Math.sin(i * Math.PI / 180) + center.y;

            ctx.lineTo(x, y);
            // int y = (int) ((radius  + radius - ru - margin) * Math.sin(rad) + p.y);
        }

        ctx.closePath();
        ctx.fill();

        if (cell === selected) {
            ctx.fillStyle = '#0f0';
            ctx.fillRect(center.x, center.y, 2, 2);
        }
    });
}