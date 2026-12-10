package ro.atf.chess.release.qualification;

import ro.atf.chess.release.PromotionDocument;
import ro.atf.chess.release.ReleaseEvidence;
import ro.atf.chess.release.documentation.MarkdownOutline;
import static ro.atf.chess.release.PromotionDocument.map;
import static ro.atf.chess.release.PromotionDocument.require;
import static ro.atf.chess.release.PromotionDocument.text;

import java.io.IOException;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.zip.CRC32;
import java.util.zip.ZipFile;

/** Replays the report contracts of the two qualified editions in a tracked catalog. */
public final class ReleaseDossier {
    private static final String INDEX = "README.md";
    private static final Set<String> OWNERS = Set.of("android", "governance", "publication", "web");
    private static final String REPORT_PATH = "(?:(?:android|governance|publication|web)/)?"
            + "[a-z0-9][a-z0-9.-]*\\.(?:html|json|txt|ya?ml|zip|log|tsv|csv)";

    public record Edition(String version, int files, int archives, int componentCases) { }

    private ReleaseDossier() { }

    public static List<Edition> verify(Path release) throws IOException {
        var catalog = PromotionDocument.read(release.resolve("index.json"));
        var current = text(catalog, "currentVersion");
        var previous = text(catalog, "previousVersion");
        require(current.matches("0\\.\\d+\\.\\d+") && previous.matches("0\\.\\d+\\.\\d+") && !current.equals(previous)
                && List.of(current, previous).equals(catalog.get("versions")), "Invalid retained release catalog");
        var editions = new ArrayList<Edition>();
        for (String version : List.of(current, previous)) {
            require(Files.isDirectory(release.resolve(version), LinkOption.NOFOLLOW_LINKS), "Missing edition " + version);
            editions.add(verifyEdition(release.resolve(version).resolve("reports"), version));
        }
        return List.copyOf(editions);
    }

    private static Edition verifyEdition(Path reports, String version) throws IOException {
        var indexed = verifyIndex(reports);
        var archives = verifyArchives(reports, indexed);
        var qualification = PromotionDocument.read(reports.resolve("qualification.json"));
        require("PASS".equals(qualification.get("qualificationGate")) && version.equals(qualification.get("version")),
                "Missing strict qualification for " + version);
        require(qualification.get("apkBytes") instanceof Number bytes && bytes.longValue() > 0, "Invalid qualified APK size");
        var candidate = new ReleaseEvidence.Candidate(version, text(qualification, "sourceCommit"),
                ((Number) qualification.get("apkBytes")).longValue(), text(qualification, "apkSha256"));
        var extent = verifyExtent(reports, indexed, "components.html", text(qualification, "componentExtentSha256"));
        var run = text(qualification, "qualificationRunId");
        require(run.matches("[a-f0-9]{32}"), "Invalid archived qualification run ID");
        require(archives.contains("component-receipts.zip") && archives.contains("native-receipts.zip"),
                "Missing original component or native receipt archive");
        int components = verifyComponents(candidate, run, reports.resolve("component-receipts.zip"), extent);
        require(Integer.valueOf(components).equals(qualification.get("componentTests")), "Archived component count differs for " + version);
        verifyPlatformReports(reports, indexed, archives, qualification, candidate, run);
        return new Edition(version, indexed.size(), archives.size(), components);
    }

