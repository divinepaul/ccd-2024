import { HexCell } from '@/lib/types.d';

/**
 * Class representing a hexagonal game board.
 */
export default class HexBoard {
  /**
   * Size of the hexagonal board.
   */
  size: number;

  /**
   * Triangular size derived from the board size.
   */
  triSize: number;

  /**
   * List of hexagonal cells on the board.
   */
  cells: HexCell[];

  /**
   * Creates an instance of HexBoard.
   * @param size - The size of the hexagonal board.
   */
  constructor(size: number) {
    this.size = size;
    this.triSize = 3 * size - 2;
    this.cells = [];

    // Initialize the cells of the board.
    for (let a = 0; a < this.triSize; a++) {
      for (let b = 0; b < this.triSize - a; b++) {
        this.cells.push({ a, b, c: this.triSize - a - b - 1 });
      }
    }
  }

  /**
   * Checks whether a given cell is within the board bounds.
   * @param cell - The hexagonal cell to check.
   * @returns `true` if the cell is within bounds, otherwise `false`.
   */
  isInBounds(cell: HexCell): boolean {
    return !this.isOutOfBounds(cell.a) && !this.isOutOfBounds(cell.b) && !this.isOutOfBounds(cell.c);
  }

  /**
   * Compares two hexagonal cells for equality.
   * @param first - The first hexagonal cell.
   * @param second - The second hexagonal cell.
   * @returns `true` if the cells are equal, otherwise `false`.
   */
  static isCellEqual(first: HexCell, second: HexCell): boolean {
    return first.a === second.a && first.b === second.b && first.c === second.c;
  }

  /**
   * Checks if a given index is out of the board bounds.
   * @param i - The index to check.
   * @returns `true` if the index is out of bounds, otherwise `false`.
   */
  private isOutOfBounds(i: number): boolean {
    return i > 2 * this.size - 2;
  }
}
