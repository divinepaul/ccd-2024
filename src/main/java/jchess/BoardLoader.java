package jchess;

import org.jboss.vfs.VirtualFile;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.function.BiFunction;
import java.util.stream.Stream;

/**
 * Board state file reader.
 */
final class BoardLoader {
    private static final int REQUIRED_PARAMETERS = 4;
    private static final int INDEX_A = 0;
    private static final int INDEX_B = 1;
    private static final int INDEX_PIECE_TYPE = 2;
    private static final int INDEX_COLOUR = 3;

    private static final Map<PieceType, BiFunction<Player, Game, Piece>> PIECES = new HashMap<>();

    static {
        PIECES.put(PieceType.PAWN, (p, g) -> new Pawn(p));
        PIECES.put(PieceType.ROOK, (p, g) -> new Rook(p));
        PIECES.put(PieceType.KNIGHT, (p, g) -> new Knight(p));
        PIECES.put(PieceType.BISHOP, (p, g) -> new Bishop(p));
        PIECES.put(PieceType.QUEEN, (p, g) -> new Queen(p));
        PIECES.put(PieceType.KING, (p, g) -> new King(p));
        PIECES.put(PieceType.INFILTRATOR, Infiltrator::new);
    }

    private final Game game;

    BoardLoader(final Game game) throws URISyntaxException {
        this.game = game;
    }

    List<PieceState> load(final String path) {
        try (final Stream<String> stream = readResource(path)) {
            return parseLines(stream);
        } catch (final IOException e) {
            e.printStackTrace();
        }

        return List.of();
    }

    private List<PieceState> parseLines(final Stream<String> stream) {
        return stream.map(line -> line.split(","))
                .filter(arr -> arr.length == BoardLoader.REQUIRED_PARAMETERS)
                .map(this::parseLine)
                .flatMap(Optional::stream)
                .toList();
    }

    private Optional<PieceState> parseLine(final String[] line) {
        final Optional<Piece> piece = parsePiece(line[INDEX_PIECE_TYPE], line[INDEX_COLOUR]);
        if (piece.isEmpty()) {
            return Optional.empty();
        }

        final OptionalInt a = parsePosition(line[INDEX_A]);
        if (a.isEmpty()) {
            return Optional.empty();
        }

        final OptionalInt b = parsePosition(line[INDEX_B]);
        if (b.isEmpty()) {
            return Optional.empty();
        }

        return Optional.of(new PieceState(a.getAsInt(), b.getAsInt(), piece.get()));
    }

    private static OptionalInt parsePosition(final String position) {
        try {
            return OptionalInt.of(Integer.parseInt(position));
        } catch (final NumberFormatException e) {
            return OptionalInt.empty();
        }
    }

    private Optional<Piece> parsePiece(final String pieceType, final String colour) {
        final Optional<Player> player = parsePlayer(colour);
        final Optional<PieceType> type = PieceType.fromString(pieceType);
        if (player.isEmpty() || type.isEmpty()) {
            return Optional.empty();
        }

        if (PIECES.containsKey(type.get())) {
            return Optional.of(PIECES.get(type.get()).apply(player.get(), this.game));
        }

        return Optional.empty();
    }

    private Optional<Player> parsePlayer(final String colour) {
        for (final Color c : Color.values()) {
            if (c.name().toLowerCase().equals(colour)) {
                return Optional.of(this.game.getSettings().getPlayer(c));
            }
        }
        return Optional.empty();
    }

    private static Stream<String> readResource(final String resource) throws IOException {
        final URL url = Thread.currentThread().getContextClassLoader().getResource(resource);
        if (url == null) {
            throw new IOException(resource + " not found");
        }
        final URLConnection connection = url.openConnection();
        final Path path = (connection.getContent() instanceof VirtualFile) ? getDeployedPath(url) : getLocalPath(url);

        return Files.lines(path);
    }

    private static Path getDeployedPath(final URL url) throws IOException {
        final URLConnection connection = url.openConnection();
        final VirtualFile vFile = (VirtualFile) connection.getContent();
        final File file = vFile.getPhysicalFile();

        return file.toPath();
    }

    private static Path getLocalPath(final URL url) throws IOException {
        try {
            return Path.of(url.toURI());
        } catch (final URISyntaxException e) {
            throw new IOException(e);
        }
    }
}

record PieceState(int a, int b, Piece piece) {
}
