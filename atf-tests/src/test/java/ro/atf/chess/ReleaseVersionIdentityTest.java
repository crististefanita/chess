package ro.atf.chess;

import atf.testkit.AtfComponentTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.regex.Pattern;
import javax.xml.parsers.DocumentBuilderFactory;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

/** Candidate version changes preserve one reactor identity and monotonic Android upgrade metadata. */
@AtfComponentTest
@Tag("governance")
@ExtendWith(ExtentAudit.class)
class ReleaseVersionIdentityTest {
    @Test void candidateMetadataAgreesAcrossTheReactorAndAndroid(Checks c) throws Exception {
        var root = ProjectRoot.locate(); String version = version(root.resolve("pom.xml"), false);
        for (String module : List.of("release-tools", "atf-tests")) c.same(module + " parent retains the reactor version", version,
                version(root.resolve(module + "/pom.xml"), true));
        String gradle = Files.readString(root.resolve("android/app/build.gradle"));
        String name = field(gradle, "versionName\\s+'([^']+)'");
        int code = Integer.parseInt(field(gradle, "versionCode\\s+(\\d+)"));
        var published = new ObjectMapper().readTree(root.resolve("release/index.json").toFile());
        String current = published.path("currentVersion").asText();
        int previousCode = published.path("versionCode").asInt();
        if (!current.equals(name)) {
            Path reports = root.resolve("release/" + current + "/reports");
            Path record = Files.isRegularFile(reports.resolve("qualification.json")) ? reports.resolve("qualification.json") : reports.resolve("build-artifact.json");
            previousCode = new ObjectMapper().readTree(record.toFile()).path("versionCode").asInt();
        }
        c.same("The declared candidate catalog identifies the same Android metadata", true,
                name.equals(published.path("version").asText()) && code == published.path("versionCode").asInt());
        c.same("The Android package matches the Maven candidate and preserves upgrade order", true,
                valid(version, name, code, current, previousCode));
    }

    @Test void mixedOrNonUpgradeableMetadataCannotQualify(Checks c) {
        c.same("An unpublished patch advances the package code", true, valid("0.18.1-SNAPSHOT", "0.18.1", 43, "0.18.0", 42));
        c.same("A published patch retains exactly its published code", true, valid("0.18.1-SNAPSHOT", "0.18.1", 43, "0.18.1", 43));
        for (boolean bad : List.of(valid("0.18.1-SNAPSHOT", "0.18.0", 43, "0.18.0", 42),
                valid("0.18.1-SNAPSHOT", "0.18.1-debug", 43, "0.18.0", 42),
                valid("0.18.1-SNAPSHOT", "0.18.1", 42, "0.18.0", 42),
                valid("0.18.1-SNAPSHOT", "0.18.1", 44, "0.18.1", 43)))
            c.same("A mixed name, suffix, stale code or changed published code is rejected", false, bad);
    }

    private static boolean valid(String maven, String android, int code, String published, int previousCode) {
        return maven.matches("0\\.\\d+\\.\\d+-SNAPSHOT") && android.equals(maven.replace("-SNAPSHOT", ""))
                && code > 0 && (android.equals(published) ? code == previousCode : code > previousCode);
    }
    private static String field(String text, String pattern) {
        var match = Pattern.compile(pattern).matcher(text);
        if (!match.find()) throw new IllegalArgumentException("Missing Android version field");
        return match.group(1);
    }
    private static String version(Path pom, boolean parent) throws Exception {
        var factory = DocumentBuilderFactory.newDefaultInstance();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        var root = factory.newDocumentBuilder().parse(pom.toFile()).getDocumentElement();
        if (parent) root = (org.w3c.dom.Element) root.getElementsByTagName("parent").item(0);
        for (var child = root.getFirstChild(); child != null; child = child.getNextSibling())
            if (child.getNodeName().equals("version")) return child.getTextContent().trim();
        throw new IllegalArgumentException("Missing Maven version");
    }
}
