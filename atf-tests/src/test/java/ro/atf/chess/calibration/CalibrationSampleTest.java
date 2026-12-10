package ro.atf.chess.calibration;

import ro.atf.chess.audit.Checks;
import ro.atf.chess.match.ChessMatch;
import ro.atf.chess.position.ChessPosition;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.calibration.CalibrationGameReplay;
import ro.atf.chess.puzzle.QuestCatalog;
import ro.atf.chess.calibration.rating.AiProfileRating;
import atf.testkit.AtfComponentTest;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.zip.ZipInputStream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

/** Replays an archived diagnostic sample with no engine binary or external study directory. */
@AtfComponentTest
@ExtendWith(ExtentAudit.class)
class CalibrationSampleTest {
    private static final String FIXTURE = "/calibration/diagnostic-replay.zip";
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final List<String> PROFILES = List.of("BASIC", "ADVANCED", "HARD", "STOCKFISH_LITE");
    @TempDir Path evidence;

    @BeforeEach void unpackOriginalObservations() throws IOException {
        try (var archive = new ZipInputStream(Objects.requireNonNull(getClass().getResourceAsStream(FIXTURE), FIXTURE))) {
            for (var entry = archive.getNextEntry(); entry != null; entry = archive.getNextEntry()) {
                Path target = evidence.resolve(entry.getName()).normalize();
                if (!target.startsWith(evidence) || entry.isDirectory()) throw new IOException("Invalid entry " + entry.getName());
                Files.createDirectories(target.getParent());
                Files.copy(archive, target);
            }
        }
    }

    @Test void replaysPairedGamesWithTheirOwnAnchorAndCountsUnfinishedSeparately(Checks check) throws Exception {
        var manifest = read("diagnostic.json");
        var plan = read("league-plan.json");
        check.same("The sample identifies its actual game producer", manifest.path("source"), plan.path("source"));
        check.same("The recorded plan names all four profiles", JSON.valueToTree(PROFILES), plan.path("profiles"));
        for (String profile : PROFILES) {
            boolean lite = profile.equals("STOCKFISH_LITE");
            int families = lite ? 1 : 2;
            check.same(profile + " follows the declared diagnostic selection", families,
                    manifest.path("familyCounts").path(profile).asInt());
            var games = new ArrayList<AiProfileRating.Game>();
            for (int index = 0; index < families; index++) {
                var start = plan.path("starts").get(index);
                String family = start.path("id").asText();
                for (var side : ChessPosition.Side.values()) {
                    String gameId = profile + "-" + family + "-" + side;
                    Path original = evidence.resolve("games").resolve(gameId);
                    var result = CalibrationGameReplay.verify(original, plan.path("runId").asText());
                    check.same("Replayed full history for " + gameId, true, result.path("replayVerified").asBoolean());
                    check.same("Original game ID", gameId, result.path("id").asText());
                    try (var ledger = Files.newBufferedReader(original.resolve("steps.jsonl"))) {
                        var first = JSON.readTree(ledger.readLine());
                        var startPosition = ChessMatch.restore(first.path("before").asText());
                        check.same(gameId + " begins with the planned opening", start.path("moves").asText(),
                                history(startPosition.moveHistory()));
                    }
                    games.add(new AiProfileRating.Game(gameId, family, family, side.name(), result.path("scoreTwice").asInt()));
                }
            }
            var verdict = manifest.path("gameOutcomes").path(profile);
            int anchor = plan.path(lite ? "anchorEloLite" : "anchorEloNative").asInt();
            if (lite) {
                check.same("Lite's paired result stays with its own configured anchor", 2600, anchor);
                check.same("Lite wins reappear from raw outcomes", verdict.path("wins").asLong(),
                        games.stream().filter(game -> game.scoreTwice() == 2).count());
                check.rejects("One opening family is insufficient for a rating interval", IllegalArgumentException.class,
                        () -> AiProfileRating.summarize(games, anchor, 20_000, 41_273));
            } else {
                var summary = AiProfileRating.summarize(games, anchor, 20_000, 41_273);
                check.same(profile + " results reconstruct from the original observations", verdict,
                        JSON.valueToTree(Map.of("wins", summary.wins(), "draws", summary.draws(),
                                "losses", summary.losses(), "unfinished", summary.unfinished())));
                check.evidence(profile + " small-sample anchor-relative estimate", JSON.writeValueAsString(summary));
            }
        }
    }

    @Test void replaysSelectedPuzzleStartsAndAuthoredRoutes(Checks check) throws Exception {
        var manifest = read("diagnostic.json");
        var plan = read("puzzle-plan.json");
        check.same("The sample identifies its actual puzzle producer", manifest.path("source"), plan.path("source"));
        var chapters = Map.of("mate-in-one", QuestCatalog.load(), "mate-in-two", QuestCatalog.loadMateInTwo());
        for (String profile : PROFILES) {
            byte[] raw = Files.readAllBytes(evidence.resolve("puzzles").resolve(profile + ".jsonl"));
            check.same(profile + " sampled ledger digest", manifest.path("puzzleLedgerSha256").path(profile).asText(),
                    HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(raw)));
            var rows = new String(raw, StandardCharsets.UTF_8).lines().iterator();
            int first = 0;
            int complete = 0;
            int attempts = 0;
            for (var selected : manifest.path("puzzleCases")) {
                String chapter = selected.path("chapter").asText();
                String id = selected.path("id").asText();
                var quest = chapters.get(chapter).stream().filter(candidate -> candidate.id().equals(id)).findFirst().orElseThrow();
                var game = ChessMatch.fromPosition(quest.position());
                boolean accepted = false;
                for (int stage = 0; stage < quest.playerMoves(); stage++) {
                    var row = JSON.readTree(rows.next());
                    String label = profile + " " + id + " stage " + stage;
                    check.same(label + " uses its declared phase", List.of(plan.path("runId").asText(), profile, chapter, id),
                            List.of(row.path("runId").asText(), row.path("profile").asText(), row.path("chapter").asText(), row.path("id").asText()));
                    check.same(label + " uses the actual position and prefix", List.of(quest.fen(), history(game.moveHistory())),
                            List.of(row.path("fen").asText(), row.path("prefix").asText()));
                    check.same(label + " has the expected stage index", stage, row.path("stage").asInt(-1));
                    var move = ChessPosition.Move.fromUci(row.path("move").asText());
                    check.same(label + " records a legal move", true, game.position().legalMoves().contains(move));
                    var verdict = quest.assess(move, stage);
                    accepted = verdict.continues() || verdict.solved();
                    check.same(label + " recomputes the original verdict", accepted, row.path("accepted").asBoolean());
                    check.same(label + " retains the authored key", quest.playerMove(stage).uci(), row.path("keyReadAfterSearch").asText());
                    attempts++;
                    if (!accepted) break;
                    if (stage == 0) first++;
                    if (stage + 1 < quest.playerMoves()) game = game.play(quest.playerMove(stage)).play(quest.defenseAfter(stage));
                }
                if (accepted) complete++;
            }
            check.same(profile + " sampled first moves and full routes", manifest.path("puzzleOutcomes").path(profile),
                    JSON.valueToTree(Map.of("first", first, "complete", complete, "attempts", attempts)));
            check.same(profile + " has no extra sampled observations", false, rows.hasNext());
        }
    }

    private static String history(List<ChessPosition.Move> moves) {
        return moves.stream().map(ChessPosition.Move::uci).collect(Collectors.joining(" "));
    }

    private JsonNode read(String relative) throws IOException {
        return JSON.readTree(Files.readAllBytes(evidence.resolve(relative)));
    }
}
