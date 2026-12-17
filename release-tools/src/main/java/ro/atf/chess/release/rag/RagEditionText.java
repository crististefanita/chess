package ro.atf.chess.release.rag;

import java.util.List;

/** Edition text for RAG. Paths and executable identifiers belong to the shared catalog. */
final class RagEditionText {
    static final String REQUIRE_ARGS = "Usage: ";
    static final String WRITE_ERROR = "Cannot write RAG UTF-8 output";
    static final String MISSING_ANCHOR = "Missing citation anchor: ";
    static final String MISSING_WORKFLOW = "Missing release workflow anchor";
    static final String ADVISORY = "Qualification and publication are NOT_RUN by this command.";
    static final String DOC_PAIR = "main EN / main_RO RO. See %s (Bilingual Documentation / Documentație bilingvă).";
    static final String PAIR_COMMAND = "  Run %s on the paired candidates, then review translated meaning.";
    static final String NO_MATCH = "Review the changed paths with the release owner.";
    static final String VERIFY = "Verify";

    private RagEditionText() { }

    record Wording(String heading, String template, String alternateHeading) {
        Wording(String heading, String template) {
            this(heading, template, null);
        }

        String headingIn(List<String> lines) {
            return lines.contains(heading) || alternateHeading == null ? heading : alternateHeading;
        }
    }

