package ro.atf.chess.release;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.List;
import java.util.stream.Stream;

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
        var paths = changedPaths.stream().map(path -> path.replace('\\', '/')).distinct().toList();
        var covered = new java.util.HashSet<String>();
        var result = new ArrayList<Citation>();
        var documents = new HashMap<String, Guidance>();
        for (var route : RagRouteCatalog.ROUTES) {
            var matches = paths.stream().filter(route::matches).toList();
            if (matches.isEmpty()) continue;
            covered.addAll(matches);
            var topic = route.topic();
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
            var citation = new Citation(owner, line, heading, document.sha256(), topic.render(wording.template()));
            if (!result.contains(citation)) result.add(citation);
        }
        return new Inventory(result, paths.stream().filter(covered::contains).toList(),
                paths.stream().filter(path -> !covered.contains(path)).toList());
    }

    private record Guidance(List<String> lines, String sha256) {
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

    private static void print(String[] args, PrintWriter output) throws IOException {
        if (args.length < 2) throw new IllegalArgumentException(RagEditionText.REQUIRE_ARGS + "ReleaseRag <source-root> <changed-path>...");
        Path sourceRoot = ReleaseWorkspace.locate(Path.of(args[0])).root();
        var inventory = inspect(sourceRoot, List.of(args).subList(1, args.length));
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
