package ro.atf.chess.release.rag;

import atf.governance.documentation.links.DocumentationLinkTargets;
import ro.atf.chess.release.ReleaseWorkspace;
import ro.atf.chess.release.documentation.DocumentationPair;
import ro.atf.chess.release.documentation.JavaDeclarationAnchors;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.yaml.snakeyaml.Yaml;

/** Small local retriever. It cites tracked guidance and leaves execution to the evidence gates. */
public final class ReleaseRag {
    public record Citation(String path, int line, String heading, String sha256, String check) { }
    public record Inventory(List<Citation> citations, List<String> covered, List<String> needsReview) {
        public Inventory {
            citations = List.copyOf(citations);
            covered = List.copyOf(covered);
            needsReview = List.copyOf(needsReview);
        }

        public boolean documentationPairRequired() {
            return Stream.concat(covered.stream(), needsReview.stream()).anyMatch(DocumentationPair::requiresLocalizedPair);
        }
    }

    private static final RagRouteCatalog.Topic WORKFLOW = RagRouteCatalog.Topic.RELEASE_WORKFLOW;

    private ReleaseRag() { }

    public static List<Citation> retrieve(Path root, List<String> changedPaths) throws IOException {
        return inspect(root, changedPaths).citations();
    }

    public static Inventory inspect(Path root, List<String> changedPaths) throws IOException {
        return select(root, changedPaths).inventory();
    }

    record Selection(Inventory inventory, List<String> checks) { }

    static Selection select(Path root, List<String> changedPaths) throws IOException {
        var checks = new LinkedHashSet<String>();
        var paths = changedPaths.stream().map(path -> path.replace('\\', '/')).distinct().toList();
        var covered = new java.util.HashSet<String>();
        var result = new ArrayList<Citation>();
        var documents = new HashMap<String, Guidance>();
        var citedTopics = EnumSet.noneOf(RagRouteCatalog.Topic.class);
        for (var route : RagRouteCatalog.ROUTES) {
            var matches = paths.stream().filter(route::matches).toList();
            if (matches.isEmpty()) continue;
            covered.addAll(matches);
            var topic = route.topic();
            if (!citedTopics.add(topic)) continue;
            checks.addAll(topic.checks());
            String owner = topic.document();
            var document = documents.get(owner);
            if (document == null) {
                document = Guidance.read(root.resolve(owner));
                documents.put(owner, document);
            }
            var wording = RagEditionText.wording(topic);
            String heading = wording.headingIn(document.lines());
            int line = document.lines().indexOf(heading) + 1;
            if (line == 0) throw new IOException(RagEditionText.MISSING_ANCHOR + owner + " " + heading);
            String check = topic.render(wording.template());
            if (topic == RagRouteCatalog.Topic.FORCING_REPLAY) check = document.forcingProbe(root, owner, line, check);
            var citation = new Citation(owner, line, heading, document.sha256(), check);
            if (!result.contains(citation)) result.add(citation);
        }
        var inventory = new Inventory(result, paths.stream().filter(covered::contains).toList(),
                paths.stream().filter(path -> !covered.contains(path)).toList());
        return new Selection(inventory, List.copyOf(checks));
    }

    private record Guidance(List<String> lines, String sha256) {
        private record MatrixLink(int line, String label, String href) { }

        String forcingProbe(Path root, String owner, int headingLine, String testClass) throws IOException {
            var namedLink = Pattern.compile("\\[(" + Pattern.quote(testClass)
                    + "#\\p{javaJavaIdentifierStart}\\p{javaJavaIdentifierPart}*)\\]\\(([^\\s)]+)\\)");
            var links = new ArrayList<MatrixLink>();
            String primaryCell = "| " + RagEditionText.PRIMARY_MATRIX_PROBE;
            for (int index = headingLine; index < lines.size(); index++) {
                String row = lines.get(index);
                if (row.startsWith("#")) break;
                if (!row.startsWith("|")) continue;
                int cell = row.indexOf(primaryCell);
                if (cell < 0) continue;
                var link = namedLink.matcher(row).region(cell + primaryCell.length(), row.length());
                if (!link.lookingAt()) throw new IOException(RagEditionText.INVALID_PRIMARY_LINK + owner + ":" + (index + 1));
                links.add(new MatrixLink(index + 1, link.group(1), link.group(2)));
            }
            if (links.isEmpty()) throw new IOException(RagEditionText.MISSING_MATRIX_PROBE + owner + ":" + headingLine);
            if (links.size() > 1) {
                String references = String.join(", ", links.stream().map(link -> owner + ":" + link.line()).toList());
                throw new IOException(RagEditionText.MULTIPLE_MATRIX_PROBES + references);
            }
            var probe = links.getFirst();
            String reference = owner + ":" + probe.line();
            Path checkout = root.toRealPath();
            var target = DocumentationLinkTargets.resolve(checkout, checkout.resolve(owner), probe.href())
                    .orElseThrow(() -> new IOException(RagEditionText.INVALID_PROBE_TARGET + reference));
            if (!Files.isRegularFile(target.file()) || !target.file().toRealPath().equals(checkout.resolve(RagRouteCatalog.FORCING_PROBE))) {
                throw new IOException(RagEditionText.INVALID_PROBE_FILE + reference + " -> " + probe.href());
            }
            if (!target.anchor().matches("L[1-9][0-9]{0,8}")) throw new IOException(RagEditionText.MISSING_DECLARATION_ANCHOR + reference);
            String issue = JavaDeclarationAnchors.problem(target.file(), target.anchor(), List.of(probe.label()));
            if (issue != null) throw new IOException(RagEditionText.INVALID_DECLARATION_PROBE + reference + " " + issue + " " + probe.href());
            return probe.label() + " (" + RagRouteCatalog.FORCING_PROBE + "#" + target.anchor() + ")";
        }

