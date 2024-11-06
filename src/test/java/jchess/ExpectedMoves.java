package jchess;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class ExpectedMoves {
    private static final Pattern MOVES_PATTERN = Pattern.compile("(?<from>[0-7]:[0-7])->(?<to>[0-7]:[0-7]|XXX)");

    private static final Pattern RANGES_PATTERN = Pattern.compile("(?<from>[0-7]:[0-7])->(?<x>[0-7])(-(?<xmax>[0-7]))?:(?<y>[0-7])(-(?<ymax>[0-7]))?(?=$|,)");

    private final Map<Square, List<Square>> expectedMoves;

    /**
     * <h2>Moves</h2>
     * <pre>{x_0}:{y_0}->{x_i}:{y_i}, {x_0}:{y_0}->{x_j}:{y_j}, {x_n}:{y_n}->{x_m}:{y_m}</pre>
     * <p>
     * Follows the pattern "from->to", representing valid coordinates on the chessboard.
     * All occurrences of the same "from" value are mapped to a list of "to" values.
     * </p>
     * <h3>Range Notations</h3>
     * <p>
     * Instead of typing out each square individually, use the range notation.
     * </p>
     * <p>
     * To denote a range within a row, use:
     * <pre>{x}{y}->{x_min}-{x_max}{y}</pre>
     * The same way, a range within a column can be written as:
     * <pre>{x}{y}->{x}{y_min}-{y_max}</pre>
     * If a range is provided for both x and y, a line of expected squares will be plotted
     * between both coordinates (useful for diagonals).
     * </p>
     * <p>
     * Note:
     *     <ul>
     *         <li>Ranges are inclusive on both ends.</li>
     *         <li>Ranges automatically exclude the "from" square.</li>
     *     </ul>
     * </p>
     * <h3>Expect "Nothing"</h3>
     * <p>
     *     To add 'no possible moves' use the notation:
     * </p>
     * <pre>{x}{y}->XXX</pre>
     *
     * @param encodedMoves The expected possible moves in string form as described above.
     */
    ExpectedMoves(final Game game, final String encodedMoves) {
        this.expectedMoves = getExpectedMoves(game.chessboard, replaceRangeNotations(encodedMoves));
    }

    public Map<Square, List<Square>> getExpectedMoves() {
        return expectedMoves;
    }

    private static String replaceRangeNotations(final String encodedMoves) {
        final Matcher m = RANGES_PATTERN.matcher(encodedMoves);
        return m.replaceAll(ExpectedMoves::replace);
    }

    private static String replace(final MatchResult match) {
        if (match.group("xmax") == null && match.group("ymax") == null) {
            return match.group();
        }

        final String from = match.group("from");
        final int xMin = Integer.parseInt(match.group("x"));
        final int yMin = Integer.parseInt(match.group("y"));

        int xMax = xMin;
        if (match.group("xmax") != null) {
            xMax = Integer.parseInt(match.group("xmax"));
        }

        int yMax = yMin;
        if (match.group("ymax") != null) {
            yMax = Integer.parseInt(match.group("ymax"));
        }

        final double dx = xMax - xMin;
        final double dy = yMax - yMin;

        final double m = dx / dy;
        final double n = yMin - xMin * m;

        final List<String> tuples = new ArrayList<>();
        if (dx > dy) {
            for (int x = xMin; x <= xMax; x++) {
                if (yMin == yMax) {
                    tuples.add(x + ":" + yMin);
                } else {
                    tuples.add(x + ":" + Math.round(m * x + n));
                }
            }
        } else {
            for (int y = yMin; y <= yMax; y++) {
                if (xMin == xMax) {
                    tuples.add(xMin + ":" + y);
                } else {
                    tuples.add(Math.round((y - n) / m) + ":" + y);
                }
            }
        }
        return tuples.stream().filter(t -> !t.equals(from)).map(t -> from + "->" + t).collect(Collectors.joining(","));
    }

    private static Map<Square, List<Square>> getExpectedMoves(final Chessboard board, final String moves) {
        System.out.println(moves);
        final Map<Square, List<Square>> expected = new HashMap<>();

        final Matcher matcher = MOVES_PATTERN.matcher(moves);

        while (matcher.find()) {

            final Square from = parse(board, matcher.group("from"));
            final String[] tos = matcher.group("to").split(",\\s?");

            for (final String to : tos) {
                if (!expected.containsKey(from)) {
                    expected.put(from, new ArrayList<>());
                }

                if (to.equals("XXX")) {
                    continue;
                }

                final Square s = parse(board, to);
                expected.compute(from, (t, existing) -> {
                    if (existing == null)
                        return new ArrayList<>();
                    existing.add(s);
                    return existing;
                });
            }
        }

        return expected;
    }

    private static Square parse(final Chessboard board, final String square) {
        final int x = Integer.parseInt(square.substring(0, 1));
        final int y = Integer.parseInt(square.substring(square.length() - 1));

        return board.squares[x][y];
    }
}
