package ro.atf.chess.match.presentation;

import ro.atf.chess.match.ChessMatch;
import ro.atf.chess.match.MatchSetup;
import ro.atf.chess.match.storage.MatchStore;
import ro.atf.chess.position.ChessPosition.Side;

/** The information a game list needs before applying its language and layout. */
public record MatchListEntry(int slot, MatchSetup.Level opponent, String opponentName,
                             MatchSetup.OpponentEngine opponentEngine, int moves, Status status,
                             boolean reviewed, long timestamp) {
    public MatchListEntry(int slot, MatchSetup.Level opponent, String opponentName, int moves, Status status,
                          boolean reviewed, long timestamp) {
        this(slot, opponent, opponentName, MatchSetup.OpponentEngine.NATIVE, moves, status, reviewed, timestamp);
    }
    public enum Status { IN_PROGRESS, WON, LOST, DRAW }

    public static MatchListEntry saved(int slot, ChessMatch match, long startedAt) {
        if (match.result() != ChessMatch.Result.IN_PROGRESS) throw new IllegalArgumentException("A saved list entry requires an active game");
        return new MatchListEntry(slot, match.setup().level(), match.setup().opponentName(), match.setup().opponentEngine(), match.ply(),
                Status.IN_PROGRESS, false, startedAt);
    }

    public static MatchListEntry finished(MatchStore.ArchivedMatch entry) {
        var match = entry.match();
        var side = match.setup().humanSide();
        var status = switch (match.result()) {
            case WHITE_WINS -> side == Side.WHITE ? Status.WON : Status.LOST;
            case BLACK_WINS -> side == Side.BLACK ? Status.WON : Status.LOST;
            case STALEMATE, MATERIAL_DRAW, REPETITION_DRAW, MOVE_COUNT_DRAW, AGREED_DRAW -> Status.DRAW;
            case IN_PROGRESS -> throw new IllegalArgumentException("A finished list entry requires a result");
        };
        return new MatchListEntry(0, match.setup().level(), match.setup().opponentName(), match.setup().opponentEngine(), match.ply(), status,
                entry.reviewed(), entry.finishedAt());
    }

    public boolean hasTimestamp() { return timestamp != 0; }
}
