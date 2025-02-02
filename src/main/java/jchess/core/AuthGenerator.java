package jchess.core;

import java.util.Random;

public final class AuthGenerator {
    private static final Random RANDOM = new Random();

    private static final int UPPER_LETTER_START = 65;
    private static final int LOWER_LETTER_START = 97;
    private static final int NUMBER_START = 48;

    private static final int AUTH_LEN = 32;
    private static final int ALPHABET_LEN = 26;
    private static final int NUM_LEN = 10;

    private AuthGenerator() {
        // nothing to do
    }

    public static String generate() {
        final StringBuilder sb = new StringBuilder();

        for (int i = 0; i < AUTH_LEN; i++) {
            sb.append(getRandomCharacter());
        }

        return sb.toString();
    }

    private static char getRandomCharacter() {
        return switch (RANDOM.nextInt(3)) {
            case 0 -> (char) (LOWER_LETTER_START + RANDOM.nextInt(ALPHABET_LEN));
            case 1 -> (char) (UPPER_LETTER_START + RANDOM.nextInt(ALPHABET_LEN));
            default -> (char) (NUMBER_START + RANDOM.nextInt(NUM_LEN));
        };
    }
}
