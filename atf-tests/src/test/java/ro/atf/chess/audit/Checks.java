package ro.atf.chess.audit;

import atf.reporting.contract.AtfAssertion;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.function.Executable;
import org.opentest4j.AssertionFailedError;

public class Checks {
    private final List<AtfAssertion> rows = new ArrayList<>();
    public record Evidence(String title, String content) { }
    private final List<Evidence> evidence = new ArrayList<>();

    /** Full original evidence is separate from the intentionally abbreviated assertion preview. */
    public void evidence(String title, String content) {
        if(title==null||title.isBlank()||content==null||content.length()>8*1_048_576)
            throw new IllegalArgumentException("Invalid or oversized component evidence");
        evidence.add(new Evidence(title,content));
    }
    public List<Evidence> evidence() { return List.copyOf(evidence); }

    public void same(String name, Object expected, Object actual) {
        try {
            Assertions.assertEquals(expected, actual, name);
            rows.add(new AtfAssertion(name, String.valueOf(expected), String.valueOf(actual), true));
        } catch (AssertionFailedError failure) {
            rows.add(new AtfAssertion(name, String.valueOf(expected), String.valueOf(actual), false));
            throw failure;
        }
    }

    public void rejects(String name, Class<? extends Throwable> type, Executable operation) {
        try {
            var observed = Assertions.assertThrows(type, operation, name);
            rows.add(new AtfAssertion(name, type.getName(), observed.getClass().getName(), true));
        } catch (AssertionFailedError failure) {
            String actual = failure.getCause() == null ? "No exception" : failure.getCause().getClass().getName();
            rows.add(new AtfAssertion(name, type.getName(), actual, false));
            throw failure;
        }
    }

    public int size() { return rows.size(); }

    /** Preserve an assertion verdict produced by a native runner, without reinterpreting its display text. */
    public void observed(String name, String expected, String actual, boolean passed) {
        rows.add(new AtfAssertion(name, expected, actual, passed));
        Assertions.assertTrue(passed, name);
    }

    public boolean failedSince(int first) { return rows.subList(first, rows.size()).stream().anyMatch(row -> !row.passed()); }

    public List<AtfAssertion> rows() { return List.copyOf(rows); }
}