        static Guidance read(Path path) throws IOException {
            String source = Files.readString(path, StandardCharsets.UTF_8).replace("\r\n", "\n");
            try {
                byte[] bytes = source.getBytes(StandardCharsets.UTF_8);
                String hash = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
                return new Guidance(source.lines().toList(), hash);
            } catch (NoSuchAlgorithmException impossible) {
                throw new IllegalStateException(impossible);
            }
        }
    }

    /** CLI bytes are UTF-8 even when the host JVM console defaults to a legacy Windows codepage. */
    public static void main(String[] args) throws IOException {
        var output = new PrintWriter(System.out, true, StandardCharsets.UTF_8);
        var errors = new PrintWriter(System.err, true, StandardCharsets.UTF_8);
        try {
            print(args, output);
            if (output.checkError()) throw new IOException(RagEditionText.WRITE_ERROR);
        } catch (IOException | RuntimeException failure) {
            failure.printStackTrace(errors);
            errors.flush();
            System.exit(2);
        }
    }

    static void print(String[] args, PrintWriter output) throws IOException {
        String mode = args.length == 0 ? "" : args[0];
        if (mode.equals("--ci-plan")) {
            if (args.length != 5) throw new IllegalArgumentException(
                    "ReleaseRag --ci-plan <source-root> <review-base> <run-id> <plan>");
            Path root = sourceRoot(args[1]);
            var planned = RagCiReview.prepare(root, args[2], args[3], Path.of(args[4]));
            printInventory(root, planned.source().selection().inventory(), output);
            output.println("JVM_SELECTOR | " + String.join(",", planned.checks().suites()));
            planned.checks().separateChecks().forEach(check -> output.println("SEPARATE_CHECK | " + check));
            output.println("OTHER_GUIDANCE | NOT_OBSERVED");
            return;
        }
        if (mode.equals("--ci-review")) {
            if (args.length != 4) throw new IllegalArgumentException(
                    "ReleaseRag --ci-review <source-root> <plan> <receipt-directory>");
            output.print(new Yaml().dump(RagCiReview.review(sourceRoot(args[1]), Path.of(args[2]), Path.of(args[3]))));
            output.flush();
            return;
        }
        if (mode.equals("--ci-reuse")) {
            if (args.length != 5) throw new IllegalArgumentException(
                    "ReleaseRag --ci-reuse <source-root> <plan> <receipt-directory> <final-checkpoint>");
            output.print(new Yaml().dump(RagCiReview.reuse(sourceRoot(args[1]), Path.of(args[2]), Path.of(args[3]), Path.of(args[4]))));
            output.flush();
            return;
        }
        if (mode.equals("--pilot")) {
            if (args.length != 7) throw new IllegalArgumentException(RagEditionText.REQUIRE_ARGS
                    + "ReleaseRag --pilot <source-root> <build-receipt> <review-base> <run-id> <plan> <receipt-directory>");
            Path root = sourceRoot(args[1]);
            output.print(new Yaml().dump(RagEvidenceReview.pilot(root, Path.of(args[2]), args[3], args[4], Path.of(args[5]), Path.of(args[6]))));
            output.flush();
            return;
        }
        if (mode.equals("--plan")) {
            if (args.length != 6) throw new IllegalArgumentException(RagEditionText.REQUIRE_ARGS
                    + "ReleaseRag --plan <source-root> <build-receipt> <review-base> <run-id> <plan>");
            Path root = sourceRoot(args[1]);
            var prepared = RagEvidenceReview.prepare(root, Path.of(args[2]), args[3], args[4], Path.of(args[5]));
            printInventory(root, prepared.guidance(), output);
            output.printf("RAG_PLAN | source=%s base=%s planSha256=%s runId=%s%n",
                    prepared.commit(), prepared.reviewBase(), prepared.sha256(), prepared.runId());
            output.println("JVM_SELECTOR | " + String.join(",", prepared.checks().suites()));
            prepared.checks().separateChecks().forEach(check -> output.println("SEPARATE_CHECK | " + check));
            output.println("OTHER_GUIDANCE | NOT_OBSERVED");
            return;
        }
        if (mode.equals("--index") || mode.equals("--evidence")) {
            if (args.length != 5) throw new IllegalArgumentException(RagEditionText.REQUIRE_ARGS
                    + "ReleaseRag " + mode + " <source-root> <build-receipt> <plan> <receipt-index>");
            Path root = sourceRoot(args[1]);
            Path candidate = Path.of(args[2]), plan = Path.of(args[3]), index = Path.of(args[4]);
            boolean create = mode.equals("--index");
            var review = create ? RagEvidenceReview.index(root, candidate, plan, index)
                    : RagEvidenceReview.verify(root, candidate, plan, index);
            printInventory(root, review.guidance(), output);
            output.printf("RAG_EVIDENCE | source=%s base=%s candidateReceiptSha256=%s apkSha256=%s planSha256=%s runId=%s%n",
                    review.candidate().commit(), review.reviewBase(), review.candidateReceiptSha256(),
                    review.candidate().apkSha256(), review.planSha256(), review.runId());
            review.receipts().forEach(receipt -> output.printf("RECEIPT_MATCHED | %s sha256=%s cases=%d%n",
                    receipt.suite(), receipt.sha256(), receipt.cases()));
            output.println("OTHER_GUIDANCE | NOT_OBSERVED");
            if (create) output.println("INDEX_WRITTEN | " + index.toAbsolutePath().normalize());
            return;
        }
        if (args.length < 2) throw new IllegalArgumentException(RagEditionText.REQUIRE_ARGS + "ReleaseRag <source-root> <changed-path>...");
        Path sourceRoot = sourceRoot(args[0]);
        printInventory(sourceRoot, inspect(sourceRoot, List.of(args).subList(1, args.length)), output);
    }

