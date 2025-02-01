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
import java.util.function.Function;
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

    private static final Map<String, Function<Player, Piece>> PIECES = new HashMap<>();

    static {
        PIECES.put("PAWN", Pawn::new);
        PIECES.put("ROOK", Rook::new);
        PIECES.put("KNIGHT", Knight::new);
        PIECES.put("BISHOP", Bishop::new);
        PIECES.put("QUEEN", Queen::new);
        PIECES.put("KING", King::new);
    }

    private final Settings settings;

    BoardLoader(final Settings settings) throws URISyntaxException {
        this.settings = settings;
    }

    List<PieceState> load(final String path) {
        final List<PieceState> pieces = new ArrayList<>();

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
        if (player.isEmpty()) {
            return Optional.empty();
        }

        if (PIECES.containsKey(pieceType)) {
            return Optional.of(PIECES.get(pieceType).apply(player.get()));
        }

        return Optional.empty();
    }

    private Optional<Player> parsePlayer(final String colour) {
        for (final Color c : Color.values()) {
            if (c.name().toLowerCase().equals(colour)) {
                return Optional.of(this.settings.getPlayer(c));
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
