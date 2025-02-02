/* eslint-disable no-unused-vars */
export interface HexCell {
  a: number;
  b: number;
  c: number;
}

export enum PieceType {
  KING = 'king',
  QUEEN = 'queen',
  PAWN = 'pawn',
  BISHOP = 'bishop',
  KNIGHT = 'knight',
  ROOK = 'rook',
  INFILTRATOR = 'infiltrator',
}
export enum Color {
  WHITE = 'white',
  BLACK = 'black',
  RED = 'red',
}

export type Piece = {
  type: PieceType;
  color: Color;
  cell: HexCell;
};

export type User = {
  auth: string;
  id: number;
  userName: string;
};

export type LobbyType = {
  lobbyName: string;
  id: number;
  userIds: number[];
  ownerId: number;
};
