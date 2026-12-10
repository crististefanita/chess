package ro.atf.chess.release;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;

/** Bounded, duplicate-free maps for promotion inputs; values never select the required scopes. */
public final class PromotionDocument {
    private PromotionDocument() { }
    public static Map<String,Object> read(Path path) throws IOException {
        require(Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS) && Files.size(path) <= 8 * 1024 * 1024,
                "Missing, linked or oversized promotion input: " + path);
        return parse(Files.readString(path, StandardCharsets.UTF_8), path.toString());
    }

    public static Map<String,Object> parse(String text, String label) throws IOException {
        var options = new LoaderOptions();
        options.setAllowDuplicateKeys(false);
        options.setMaxAliasesForCollections(0);
        options.setNestingDepthLimit(24);
        options.setCodePointLimit(8 * 1024 * 1024);
        try {
            return map(new Yaml(new SafeConstructor(options)).load(text), label);
        } catch (RuntimeException invalid) { throw new IOException("Invalid promotion document: " + label, invalid); }
    }
    public static Map<String,Object> map(Object value, String label) throws IOException {
        require(value instanceof Map<?,?>, "Expected an object: " + label);
        var result = new LinkedHashMap<String,Object>();
        for (var entry : ((Map<?,?>) value).entrySet()) {
            require(entry.getKey() instanceof String && entry.getValue() != null, "Invalid key/value in " + label);
            result.put((String) entry.getKey(), entry.getValue());
        }
        return result;
    }
    public static String text(Map<String,Object> data, String key) throws IOException {
        Object value = data.get(key);
        require(value instanceof String && !((String) value).isBlank(), "Missing text field: " + key);
        return (String) value;
    }
    public static void keys(Map<String,Object> data, Set<String> expected, String label) throws IOException {
        require(data.keySet().equals(expected), "Missing or unknown fields in " + label + ": " + data.keySet());
    }
    public static Path path(Path parent, Map<String,Object> data, String key) throws IOException {
        return parent.resolve(text(data,key)).toAbsolutePath().normalize();
    }
    public static void require(boolean condition, String reason) throws IOException { if (!condition) throw new IOException(reason); }
}
