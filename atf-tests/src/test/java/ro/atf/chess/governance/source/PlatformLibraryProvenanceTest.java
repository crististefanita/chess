package ro.atf.chess.governance.source;

import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.testsupport.ProjectRoot;
import atf.core.files.AtfJavaSourceReferences;
import atf.governance.LibraryIdentity;
import atf.governance.jvm.JavaSourceContext;
import atf.governance.maven.MavenProject;
import atf.governance.maven.MavenDependencyRules;
import atf.governance.publication.PublishedLibrary;
import atf.governance.publication.PublishedLibrary.Code;
import atf.governance.publication.PublishedLibrary.Pair;
import atf.governance.publication.PublishedLibrary.PublicationException;
import atf.testkit.AtfComponentTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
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

    @Test void publishedPairsKeepTheProducerBytes(Checks check) throws Exception {
        Path root = ProjectRoot.locate();
        Path libraries = root.resolve("lib");
        Path manifest = libraries.resolve("library-provenance.json");
        var loaded = loaded(root);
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
                coordinates.values().containsAll(loaded.keySet()));
        for (var item : coordinates.entrySet()) {
            String jar = item.getKey();
            String pom = pomName(jar);
            String coordinate = item.getValue();
            var pair = new Pair(coordinate, "lib/" + jar, "lib/" + pom, files.get(jar), files.get(pom));
            Class<?> anchor = loaded.get(coordinate);
            check.same("Producer bytes, coordinate and embedded POM for " + jar,
                    null, rejection(root, pair, anchor).map(Throwable::getMessage).orElse(null));
        }
        var identity = PublishedLibrary.verify(root, descriptor(root), LibraryIdentity.loaded(JavaSourceContext.class));
        check.same("The publication retains its source-input seal and actual nonempty producer qualification", true,
                identity.nativeTests() > 0 && identity.coordinate().equals(descriptor(root).coordinate()));
    }

    @Test void governanceKitIsTestScopedAndRejectsMismatchedPublication(Checks check) throws Exception {
        Path root = ProjectRoot.locate();
        var model = inherited(root, "atf-tests");
        var deps = model.dependencies();
        var kit = descriptor(root);
        String core = coreCoordinate(root);
        check.same("Governance uses the producer's selected versions in test scope",
                List.of(core + ":test", kit.coordinate() + ":test"), deps.stream().filter(dep -> dep.groupId().equals("atf.api"))
                        .filter(dep -> dep.artifactId().equals("atf-core") || dep.artifactId().equals("atf-governance-kit"))
                        .map(dep -> dep.groupId() + ":" + dep.artifactId() + ":"
                                + MavenDependencyRules.selectedVersion(model, MavenProject.DependencyRegion.DIRECT,
                                        dep.groupId(), dep.artifactId()) + ":" + dep.scope()).sorted().toList());
        var tooling = inherited(root, "release-tools");
        check.same("The independent validator consumes only the selected neutral Governance Kit in compile scope",
                kit.coordinate(), "atf.api:atf-governance-kit:" + MavenDependencyRules.selectedVersion(tooling,
                        MavenProject.DependencyRegion.DIRECT, "atf.api", "atf-governance-kit"));
        check.same("Release tooling keeps the shared mechanism outside test-only code", true,
                MavenDependencyRules.allHaveScope(tooling, "atf.api", "atf-governance-kit", "compile"));
        String jar = kit.jar();
        String pom = kit.pom();
        String jarDigest = PublishedLibrary.sha256(root.resolve(jar));
        String pomDigest = PublishedLibrary.sha256(root.resolve(pom));
        check.same("A wrong POM digest is rejected before trusting its metadata", Code.HASH_POM,
                rejection(root, new Pair(kit.coordinate(), jar, pom, jarDigest, "0".repeat(64)), JavaSourceContext.class)
                        .map(PublicationException::code).orElse(null));
        check.same("A different JVM archive cannot qualify as the selected Governance Kit", Code.LOADED_IDENTITY,
                rejection(root, new Pair(kit.coordinate(), jar, pom, jarDigest, pomDigest), AtfJavaSourceReferences.class)
                        .map(PublicationException::code).orElse(null));
    }

    private static JsonNode role(Path root) throws Exception {
        return new ObjectMapper().readTree(root.resolve("lib/library-provenance.json").toFile()).required("governanceKit");
    }

    private static PublishedLibrary.Descriptor descriptor(Path root) throws Exception {
        return new ObjectMapper().disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .treeToValue(role(root), PublishedLibrary.Descriptor.class);
    }

    private static String coreCoordinate(Path root) throws Exception {
        var matches = new java.util.ArrayList<String>();
        for (var dependency : role(root).required("dependencies")) {
            String coordinate = dependency.required("coordinate").asText();
            if (coordinate.startsWith("atf.api:atf-core:")) matches.add(coordinate);
        }
        if (matches.size() != 1) throw new IllegalArgumentException("The selected Governance Kit needs one explicit neutral Core dependency.");
        return matches.getFirst();
    }

    private static Map<String, Class<?>> loaded(Path root) throws Exception {
        return Map.of(descriptor(root).coordinate(), JavaSourceContext.class, coreCoordinate(root), AtfJavaSourceReferences.class);
    }

    private static MavenProject inherited(Path root, String module) throws Exception {
        var parent = MavenProject.read(root.resolve("pom.xml"));
        var model = MavenProject.read(root.resolve(module + "/pom.xml"));
        var properties = new TreeMap<>(parent.properties());
        properties.putAll(model.properties());
        return new MavenProject(model.groupId(), model.artifactId(), model.version(), model.modules(), properties,
                model.dependencies(), model.sourceDirectory(), model.testSourceDirectory(), model.document());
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
