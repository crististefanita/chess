package ro.atf.chess.web.stockfish;

import ro.atf.chess.match.ChessMatch;
import ro.atf.chess.position.ChessPosition;
import ro.atf.chess.review.GameReview;
import ro.atf.chess.review.GameReviewCodec;
import ro.atf.chess.testsupport.ProjectRoot;
import static ro.atf.chess.web.evidence.WebEvidencePublication.same;

import atf.reporting.contract.AtfAssertion;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import ro.atf.chess.engine.stockfish.ExternalEngineAnalysis.Batch;
import ro.atf.chess.engine.stockfish.ExternalEngineAnalysis.Line;
import ro.atf.chess.engine.stockfish.ExternalEngineAnalysis.Review;
import ro.atf.chess.engine.stockfish.ExternalEngineAnalysis.ReviewedTurn;

/** Recalculates from a canonical checkpoint using the exact Web bundle, then compares on the JVM. */
public record WebStockfishReviewReference(Map<Request, GameReview> reviews) {
    public record Request(String checkpoint, boolean rated) { }

    public void verify(String label, ChessMatch match, boolean rated, GameReview browser, List<AtfAssertion> checks) {
        var browserEvidence = browser == null ? null : browser.external();
        checks.add(same(label + " uses completed Stockfish review evidence for the requested rating mode",
                List.of(true, rated), browserEvidence == null ? List.of(false) : List.of(true, browserEvidence.rated())));
        if (browserEvidence == null) return;

        var expected = withoutElapsedTime(reviews.get(new Request(match.checkpoint(), rated)));
        var observed = withoutElapsedTime(browser);
        checks.add(same(label + " review matches the JVM-decoded Stockfish reference", true, expected.equals(observed)));
        if (expected.turns().size() != observed.turns().size()) return;
        for (int i = 0; i < expected.turns().size(); i++) {
            var reference = expected.turns().get(i);
            var actual = observed.turns().get(i);
            String ply = label + " ply " + (i + 1);
            checks.add(same(ply + " grade, scores, depth and lines", describe(reference), describe(actual)));
            var referenceEvidence = expected.external().turns().get(i);
            var actualEvidence = observed.external().turns().get(i);
            checks.add(same(ply + " free Stockfish batch", referenceEvidence.free().json(), actualEvidence.free().json()));
            checks.add(same(ply + " played Stockfish batch", referenceEvidence.played().json(), actualEvidence.played().json()));
        }
    }

    public static WebStockfishReviewReference recalculate(Path bundle, Path evidence, Request... requests) throws IOException {
        Path root = ProjectRoot.locate();
        Path output = Files.createTempDirectory(evidence, "stockfish-reference-");
        Path stdout = output.resolve("reviews.json");
        Path stderr = output.resolve("node.log");
        var command = new ArrayList<>(List.of(System.getProperty("chess.web.node", "node"),
                root.resolve("web/tests/publication/stockfish-review-reference.mjs").toString(),
                bundle.toString()));
        for (var request : requests) {
            command.add(request.checkpoint());
            command.add(Boolean.toString(request.rated()));
        }
        var process = new ProcessBuilder(command)
                .redirectOutput(stdout.toFile()).redirectError(stderr.toFile()).start();
        try {
            if (!process.waitFor(180, TimeUnit.SECONDS)) throw new IOException("Stockfish reference timed out. See " + stderr);
            if (process.exitValue() != 0) throw new IOException("Stockfish reference exited " + process.exitValue() + ". See " + stderr);
            var result = new ObjectMapper().readTree(stdout.toFile());
            if (result == null || !result.isArray() || result.size() != requests.length) throw new IOException("Incomplete Stockfish reference report");
            var reviews = new LinkedHashMap<Request, GameReview>();
            for (int i = 0; i < requests.length; i++) {
                var request = requests[i];
                var row = result.get(i);
                if (!request.checkpoint().equals(row.path("checkpoint").asText())) throw new IOException("Wrong Stockfish reference checkpoint");
                var match = ChessMatch.restore(request.checkpoint());
                var reference = GameReviewCodec.decodeLine(match, row.path("review").asText(), GameReviewCodec.checkpointDigest(match));
                if (reference.external() == null || reference.external().rated() != request.rated()) throw new IOException("Wrong Stockfish reference mode");
                reviews.put(request, reference);
            }
            return new WebStockfishReviewReference(Map.copyOf(reviews));
        } catch (IllegalArgumentException invalid) {
            throw new IOException("Stockfish reference produced an invalid review. See " + stdout, invalid);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IOException("Interrupted while recalculating the Stockfish reference", interrupted);
        } finally {
            if (process.isAlive()) {
                process.descendants().forEach(ProcessHandle::destroyForcibly);
                process.destroyForcibly();
            }
        }
    }

    static GameReview withoutElapsedTime(GameReview review) {
        Review evidence = review.external();
        // Elapsed time is host telemetry. Keep node counts, selected depth, every score and every PV.
        var comparable = new Review(evidence.contextKey(), evidence.turns().stream().map(turn -> new ReviewedTurn(turn.ply(),
                withoutElapsedTime(turn.free()), withoutElapsedTime(turn.played()))).toList(), evidence.rated());
        return new GameReview(review.turns(), review.opening(), review.bookPlies(), review.initialWhitePoints(),
                review.white(), review.black(), comparable);
    }

    private static Batch withoutElapsedTime(Batch batch) {
        return new Batch(batch.context(), batch.provider(), batch.depth(), batch.lines().stream().map(line ->
                new Line(line.rank(), line.depth(), line.cp(), line.mate(), line.wdl(), line.pv(),
                        line.nodes(), line.seldepth(), null)).toList());
    }

    private static String describe(GameReview.Turn turn) {
        var played = turn.playedLine().stream().map(ChessPosition.Move::uci).toList();
        var best = turn.bestLine().stream().map(ChessPosition.Move::uci).toList();
        return turn.played().uci() + " " + turn.grade() + " · played " + turn.playedPoints() + " · best " + turn.bestPoints()
                + " · depth " + turn.depth() + " · played " + played + " · best " + best;
    }
}
