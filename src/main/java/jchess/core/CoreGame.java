package jchess.core;

import jakarta.websocket.Session;
import jchess.Game;
import jchess.HexCell;
import jchess.Piece;
import jchess.communication.bidirectional.CellPosition;

import java.util.ArrayList;
import java.util.List;

// TODO 2nd milestone: is this composition of game within game good/useful/necessary? what are we gaining from this? maybe we can find a better solution...
public class CoreGame extends CoreObject {
    private final Game game;
    private final CoreUser userWhite;
    private final CoreUser userBlack;
    private final CoreUser userRed;
    private final List<Session> sessions = new ArrayList<>();

    public CoreGame(final CoreLobby lobby) {
        this.userWhite = lobby.getUsers().get(0);
        this.userBlack = lobby.getUsers().get(1);
        this.userRed = lobby.getUsers().get(2);

        this.game = new Game(this.userWhite, this.userBlack, this.userRed);
    }

    public CoreUser getUserWhite() {
        return this.userWhite;
    }

    public CoreUser getUserBlack() {
        return this.userBlack;
    }

    public CoreUser getUserRed() {
        return this.userRed;
    }

    public CoreUser getActiveUser() {
        return this.game.getActivePlayer().getUser();
    }

    public Game getGame() {
        return this.game;
    }

    public List<Session> getSessions() {
        return this.sessions;
    }

    public void addSession(final Session session) {
        this.sessions.add(session);
    }

    public List<HexCell> getPossibleMoves(final CellPosition origin) {
        final HexCell originCell = game.getChessboard().getHexCell(origin.getA(), origin.getB(), origin.getC());

        if (originCell.getPiece().isEmpty()) {
            return List.of();
        }

        final Piece piece = originCell.getPiece().get();
        if (!piece.getPlayer().equals(this.game.getActivePlayer())) {
            return List.of();
        }

        return game.getChessboard().getNeighbours(originCell).stream()
                .filter(cell -> cell.getPiece().isEmpty())
                .toList();
    }

    public boolean makeMove(final CellPosition origin, final CellPosition target) {
        final HexCell originCell = game.getChessboard().getHexCell(origin.getA(), origin.getB(), origin.getC());
        final HexCell targetCell = game.getChessboard().getHexCell(target.getA(), target.getB(), target.getC());

        if (originCell.getPiece().isEmpty()) {
            return false;
        }

        final Piece piece = originCell.getPiece().get();
        if (!piece.getPlayer().equals(this.game.getActivePlayer())) {
            return false;
        }

        // TODO: replace with piece movement logic
        if (targetCell.getPiece().isEmpty() && targetCell.isNeighbour(originCell)) {
            targetCell.setPiece(piece);
            originCell.removePiece();
            game.switchActivePlayer();

            return true;
        }

        return false;
    }
}
