package ro.atf.chess.release;

import ro.atf.chess.release.documentation.DocumentationPair;
import ro.atf.chess.release.qualification.ComponentQualification;
import ro.atf.chess.release.qualification.GovernancePreflight;
import ro.atf.chess.release.qualification.NativeQualification;
import ro.atf.chess.release.qualification.PromotionQualification;
import ro.atf.chess.release.qualification.ReleaseDossier;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Command-line entry point for checks over receipts gathered outside the checkout. */
public final class ReleaseGate {
    private static final List<String> GOVERNANCE = GovernancePreflight.SUITES;

    private ReleaseGate() { }

    public static void main(String[] args) throws IOException {
        if (args.length > 0 && "report-dossier".equals(args[0])) {
            if (args.length != 2) throw new IllegalArgumentException("Expected report-dossier <release catalog directory>");
            for (var edition : ReleaseDossier.verify(Path.of(args[1]))) {
                System.out.printf("PASS report-dossier version=%s files=%d archives=%d componentCases=%d%n",
                        edition.version(), edition.files(), edition.archives(), edition.componentCases());
            }
            return;
        }
        if (args.length > 0 && "local-delivery".equals(args[0])) {
            if (args.length != 5) throw new IllegalArgumentException("Expected local-delivery <Git source> <publication SHA> <artifacts/published> <verified APK>");
            var result = PublishedReleaseArchive.verify(Path.of(args[1]), args[2], Path.of(args[3]), Path.of(args[4]));
            System.out.printf("PASS local-delivery version=%s publication=%s files=%d%n", result.version(), result.sourceCommit(), result.files());
            return;
        }
        if (args.length == 2 && "links".equals(args[0])) {
            ReleaseEvidence.gameLinks(Files.readString(Path.of(args[1]))).forEach(System.out::println);
            return;
        }
        if (args.length > 0 && "documentation-pair".equals(args[0])) {
            if (args.length != 4) throw new IllegalArgumentException("Expected documentation-pair <Git root> <EN ref> <RO ref>");
            var result = DocumentationPair.verify(Path.of(args[1]), args[2], args[3]);
            System.out.printf("PASS documentation-pair main=%s main_RO=%s documents=%d links=%d sectionLinks=%d%n",
                    result.english(), result.romanian(), result.documents(), result.links(), result.sectionLinks());
            return;
        }
        if (args.length > 0 && ("preflight".equals(args[0]) || "record-preflight".equals(args[0]))) {
            if (args.length != 5) throw new IllegalArgumentException("Expected " + args[0] + " <Surefire directory> <Git root> <base SHA> <run ID>");
            boolean record = "record-preflight".equals(args[0]);
            var snapshot = preflightSource(Path.of(args[2]), args[3]);
            PreflightReceipt.admit(Path.of(args[1]), snapshot, args[4], record);
            System.out.println("PASS " + args[0] + " " + PreflightReceipt.SELECTOR);
            return;
        }
        if (args.length == 4 && "signing-continuity".equals(args[0])) {
            String status = ReleaseEvidence.signingContinuity(args[1], args[2], args[3]);
            System.out.println("PASS signing-continuity " + status);
            return;
        }
        if (args.length < 5) throw new IllegalArgumentException("Expected check, version, commit, APK and receipt values");
        Path apk = Path.of(args[3]);
        var candidate = new ReleaseEvidence.Candidate(args[1], args[2], Files.size(apk), ReleaseEvidence.digest(apk));
        switch (args[0]) {
            case "qualification" -> {
                if (args.length != 5) throw new IllegalArgumentException("Expected qualification <version> <commit> <APK> <promotion request YAML>; raw evidence alone cannot promote");
                var result = PromotionQualification.verify(candidate, apk, Path.of(args[4]));
                System.out.printf("QUALIFIED source=%s base=%s runId=%s components=%d android=%d requiredUi=%s%n",
                        result.source(), result.base(), result.runId(), result.components(), result.nativeAssertions(), result.requiredUi());
            }
            case "verify-evidence" -> {
                if (args.length != 8) throw new IllegalArgumentException("Expected component/native raw receipts and Extent files");
                ReleaseEvidence.apk(candidate, apk);
                var android = NativeQualification.verify(candidate, Path.of(args[6]), Path.of(args[7]));
                int components = ComponentQualification.verify(candidate, android.runId(), Path.of(args[4]), Path.of(args[5]));
                System.out.printf("VERIFIED_EVIDENCE_ONLY runId=%s components=%d android=%d; promotion is NOT_RUN%n", android.runId(), components, android.assertions());
            }
            case "publication" -> {
                if (args.length != 13) throw new IllegalArgumentException("Expected GitHub tag, README/download receipts and promotion request YAML");
                PromotionQualification.verify(candidate, apk, Path.of(args[12]));
                ReleaseEvidence.publication(candidate, new ReleaseEvidence.Download(args[4], args[5], Files.readString(Path.of(args[6])),
                        args[7], args[8], args[9], Integer.parseInt(args[10]), Path.of(args[11])));
            }
            default -> throw new IllegalArgumentException("Unknown release check: " + args[0]);
        }
        System.out.println("PASS " + args[0]);
    }

    public static void preflight(Path reports, Path checkout, String base, String runId) throws IOException {
        PreflightReceipt.admit(reports, preflightSource(checkout, base), runId, false);
    }

    private static GitTestChanges.Snapshot preflightSource(Path checkout, String base) throws IOException {
        var snapshot = GitTestChanges.read(checkout, base);
        if (!snapshot.clean() || snapshot.base().equals(snapshot.head())) {
            throw new IOException("Release preflight needs a clean candidate and a distinct ancestor as Git review base");
        }
        return snapshot;
    }

    /** Checks identified governance; the release CLI additionally verifies the actual Git review. */
    public static void preflight(Path reports, String commit, String runId) throws IOException {
        GovernancePreflight.verify(reports, commit, runId, GOVERNANCE);
    }

    /** Old callers must migrate explicitly; identity must never be inferred from the supplied receipt. */
    @Deprecated public static void preflight(Path reports) throws IOException {
        throw new IOException("Preflight requires an explicit expected source and execution ID");
    }

    @Deprecated public static void preflight(Path reports, Path checkout, String base) throws IOException {
        throw new IOException("Preflight requires the declared execution ID as its fourth argument");
    }
}
