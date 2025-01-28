package jchess.core;

import jchess.Piece;

import java.util.Optional;

public record MoveOutcome(boolean successful, Piece movedPiece, Optional<Piece> oldPiece) {
}
