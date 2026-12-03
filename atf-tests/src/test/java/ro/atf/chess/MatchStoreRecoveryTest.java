package ro.atf.chess;

import atf.testkit.AtfComponentTest;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import ro.atf.chess.GameReviewTimeline.Branch;
import ro.atf.chess.GameReviewTimeline.Snapshot;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;

import static org.junit.jupiter.api.Assertions.assertThrows;

@AtfComponentTest
@ExtendWith(ExtentAudit.class)
class MatchStoreRecoveryTest {
    private static final String MATE = "1|f2f3 e7e5 g2g4 d8h4";

    @Test void rejectedLegacyCompletionCanBeRecoveredAfterReopening(Checks check) {
        var disk = new MemoryPreferences();
        disk.data.put("match-checkpoint", MATE);
        disk.data.put("match-checkpoint-2", 7);
        var legacy = Map.copyOf(disk.data);
        var ids = new AtomicInteger();
        disk.rejectCommit = true;
        store(disk, ids).migrateCompletedMatches();
        check.same("The rejected migration leaves the two legacy payloads intact", legacy, disk.data);
        check.same("Only the well-formed legacy checkpoint attempts a transaction", 1, disk.commitAttempts);

        disk.rejectCommit = false;
        var reopened = store(disk, ids);
        reopened.migrateCompletedMatches();
        String id = reopened.archivedId(1);
        var archive = reopened.readArchivedMatch(id);
        check.same("Reopening recovers one finished match with its original checkpoint and outcome",
                List.of(MATE, ChessMatch.Result.BLACK_WINS, 0L),
                List.of(archive.match().checkpoint(), archive.match().result(), archive.finishedAt()));
        check.same("The archive contains just the recovered slot identity", List.of(id),
                reopened.archivedMatches().stream().map(MatchStore.ArchivedMatch::id).toList());
        check.same("No legacy checkpoint in this fixture is playable", List.of(), reopened.savedMatchSlots());
        var recovered = Map.copyOf(disk.data);
        int attempts = disk.commitAttempts;
        store(disk, ids).migrateCompletedMatches();
        check.same("Another restart keeps the recovered bytes and does not commit again", recovered, disk.data);
        check.same("The migration is silent once its ID has been stored", attempts, disk.commitAttempts);
    }

    @Test void rejectedLegacyReviewKeepsItsPayloadAndAttemptMarkerRetryable(Checks check) {
        var disk = new MemoryPreferences();
        var ids = new AtomicInteger();
        var before = store(disk, ids);
        var match = ChessMatch.restore(MATE);
        check.same("A completed game is available for importing analysis", true,
                before.startMatch(1, match, false, false, false));
        String id = before.archivedId(1);
        String digest = GameReviewCodec.checkpointDigest(match);
        String review = GameReviewCodec.encode(match, GameReview.analyzeLine(match, ignored -> { }));
        var position = new Snapshot(3, Branch.HISTORY, 0);
        String oldBookmark = GameReviewBookmark.encode("old-review", match, position, digest);
        var snapshot = Map.copyOf(disk.data);

        disk.rejectCommit = true;
        var failure = assertThrows(IllegalStateException.class,
                () -> before.importLegacyReview("old-review", match, review, oldBookmark, digest));
        check.same("A rejected write exposes the original migration error",
                "The legacy review check could not be saved", failure.getMessage());
        check.same("Failed import stores neither the analysis nor its attempt marker", snapshot, disk.data);

        disk.rejectCommit = false;
        var reopened = store(disk, ids);
        check.same("The reopened store can retry the failed import", true,
                reopened.importLegacyReview("old-review", match, review, oldBookmark, digest));
        var saved = reopened.readReviewRecord(id);
        check.same("Recovery preserves the exact analysis", review, saved.review());
        check.same("Recovery binds the old cursor to the existing archive ID", position,
                GameReviewBookmark.decode(id, match, saved.bookmark(), digest));
        int attempts = disk.commitAttempts;
        check.same("Repeating a committed import returns false", false,
                store(disk, ids).importLegacyReview("old-review", match, review, oldBookmark, digest));
        check.same("An already committed import does not write again", attempts, disk.commitAttempts);
    }

    @Test void malformedArchiveFieldTypesCannotHideAnIndependentFinishedGame(Checks check) {
        var disk = new MemoryPreferences();
        var ids = new AtomicInteger();
        var original = store(disk, ids);
        var match = ChessMatch.restore(MATE);
        original.startMatch(1, match, false, false, false);
        original.startMatch(2, match, true, false, false);
        String healthy = original.archivedId(1);
        String damaged = original.archivedId(2);
        disk.data.put("match-archive-" + damaged + "-finished-at", "wrong type");
        disk.data.put("match-archive-" + healthy + "-review-bookmark", 12);
        int attempts = disk.commitAttempts;

        var reopened = store(disk, ids);
        check.same("A bad archive field cannot hide the independent result", List.of(healthy),
                reopened.archivedMatches().stream().map(MatchStore.ArchivedMatch::id).toList());
        check.same("The healthy archive keeps its exact saved match", MATE,
                reopened.readArchivedMatch(healthy).match().checkpoint());
        check.same("A mistyped cursor on the healthy archive falls back to its default", null,
                reopened.readReviewBookmark(healthy, match));
        check.same("Reading damaged records performs no repair transaction", attempts, disk.commitAttempts);
    }

    @Test void damagedSavedGameOrderStillLetsThePlayerResumeTheExactGame(Checks check) {
        var disk = new MemoryPreferences();
        var ids = new AtomicInteger();
        var match = ChessMatch.restore("3|BLACK|ADVANCED|0|e2e4");
        var original = store(disk, ids);
        check.same("The in-progress game is persisted with an identity", true,
                original.startMatch(7, match, true, false, false));
        String identity = original.archivedId(7);
        disk.data.put("match-creation-7", "unreadable order");
        disk.data.put("match-checkpoint-2", ChessMatch.start().checkpoint());
        disk.data.put("match-checkpoint-6", "unreadable board");
        var before = Map.copyOf(disk.data);
        int attempts = disk.commitAttempts;

        var reopened = store(disk, ids);
        check.same("Saved games uses slot order when creation order is unreadable or absent",
                List.of(7, 2), reopened.savedMatchSlots());
        check.same("Opening the list does not rewrite either damaged key",
                List.of(before, attempts), List.of(disk.data, disk.commitAttempts));
        check.same("The player can select the saved game", true, reopened.selectSaved(7));

        var resumed = store(disk, ids);
        check.same("A new store resumes the same game, position and orientation",
                List.of(7, true, identity, match.checkpoint(), true),
                List.of(resumed.activeMatchSlot(), resumed.resumeMatch(), resumed.archivedId(7),
                        resumed.readMatch().checkpoint(), resumed.matchBlackBelow()));
    }

    private static MatchStore store(MemoryPreferences disk, AtomicInteger ids) {
        return new MatchStore(disk, () -> 1_794_830_400_000L, () -> "archive-" + ids.incrementAndGet());
    }
}
