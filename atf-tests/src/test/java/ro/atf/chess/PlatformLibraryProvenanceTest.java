package ro.atf.chess;

import atf.core.files.AtfJavaSourceReferences;
import atf.governance.LibraryIdentity;
import atf.governance.jvm.JavaSourceContext;
import atf.governance.maven.MavenProject;
import atf.governance.publication.PublishedLibrary;
import atf.governance.publication.PublishedLibrary.Code;
import atf.governance.publication.PublishedLibrary.Pair;
import atf.governance.publication.PublishedLibrary.PublicationException;
import atf.testkit.AtfComponentTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@AtfComponentTest
@Tag("governance")
@ExtendWith(ExtentAudit.class)
class PlatformLibraryProvenanceTest {
    private static final String KIT = "atf.api:atf-governance-kit:1.0.0-g3";
    private static final String CORE = "atf.api:atf-core:1.0.0-c6";
    private static final Map<String, Class<?>> LOADED = Map.of(
            KIT, JavaSourceContext.class, CORE, AtfJavaSourceReferences.class);

    @Test void publishedPairsKeepTheProducerBytes(Checks check) throws Exception {
        Path root = ProjectRoot.locate();
        Path libraries = root.resolve("lib");
        Path manifest = libraries.resolve("library-provenance.json");
        check.same("Provenance is stored beside the delivered libraries", true, Files.isRegularFile(manifest));
        check.same("The retired root manifest is absent", false, Files.exists(root.resolve("library-provenance.json")));
        var files = new TreeMap<String, String>();
        var coordinates = new TreeMap<String, String>();
        for (var entry : new ObjectMapper().readTree(manifest.toFile()).required("files")) {
            String name = entry.required("file").textValue();
            check.same("One provenance entry for " + name, null,
                    files.putIfAbsent(name, entry.required("sha256").textValue()));
            if (name.endsWith(".jar")) coordinates.put(name, entry.required("coordinate").textValue());
        }
        check.same("Declared JAR/POM population", 14, files.size());
        try (var paths = Files.list(libraries)) {
            var binaries = paths.map(path -> path.getFileName().toString())
                    .filter(name -> name.endsWith(".jar") || name.endsWith(".pom")).sorted().toList();
            check.same("Physical library population", files.keySet().stream().toList(), binaries);
        }
        check.same("Each delivered file belongs to a JAR/POM pair", files.keySet().stream().toList(),
                coordinates.keySet().stream()
                        .flatMap(jar -> java.util.stream.Stream.of(jar, pomName(jar))).sorted().toList());
        check.same("Both governed runtime identities are in the manifest", true,
                coordinates.values().containsAll(LOADED.keySet()));
        for (var item : coordinates.entrySet()) {
            String jar = item.getKey();
            String pom = pomName(jar);
            String coordinate = item.getValue();
            var pair = new Pair(coordinate, "lib/" + jar, "lib/" + pom, files.get(jar), files.get(pom));
            Class<?> anchor = LOADED.get(coordinate);
            check.same("Producer bytes, coordinate and embedded POM for " + jar,
                    null, rejection(root, pair, anchor).map(Throwable::getMessage).orElse(null));
        }
    }

    @Test void governanceKitIsTestScopedAndRejectsMismatchedPublication(Checks check) throws Exception {
        Path root = ProjectRoot.locate();
        var deps = MavenProject.read(root.resolve("atf-tests/pom.xml")).dependencies();
        check.same("Governance uses the producer's selected versions in test scope",
                List.of(CORE + ":test", KIT + ":test"), deps.stream().filter(dep -> dep.groupId().equals("atf.api"))
                        .filter(dep -> dep.artifactId().equals("atf-core") || dep.artifactId().equals("atf-governance-kit"))
                        .map(dep -> dep.groupId() + ":" + dep.artifactId() + ":" + dep.version() + ":" + dep.scope()).sorted().toList());
        String jar = "lib/atf-governance-kit-1.0.0-g3.jar";
        String pom = "lib/atf-governance-kit-1.0.0-g3.pom";
        String jarDigest = PublishedLibrary.sha256(root.resolve(jar));
        String pomDigest = PublishedLibrary.sha256(root.resolve(pom));
        check.same("A wrong POM digest is rejected before trusting its metadata", Code.HASH_POM,
                rejection(root, new Pair(KIT, jar, pom, jarDigest, "0".repeat(64)), JavaSourceContext.class)
                        .map(PublicationException::code).orElse(null));
        check.same("A different JVM archive cannot qualify as the selected Governance Kit", Code.LOADED_IDENTITY,
                rejection(root, new Pair(KIT, jar, pom, jarDigest, pomDigest), AtfJavaSourceReferences.class)
                        .map(PublicationException::code).orElse(null));
    }

    private static String pomName(String jar) {
        return jar.substring(0, jar.length() - 4) + ".pom";
    }

    private static Optional<PublicationException> rejection(Path root, Pair pair, Class<?> anchor) throws Exception {
        try {
            if (anchor == null) PublishedLibrary.verifyPair(root, pair);
            else PublishedLibrary.verifyPair(root, pair, LibraryIdentity.loaded(anchor));
            return Optional.empty();
        } catch (PublicationException invalid) {
            return Optional.of(invalid);
        }
    }
}
