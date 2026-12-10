package ro.atf.chess.android.evidence.replay;

import ro.atf.chess.engine.hard.learning.HardLearningWitnesses;
import ro.atf.chess.engine.hard.learning.LearningGameAudit;
import ro.atf.chess.engine.stockfish.StockfishStudyAudit;
import ro.atf.chess.position.ChessPosition;
import com.fasterxml.jackson.databind.JsonNode;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Cold Stockfish phases bind a new Alekhine choice to the retained game history. */
public final class NativeOpeningReceipt {
    private static final String CASE = "alekhine-hard-black";

    private NativeOpeningReceipt() { }

    public static Horizon alekhine(HardLearningWitnesses.Witness witness, int depth) {
        if (!CASE.equals(witness.id())) return null;
        return match(witness, depth, Evidence.DATA);
    }

    public static Horizon match(HardLearningWitnesses.Witness witness, int depth, JsonNode evidence) {
        var forced = new ArrayList<JsonNode>();
        JsonNode free = null;
        var history = witness.history().stream().map(ChessPosition.Move::uci).toList();
        if (!witness.id().equals(evidence.path("case").asText())) {
            throw new IllegalArgumentException("The oracle receipt belongs to a different case");
        }
        if (!witness.input().path("teacherIdentity").path("binarySha256")
                .equals(evidence.path("identity").path("binarySha256"))) {
            throw new IllegalArgumentException("The oracle receipt belongs to a different Stockfish binary");
        }
        for (var phase : evidence.path("receipts")) {
            var query = phase.path("query");
            if (query.path("depth").asInt() != depth) continue;
            var recorded = new ArrayList<String>();
            query.path("history").forEach(move -> recorded.add(move.asText()));
            if (!history.equals(recorded) || !witness.input().path("fen").equals(phase.path("fen"))) {
                throw new IllegalArgumentException("The oracle receipt belongs to a different position");
            }
            StockfishStudyAudit.validate(query, evidence.path("identity"), phase);
            if (query.path("root").isNull()) {
                if (free != null) throw new IllegalArgumentException("Repeated free oracle phase");
                free = phase;
            } else {
                forced.add(phase);
            }
        }
        if (free == null || forced.size() != 3 || forced.stream().map(phase -> phase.path("query").path("root").asText())
                .distinct().count() != 3) {
            throw new IllegalArgumentException("Incomplete Alekhine oracle comparison");
        }
        return new Horizon(free, List.copyOf(forced));
    }

    public record Horizon(JsonNode free, List<JsonNode> forced) {
        public Double loss(String move) {
            return forced.stream().filter(phase -> phase.path("query").path("root").asText().equals(move))
                    .map(phase -> StockfishStudyAudit.loss(free, phase)).findFirst().orElse(null);
        }
    }

    private static final class Evidence {
        static final JsonNode DATA = read();

        private static JsonNode read() {
            try (var stream = NativeOpeningReceipt.class.getResourceAsStream("/native-hard-alekhine-oracle.yaml")) {
                return LearningGameAudit.mapper().readTree(Objects.requireNonNull(stream));
            } catch (IOException error) {
                throw new UncheckedIOException(error);
            }
        }
    }
}
