package ro.atf.chess.match;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.IntUnaryOperator;
import ro.atf.chess.position.ChessPosition.Side;

/** Settings resolved once before a match starts and retained in its checkpoint. */
public record MatchSetup(Side humanSide, Level level, boolean analysisEnabled, String opponentName,
                         OpponentEngine opponentEngine) {
    public MatchSetup {
        Objects.requireNonNull(humanSide);
        Objects.requireNonNull(level);
        Objects.requireNonNull(opponentName);
        Objects.requireNonNull(opponentEngine);
        if (!opponentName.matches("[A-Za-z][A-Za-z'-]{0,23}")) {
            throw new IllegalArgumentException("Invalid opponent name");
        }
    }

    public MatchSetup(Side humanSide, Level level, boolean analysisEnabled, String opponentName) {
        this(humanSide, level, analysisEnabled, opponentName, OpponentEngine.NATIVE);
    }

    public MatchSetup(Side humanSide, Level level, boolean analysisEnabled) {
        this(humanSide, level, analysisEnabled, MatchOpponentName.forLevel(level), OpponentEngine.NATIVE);
    }

    public static MatchSetup randomized(Side humanSide, Level level, boolean analysisEnabled, IntUnaryOperator draw) {
        return randomized(humanSide, level, analysisEnabled, draw, List.of());
    }

    public static MatchSetup randomized(Side humanSide, Level level, boolean analysisEnabled, IntUnaryOperator draw,
                                        Collection<String> usedNames) {
        return randomized(humanSide, level, analysisEnabled, draw, usedNames, OpponentEngine.NATIVE);
    }

    public static MatchSetup randomized(Side humanSide, Level level, boolean analysisEnabled, IntUnaryOperator draw,
                                        Collection<String> usedNames, OpponentEngine engine) {
        return new MatchSetup(humanSide, level, analysisEnabled, MatchOpponentName.random(draw, usedNames), engine);
    }

    public MatchSetup withAnalysis(boolean enabled) {
        return new MatchSetup(humanSide, level, enabled, opponentName, opponentEngine);
    }

    public enum ColorChoice {
        WHITE, BLACK, RANDOM;

        public Side resolve(BooleanSupplier randomBlack) {
            return switch (this) {
                case WHITE -> Side.WHITE;
                case BLACK -> Side.BLACK;
                case RANDOM -> randomBlack.getAsBoolean() ? Side.BLACK : Side.WHITE;
            };
        }
    }

    public enum Level {
        BASIC, ADVANCED, HARD
    }

    /** Selects the opponent implementation independently from the learning difficulty. */
    public enum OpponentEngine {
        NATIVE, STOCKFISH_LITE
    }
}
