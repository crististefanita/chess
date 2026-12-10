package ro.atf.chess.puzzle.study;

import ro.atf.chess.engine.hard.learning.LearningGameAudit;
import ro.atf.chess.engine.tactics.pawn.PawnBlockadePolicy;
import ro.atf.chess.engine.tactics.queen.QueenReplyPolicy;
import ro.atf.chess.match.ChessMatch;
import com.fasterxml.jackson.databind.JsonNode;

/** Current publications must identify every active selective model; old receipts are never relabeled. */
public final class NativeModelAudit {
    private NativeModelAudit() { }

    public static void validate(JsonNode identity) {
        require(identity,"queenReplyPolicy",QueenReplyPolicy.CURRENT);
        require(identity,"pawnBlockadePolicy",PawnBlockadePolicy.CURRENT);
    }

    public static void validateClock(JsonNode row,ChessMatch game) {
        if(!row.path("nativeQuietPlies").isInt()||row.path("nativeQuietPlies").asInt()!=game.searchQuietPlies())
            throw new IllegalArgumentException("Missing or foreign actual native quiet counter");
    }

    private static void require(JsonNode identity,String name,Object expected) {
        if(!LearningGameAudit.mapper().valueToTree(expected).equals(identity.path(name)))
            throw new IllegalArgumentException("Missing or foreign native model: "+name);
    }
}