    static Wording wording(RagRouteCatalog.Topic topic) {
        return switch (topic) {
            case HARD_PRIORITIES -> new Wording(
                    "## Current priorities",
                    "{}: current runtime selector, active strength priority and independent coaching owner",
                    "## Priorități curente");
            case HARD_COMPONENTS -> new Wording(
                    "## Components before large campaigns",
                    "{}, {}, {}; Basic/Advanced move, depth and work parity; excluded-family transfer",
                    "## Componente înaintea campaniilor mari");
            case HARD_ELO -> new Wording(
                    "## Paired games and Elo",
                    "{}, {}, {}; paired 95% interval, unfinished sensitivity and p95; Delta Elo {} until actual games",
                    "## Partide pereche și Elo");
            case MAVEN_REPOSITORY -> new Wording(
                    "## Build and commands",
                    "{} and isolated Maven initialization with an active cache reader");
            case NODE_RECEIPTS -> new Wording(
                    "## Public audit API",
                    "{} for the original TAP envelope, {} and {} for runner receipts");
            case RAG_CLI -> new Wording(
                    "## Build and commands",
                    "{}: separate JVM and PowerShell Unicode output, stderr and malformed-input negatives");
            case RAG_EVIDENCE -> new Wording(
                    "## Advisory evidence",
                    "{}, {}, {}, {}, {} and {}");
            case PAIRED_CONTENT -> new Wording(
                    "## Advisory evidence",
                    "{} and {}: content negatives and immutable Git pair");
            case PAGES_DEPLOY -> new Wording(
                    "## Publishing the link",
                    "{}: exact upload and safe failure, timeout and cancellation details");
            case RAG_CATALOG -> new Wording(
                    "## Hard and RAG authority",
                    "{}, {} and {}");
            case CHROME -> new Wording(
                    "## Shared screen chrome",
                    "{}, {} and {}");
            case GEOMETRY -> new Wording(
                    "### Shared board geometry",
                    "{}, {}, {}, {}; Android and MCP compact RO/EN at 130%");
            case WEB_MENUS -> new Wording(
                    "### Menu and hint parity",
                    "{}, {} and MCP compact RO/EN at 130%");
            case WEB_TEST_PACKAGES -> new Wording(
                    "### Functional packages",
                    "{} checks ownership and executable Node paths");
            case WEB_STOCKFISH -> new Wording(
                    "## Verification",
                    "{}, {} with the pinned WASM, and a separate Browser MCP rendered check");
            case NATIVE_STOCKFISH -> new Wording(
                    "### Native UCI bursts near mate",
                    "{}, {}, {} and signed native review via {}");
            case HINT_PRESENTATION -> new Wording(
                    "### Menu and hint parity",
                    "{}, {}, {} and Android compact RO/EN at 130%");
            case ENGINE -> new Wording(
                    "## Engine and projection",
                    "{} and {}");
            case AI -> new Wording(
                    "### Checks for every change",
                    "{}, {} and {}: Stockfish and the offline league");
            case ADAPTIVE -> new Wording(
                    "### Adaptive Hard budget",
                    "{}, {}, {} and {}");
            case MATCH_HINTS -> new Wording(
                    "## Game and History",
                    "{}, {}, {}, {} and {}");
            case DECLARED_PUZZLES -> new Wording(
                    "### Solving puzzles with a declared objective",
                    "{} and {}");
            case TACTICAL_HOLDOUT -> new Wording(
                    "## Tactical Training and verification set",
                    "{}, {} and {}");
            case MATCH_HISTORY -> new Wording(
                    "## Game and History",
                    "{} and {}");
            case MATE_THREE -> new Wording(
                    "## Mate in three moves",
                    "{} and {}");
            case MATE_TWO -> new Wording(
                    "## Mate in two moves",
                    "{} and {}");
            case PUZZLE_CHAPTERS -> new Wording(
                    "## Configuring the chapters",
                    "{} and {}");
            case TRAINING -> new Wording(
                    "## Tactical Training and verification set",
                    "{} and {}");
            case INTERMEDIATE -> new Wording(
                    "## Intermediate Move",
                    "{} and {}");
            case PUZZLE_CATALOG -> new Wording(
                    "## Tactical Training and verification set",
                    "{} for catalog integrity, {} for early captures and {} for forced payoffs");
            case TACTIC_SCORING -> new Wording(
                    "## Tactics and scoring",
                    "{} and {}");
            case TACTIC_REWARDS -> new Wording(
                    "## Tactics and scoring",
                    "{} and {}");
            case PAWN_RACE_EVIDENCE -> new Wording(
                    "## Corrected behavior",
                    "{} verifies the authored payoff and {} verifies the final position");
            case HINT_AUDIT -> new Wording(
                    "## Independent quality checks",
                    "the recommendation in CI with {}. Run {} separately to collect real engine evidence");
            case PUZZLE_PROGRESS -> new Wording(
                    "## Puzzle progress",
                    "{}, {} and {} after restart");
            case ANDROID -> new Wording(
                    "## Android Sanity",
                    "{}");
            case GAME_REVIEW -> new Wording(
                    "## Game and History",
                    "{}, {}, {}, {}, {}, {} and {}");
            case ANALYSIS_REPLAY -> new Wording(
                    "## Analysis Board",
                    "{}, {} and {}");
            case COMPACT_REPLAY -> new Wording(
                    "## Shared replay on a compact screen",
                    "{} and {}");
            case MATCH_ARCHIVE -> new Wording(
                    "## Game and History",
                    "{}, {}, {}, {}, {}, {}, {} and {}");
            case MANUAL_ANALYSIS -> new Wording(
                    "## Analysis Board",
                    "{}, {} and {}");
            case AI_LEAGUE -> new Wording(
                    "### Offline league",
                    "{} verifies paired games and reports unfinished outcomes separately");
            case AI_ANCHOR -> new Wording(
                    "#### External anchor results",
                    "{} and {}");
            case TALKBACK -> new Wording(
                    "## TalkBack probe",
                    "{}, {} and the TalkBack probe");
            case OPENINGS -> new Wording(
                    "## Openings",
                    "{} and {}");
            case WEB_OPENINGS -> new Wording(
                    "## Opening flow evidence",
                    "{}");
            case WEB_ANALYSIS -> new Wording(
                    "### Web Study",
                    "{} for the JVM adapter and {} for the compiled worker");
            case MATCH_COVERAGE -> new Wording(
                    "## Persistence coverage",
                    "{} checks the profile contract and {} measures the selected JVM cohort");
            case TEST_CHANGE_REVIEW -> new Wording(
                    "## Test changes against a Git baseline",
                    "{} with the explicit Git baseline and {}");
            case PROMOTION_SCOPE -> new Wording(
                    "## Scope policy",
                    "{}: reviewed diff, missing scopes, foreign phases and no-UI control");
            case PROMOTION_REQUEST -> new Wording(
                    "## Receipt contract",
                    "{}: strict request schema and original receipts");
            case PROMOTION_RECEIPTS -> new Wording(
                    "## Receipt contract",
                    "{}: raw assertions, original captures and rendered Extent");
            case PROMOTION_QUALIFICATION -> new Wording(
                    "## Commands",
                    "{} and {} with reviewed source");
            case PROMOTION_DOWNLOAD -> new Wording(
                    "## Commands",
                    "{}: promotion admission before authenticated download");
            case JVM_SUITES -> new Wording(
                    "## JVM suites",
                    "{} and {}");
            case APK_EXCEPTION_DOCS -> new Wording(
                    "## Strict Exception for Installing the Exact APK",
                    "{} and {}");
            case APK_EXCEPTION_NEGATIVES -> new Wording(
                    "## Strict Exception for Installing the Exact APK",
                    "{} with negative cases for commit, hash, authorization, and Extent");
            case APK_EXCEPTION_RELEASE -> new Wording(
                    "## Strict Exception for Installing the Exact APK",
                    "{} and {}");
            case EXTENT -> new Wording(
                    "## Extent Reporting",
                    "{}");
            case AUDIT_API -> new Wording(
                    "## Public audit API",
                    "{}, {} and {}",
                    "## API-ul public de audit");
            case RELEASE_WORKFLOW -> new Wording(
                    "## Qualification and Publication",
                    "{}, {} and {}");
            case DOCUMENTATION_INDEX -> new Wording(
                    "## Documentation Checks",
                    "{} and {}");
            case DOCUMENTATION_RULES -> new Wording(
                    "## Documentation Checks",
                    "{}, {}, {} and {}",
                    "## Verificarea documentației");
            case SOURCE_BOUNDARY -> new Wording(
                    "## Executable governance",
                    "{} and {}",
                    "## Guvernanță executabilă");
            case FEEDBACK_POLICY -> new Wording(
                    "## Feedback lifecycle",
                    "{}, {} and {}",
                    "## Ciclul feedbackului");
            case FEEDBACK_CHECKS -> new Wording(
                    "## Feedback lifecycle",
                    "{}: EN/RO closed markers, source lines, open failures and literal fences",
                    "## Ciclul feedbackului");
            case ARCHITECTURE -> new Wording(
                    "## Overview",
                    "{}, {} and {}");
            case BOARD_GUIDE -> new Wording(
                    "## Engine and projection",
                    "{} and {}");
            case FEEDBACK -> new Wording(
                    "# Feedback · Chess Lab",
                    "{} and review of open criteria");
            case LIBRARY_PROVENANCE -> new Wording(
                    "## Provenance",
                    "{}");
            case LIBRARY_BINARY -> new Wording(
                    "## Provenance",
                    "{}");
            case RELEASE_ARCHIVE -> new Wording(
                    "## Local published release",
                    "{} and {}. Close delivery with ReleaseGate local-delivery on C:\\work\\1\\atf_j7\\release.");
            case RELEASE_DOSSIER -> new Wording(
                    "## Report layout",
                    "the retained report indexes, receipt ZIPs and Extent with {} and {}");
            case RELEASE_JAR -> new Wording(
                    "## Responsibilities",
                    "{} and module JAR packaging");
            case RELEASE_SCRIPTS -> new Wording(
                    "## Responsibilities",
                    "{}, {} and {}");
            case SIGNING_IDENTITY -> new Wording(
                    "## Signing Identity and Clean Installation",
                    "{} and signer continuity");
            case SIGNING_CHECKS -> new Wording(
                    "## Signing Identity and Clean Installation",
                    "{} and {}");
            case TACTICS_SCRIPT -> new Wording(
                    "## Tactical Training and verification set",
                    "{} and {}");
        };
    }
}
