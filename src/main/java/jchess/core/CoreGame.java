package jchess.core;

import jakarta.websocket.Session;
import jchess.Game;
import jchess.HexCell;
import jchess.Piece;
import jchess.Player;
import jchess.communication.bidirectional.CellPosition;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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

    public MoveOutcome makeMove(final CellPosition origin, final CellPosition target) {
        final HexCell originCell = game.getChessboard().getHexCell(origin.getA(), origin.getB(), origin.getC());
        final HexCell targetCell = game.getChessboard().getHexCell(target.getA(), target.getB(), target.getC());

        if (!isValidMove(originCell, targetCell)) {
            return new MoveOutcome(false, null, Optional.empty());
        }

        final Optional<Piece> oldTargetPiece = targetCell.getPiece();
        final Piece movedPiece = originCell.getPiece().get();

        targetCell.setPiece(movedPiece);
        originCell.removePiece();
        game.switchActivePlayer();
        System.out.println("move made");

        return new MoveOutcome(true, movedPiece, oldTargetPiece);
    }

    private boolean isValidMove(final HexCell origin, final HexCell target) {
        if (origin.getPiece().isEmpty()) {
            System.out.println("no piece on origin cell");
            return false;
        }

        final Player player = origin.getPiece().get().getPlayer();
        if (!player.equals(this.game.getActivePlayer())) {
            System.out.println("cannot move opponent's piece");
            return false;
        }

        if (target.getPiece().isPresent() && target.getPiece().get().getPlayer().equals(player)) {
            System.out.println("cannot take own pieces");
            return false;
        }

        // TODO replace with piece movement logic
        return origin.isNeighbour(target);
    }
}
