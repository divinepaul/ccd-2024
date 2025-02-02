import { describe, it, expect } from 'vitest';
import { HexCell } from '@/lib/types.d';
import HexBoard from '@/lib/HexBoard';

describe('HexBoard', () => {
  const size = 9;
  const board = new HexBoard(size);

  it('should initialize the correct board size', () => {
    expect(board.size).toBe(size);
    expect(board.triSize).toBe(3 * size - 2);
  });

  it('should correctly generate the hex board cells', () => {
    const expectedCellCount = ((3 * size - 2) * (3 * size - 2 + 1)) / 2;
    expect(board.cells.length).toBe(expectedCellCount);
  });

  it('should correctly verify cells within bounds', () => {
    const validCell: HexCell = { a: 2, b: 3, c: 3 };
    expect(board.isInBounds(validCell)).toBe(true);
  });

  it('should correctly identify cells out of bounds', () => {
    const outOfBoundsCell1: HexCell = { a: 81, b: 0, c: 0 };
    const outOfBoundsCell2: HexCell = { a: 1, b: 20, c: 0 };

    expect(board.isInBounds(outOfBoundsCell1)).toBe(false);
    expect(board.isInBounds(outOfBoundsCell2)).toBe(false);
  });

  it('should correctly identify equal cells', () => {
    const cell1: HexCell = { a: 1, b: 2, c: 3 };
    const cell2: HexCell = { a: 1, b: 2, c: 3 };

    expect(HexBoard.isCellEqual(cell1, cell2)).toBe(true);
  });

  it('should correctly identify unequal cells', () => {
    const cell1: HexCell = { a: 1, b: 2, c: 3 };
    const cell2: HexCell = { a: 3, b: 1, c: 2 };

    expect(HexBoard.isCellEqual(cell1, cell2)).toBe(false);
  });
});