    private static Path sourceRoot(String supplied) throws IOException {
        Path requested = Path.of(supplied).toRealPath();
        Path root = ReleaseWorkspace.locate(requested).root();
        if (!root.equals(requested)) {
            throw new IOException("Expected a Chess release workspace root: " + supplied);
        }
        return root;
    }

    private static void printInventory(Path sourceRoot, Inventory inventory, PrintWriter output) throws IOException {
        var citations = inventory.citations();
        output.println("ADVISORY_ONLY | " + RagEditionText.ADVISORY);
        if (inventory.documentationPairRequired()) {
            output.println("DOC_PAIR | " + RagEditionText.DOC_PAIR.formatted(WORKFLOW.document()));
            output.println(RagEditionText.PAIR_COMMAND.formatted("ReleaseGate documentation-pair <Git root> <EN ref> <RO ref>"));
        }
        if (citations.isEmpty()) output.println("NO_MATCH | " + RagEditionText.NO_MATCH);
        inventory.covered().forEach(path -> output.println("COVERED | " + path));
        inventory.needsReview().forEach(path -> output.println("NEEDS_REVIEW | " + path));
        for (var item : citations) {
            output.printf("%s:%d %s%n  SHA-256 %s%n  %s %s%n", item.path(), item.line(), item.heading(),
                    item.sha256(), RagEditionText.VERIFY, item.check());
            if (item.path().equals(WORKFLOW.document()) && item.heading().equals(RagEditionText.wording(WORKFLOW).heading())) {
                for (String step : workflow(sourceRoot)) output.println(step);
            }
        }
    }

    public static List<String> workflow(Path root) throws IOException {
        var lines = Files.readAllLines(root.resolve(WORKFLOW.document()), StandardCharsets.UTF_8);
        int start = lines.indexOf(RagEditionText.wording(WORKFLOW).heading());
        if (start < 0) throw new IOException(RagEditionText.MISSING_WORKFLOW);
        var steps = new ArrayList<String>();
        for (int index = start + 1; index < lines.size() && !lines.get(index).startsWith("## "); index++) {
            String line = lines.get(index);
            if (line.matches("[0-9]+\\. .+")) steps.add(line);
        }
        return List.copyOf(steps);
    }
}
