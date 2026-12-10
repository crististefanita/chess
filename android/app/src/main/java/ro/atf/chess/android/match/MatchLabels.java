package ro.atf.chess.android.match;

import ro.atf.chess.android.R;
import android.content.Context;
import ro.atf.chess.match.MatchSetup;

public final class MatchLabels {
    private MatchLabels() { }

    public static String botName(Context context, MatchSetup setup) {
        return botName(context, setup.opponentName(), setup.level(), setup.opponentEngine());
    }

    public static String botName(Context context, String opponentName, MatchSetup.Level level, MatchSetup.OpponentEngine engine) {
        if (engine == MatchSetup.OpponentEngine.STOCKFISH_LITE) return context.getString(R.string.match_stockfish_lite);
        int label = switch (level) {
            case BASIC -> R.string.match_basic;
            case ADVANCED -> R.string.match_advanced;
            case HARD -> R.string.match_hard;
        };
        return context.getString(R.string.match_bot_label, opponentName, context.getString(label));
    }
}
