package jchess;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TestScenario {
    private static final String PLAYER_PATTERN_FMT = "(?<player>%s)\\[.+?]";

    private static final Pattern PIECE_PATTERN = Pattern.compile("(?<piece>[PRHBQK])(?<x>[0-7]):(?<y>[0-7])");

    private final Map<String, List<PlannedSquare>> testPositions = new HashMap<>();

    private final String encodedScenario;

    private final TestGame testGame;

    /**
     * <p>
     * Creates a test scenario from a given scenario code.
     * </p>
     * <h2>Scenario Code</h2>
     * <pre>{player 1}[{piece 1}{x}:{y},..., {piece n}{x}:{y}], {player 2}[...]</pre>
     * (blanks are optional, any newline characters are ignored)
     * <p>
     * <h3>Player Codes</h3>
     * <ul>
     *     <li>b = "black"</li>
     *     <li>w = "white"</li>
     * </ul>
     * </p>
     * <p>
     * <h3>Piece Codes</h3>
     * <ul>
     *     <li>P = "Pawn"</li>
     *     <li>R = "Rook"</li>
     *     <li>H = "Knight" (Horse ;))</li>
     *     <li>B = "Bishop"</li>
     *     <li>Q = "Queen"</li>
     *     <li>K = "King"</li>
     * </ul>
     * </p>
     * <p>
     *     <h3>X/Y</h3>
     *     The piece's X and Y indices on the chess board (0 <= X|Y <= 7).
     * </p>
     * <p>
     *     <h3>Example</h3>
     *     <pre>b[K0:0, P0:4, P1:5]w[Q0:1, K7:7]</pre>
     * </p>
     *
     * @param encodedScenario The scenario in string form as described above.
     * @throws IllegalArgumentException If the scenario cannot be parsed.
     */
    TestScenario(final String encodedScenario, final String whitePlayerName, final String blackPlayerName) throws IllegalArgumentException {
        this.encodedScenario = encodedScenario.replaceAll("[\\s\t\n]", "");
        loadPlayerState(whitePlayerName);
        loadPlayerState(blackPlayerName);

        this.testGame = new TestGame(this, whitePlayerName, blackPlayerName);
    }

    Game getGame() {
        return this.testGame;
    }

    private List<PlannedSquare> getSquares(final String playerName) {
        return testPositions.get(playerName);
    }

    private void loadPlayerState(final String playerCode) throws IllegalArgumentException {
        final Pattern playerPattern = Pattern.compile(String.format(PLAYER_PATTERN_FMT, playerCode));
        final Matcher matcher = playerPattern.matcher(this.encodedScenario);

        if (!matcher.find()) {
            throw new IllegalArgumentException("Invalid scenario: " + this.encodedScenario);
        }

        final List<PlannedSquare> pieces = loadPieces(matcher.group());

        this.testPositions.put(playerCode, pieces);
    }

    private List<PlannedSquare> loadPieces(final String pieceCodes) {
        final List<PlannedSquare> squares = new ArrayList<>();
        final Matcher matcher = PIECE_PATTERN.matcher(pieceCodes);

        while (matcher.find()) {
            final String pieceCode = matcher.group("piece");
            final int x = Integer.parseInt(matcher.group("x"));
            final int y = Integer.parseInt(matcher.group("y"));

            squares.add(new PlannedSquare(loadPiece(pieceCode), x, y));
        }

        return squares;
    }

    private PieceLoader loadPiece(final String pieceCode) throws IllegalArgumentException {
        return switch (pieceCode) {
            case "K" -> King::new;
            case "Q" -> Queen::new;
            case "B" -> Bishop::new;
            case "H" -> Knight::new;
            case "R" -> Rook::new;
            case "P" -> Pawn::new;
            default -> throw new IllegalArgumentException("Unknown piece code: " + pieceCode);
        };
    }

    record PlannedSquare(PieceLoader piece, int x, int y) {
    }

    @FunctionalInterface
    interface PieceLoader {
        Piece createPiece(final Chessboard board, final Player player);
    }

    static class TestGame extends Game {
        TestGame(final TestScenario scenario, final String blackName, final String whiteName) {
            this.settings.playerBlack.name = blackName;
            this.settings.playerWhite.name = whiteName;
            this.settings.playerBlack.setType(Player.playerTypes.localUser);
            this.settings.playerWhite.setType(Player.playerTypes.localUser);
            this.settings.gameMode = Settings.gameModes.loadGame;
            this.settings.gameType = Settings.gameTypes.local;

            this.settings.playerBlack.goDown = true;

            this.setSquares(this.settings.playerBlack, scenario.getSquares(blackName));
            this.setSquares(this.settings.playerWhite, scenario.getSquares(whiteName));
        }

        private void setSquares(final Player player, final List<TestScenario.PlannedSquare> squares) {
            final Chessboard board = this.chessboard;

            for (final TestScenario.PlannedSquare square : squares) {
                final Piece p = square.piece().createPiece(board, player);
                if (p instanceof King) {
                    if (player == this.settings.playerBlack) {
                        this.chessboard.kingBlack = (King) p;
                    } else {
                        this.chessboard.kingWhite = (King) p;
                    }
                }
                board.squares[square.x()][square.y()].setPiece(p);
            }
        }

        @Override
        public String toString() {

            final Chessboard board = this.chessboard;
            final StringBuilder builder = new StringBuilder("   ");

            for (final Square square : board.squares[0]) {
                builder.append(" ").append(square.pozY).append("  ");
            }

            builder.append("\n");

            for (int r = 0; r < board.squares.length; r++) {
                final StringBuilder b = new StringBuilder(r).append(" ");
                b.append(r).append(" ");
                for (int c = 0; c < board.squares[r].length; c++) {
                    final Square square = board.squares[r][c];
                    b.append("[");
                    final String s = (square.piece == null) ? "  " : square.piece.player.name + square.piece.name.charAt(0);
                    b.append(s).append("]");
                }
                builder.append(b).append("\n");
            }

            return builder.toString();
        }
    }
}