    static Set<String> verifyIndex(Path reports) throws IOException {
        require(Files.isDirectory(reports, LinkOption.NOFOLLOW_LINKS), "Missing or linked reports directory: " + reports);
        var files = new TreeSet<String>();
        var htmlDigests = new HashSet<String>();
        try (var tree = Files.walk(reports)) {
            for (Path file : tree.filter(path -> !path.equals(reports)).sorted().toList()) {
                var location = reports.relativize(file);
                var name = location.toString().replace('\\', '/');
                if (Files.isDirectory(file, LinkOption.NOFOLLOW_LINKS)) {
                    require(OWNERS.contains(name), "Unknown report area: " + name);
                    continue;
                }
                require(Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS), "Linked or invalid report entry: " + name);
                if (name.equals(INDEX)) continue;
                require(name.matches(REPORT_PATH), "Unsupported report path: " + name);
                files.add(name);
                if (name.endsWith(".html")) {
                    require(htmlDigests.add(ReleaseEvidence.digest(file)), "Duplicate HTML report: " + name);
                }
            }
        }
        var readme = reports.resolve(INDEX);
        require(Files.isRegularFile(readme, LinkOption.NOFOLLOW_LINKS), "Missing report index: " + readme);
        var outline = MarkdownOutline.read(readme.toString(), Files.readString(readme));
        var destinations = new HashSet<String>();
        for (var link : outline.links()) {
            String href = link.href();
            if (href.startsWith("#")) {
                require(outline.anchors().containsKey(href.substring(1)), "Broken report index anchor: " + href);
                continue;
            }
            if (href.startsWith("../")) {
                var outside = reports.toAbsolutePath().normalize().resolve(href.split("#", 2)[0]).normalize();
                require(!outside.startsWith(reports.toAbsolutePath().normalize()), "Report link must use its direct path: " + href);
                continue;
            }
            if (href.startsWith("https://")) continue;
            require(files.contains(href), "Invalid or missing report index destination: " + href);
            require(destinations.add(href), "Repeated report index destination: " + href);
        }
        var omitted = new TreeSet<>(files);
        omitted.removeAll(destinations);
        require(omitted.isEmpty(), "Unindexed report files: " + omitted);
        return Set.copyOf(files);
    }

    static Set<String> verifyArchives(Path reports, Set<String> indexed) throws IOException {
        var inventory = map(PromotionDocument.read(reports.resolve("receipt-archives.json")).get("files"), "receipt inventory");
        var archives = indexed.stream().filter(name -> name.endsWith(".zip")).collect(Collectors.toSet());
        require(inventory.keySet().equals(archives), "Receipt ZIP inventory differs from the indexed archives");
        for (String name : new TreeSet<>(archives)) {
            var file = reports.resolve(name);
            var receipt = map(inventory.get(name), name);
            require(receipt.get("bytes") instanceof Number size && size.longValue() == Files.size(file)
                    && text(receipt, "sha256").equals(ReleaseEvidence.digest(file)), "Receipt ZIP fingerprint differs: " + name);
            verifyZip(file);
        }
        return archives;
    }

    private static void verifyZip(Path file) throws IOException {
        var names = new HashSet<String>();
        int content = 0;
        try (var zip = new ZipFile(file.toFile())) {
            var entries = zip.entries();
            var buffer = new byte[8192];
            while (entries.hasMoreElements()) {
                var entry = entries.nextElement();
                var name = entry.isDirectory() ? entry.getName().substring(0, entry.getName().length() - 1) : entry.getName();
                require(!name.contains("\\") && !name.contains(":") && !name.startsWith("/")
                        && List.of(name.split("/", -1)).stream().noneMatch(part -> part.isBlank() || part.equals(".") || part.equals(".."))
                        && names.add(name), "Invalid or repeated receipt ZIP entry: " + entry.getName());
                if (entry.isDirectory()) continue;
                var crc = new CRC32();
                long total = 0;
                try (var stream = zip.getInputStream(entry)) {
                    for (int count; (count = stream.read(buffer)) != -1; ) {
                        total += count;
                        crc.update(buffer, 0, count);
                    }
                }
                require(total == entry.getSize() && crc.getValue() == entry.getCrc(), "Receipt ZIP CRC differs: " + name);
                content++;
            }
        }
        require(content > 0, "Empty receipt ZIP: " + file.getFileName());
    }

    private static int verifyComponents(ReleaseEvidence.Candidate candidate, String run, Path archive, Path extent) throws IOException {
        try (var zip = FileSystems.newFileSystem(archive);
             var entries = Files.walk(zip.getPath("/"))) {
            var markers = entries.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().equals(ComponentQualification.SUITE_RECEIPT)).limit(2).toList();
            require(markers.size() == 1, "Expected one original component suite marker");
            return ComponentQualification.verify(candidate, run, markers.getFirst().getParent(), extent);
        }
    }

    private static void verifyPlatformReports(Path reports, Set<String> indexed, Set<String> archives,
                                              Map<String, Object> qualification,
                                              ReleaseEvidence.Candidate candidate, String run) throws IOException {
        var android = map(qualification.get("android"), "qualified Android reports");
        require(!android.isEmpty(), "Missing qualified Android reports");
        for (var row : android.entrySet()) {
            var evidence = map(row.getValue(), row.getKey());
            var extent = verifyExtent(reports, indexed, text(evidence, "report"), text(evidence, "extentSha256"));
            var execution = text(evidence, "execution");
            require(indexed.contains(execution) && execution.endsWith(".json"), "Missing indexed Android receipt: " + execution);
            if (row.getKey().equals("game-review")) {
                verifyGameReview(candidate, run, reports.resolve("native-receipts.zip"), extent,
                        reports.resolve(execution), evidence.get("nativeAssertions"));
            }
        }
        if (qualification.containsKey("web") || qualification.get("requiredUi") instanceof List<?> scopes && scopes.contains("web-compact")) {
            var web = map(qualification.get("web"), "qualified Web report");
            verifyExtent(reports, indexed, text(web, "report"), text(web, "extentSha256"));
            require(archives.contains(text(web, "archive")), "Missing original qualified Web receipts");
        }
    }

    static void verifyGameReview(ReleaseEvidence.Candidate candidate, String run, Path archive, Path extent,
                                 Path execution, Object expectedAssertions) throws IOException {
        try (var zip = FileSystems.newFileSystem(archive);
             var entries = Files.walk(zip.getPath("/"))) {
            var markers = entries.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().equals("game-review.txt")).limit(2).toList();
            require(markers.size() == 1, "Expected one original Android Game Review run");
            NativeQualification.verifyArchivedSummary(candidate, run, markers.getFirst().getParent(),
                    extent, execution, expectedAssertions);
        }
    }

    static Path verifyExtent(Path reports, Set<String> indexed, String name, String expected) throws IOException {
        require(indexed.contains(name) && name.endsWith(".html"), "Missing indexed Extent report: " + name);
        Path extent = reports.resolve(name);
        require(expected.equals(ReleaseEvidence.digest(extent)), "Extent fingerprint differs: " + name);
        return extent;
    }
}
