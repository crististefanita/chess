package ro.atf.chess.governance.documentation;

import ro.atf.chess.testsupport.ProjectRoot;
import atf.governance.jvm.JavaSourceFacts;
import atf.testkit.AtfComponentTest;
import com.sun.source.tree.ClassTree;
import com.sun.source.tree.IdentifierTree;
import com.sun.source.tree.LiteralTree;
import com.sun.source.tree.MemberSelectTree;
import com.sun.source.tree.MethodInvocationTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.util.TreeScanner;
import java.io.IOException;
import java.lang.reflect.AnnotatedElement;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.platform.commons.JUnitException;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import static org.junit.platform.engine.discovery.DiscoverySelectors.selectMethod;

@AtfComponentTest
@Tag("governance")
@ExtendWith(ExtentAudit.class)
class GameFlowDocumentationGovernanceTest {
    private static final Set<String> COMPARISONS = Set.of("same", "rejects");
    private static final Set<String> EXCLUDED = Set.of("governance", "benchmark", "e2e");

    private record Proof(String step, String selector, List<String> comparisons) { }

    @Test void theGuideNamesFourIndependentAuditedComparisons(Checks check) throws IOException {
        var root = ProjectRoot.locate();
        var guide = root.resolve("docs/board/README.md");
        String lf = String.join("\n", Files.readAllLines(guide));
        var proofs = parseProofs(guide, lf, "new-game");
        check.same("LF and CRLF preserve exactly the same evidence records",
                proofs, parseProofs(guide, lf.replace("\n", "\r\n"), "new-game"));
        check.rejects("A blank line between the step and selector breaks the record", IOException.class,
                () -> parseProofs(guide, lf.replace("new-game\n", "new-game\n\n"), "new-game"));
        check.same("The guide puts the four independent game checks in player order",
                List.of("new-game", "saved-games", "finished-games", "game-review"),
                proofs.stream().map(Proof::step).toList());
        check.same("Each step selects a different component method", 4L,
                proofs.stream().map(Proof::selector).distinct().count());
        for (var proof : proofs) {
            check.same(proof.step() + " names one comparison within its exact JVM test body",
                    List.of(1L), documentedComparisons(root, proof));
        }
    }

    @Test void thePuzzleGuideNamesTheSmallHintAndNextComparisons(Checks check) throws IOException {
        var root = ProjectRoot.locate();
        var proofs = readProofs(root.resolve("docs/board/README.md"), "puzzles");
        check.same("The puzzle guide maps restore, hint actions, hint cues and Next in order",
                List.of("puzzles", "hint-levels", "hint-squares", "next-puzzle"), proofs.stream().map(Proof::step).toList());
        check.same("Each puzzle step selects a different JVM method", 4L,
                proofs.stream().map(Proof::selector).distinct().count());
        check.same("The guide retains both sides of the hint and Next boundaries",
                List.of(2, 3, 2, 3), proofs.stream().map(proof -> proof.comparisons().size()).toList());
        for (var proof : proofs) {
            check.same(proof.step() + " names each comparison once in its exact JVM test body",
                    java.util.Collections.nCopies(proof.comparisons().size(), 1L), documentedComparisons(root, proof));
        }
    }

    @Test void theOpeningGuideNamesTheSmallHintAndReplayComparisons(Checks check) throws IOException {
        var root = ProjectRoot.locate();
        var proofs = readProofs(root.resolve("docs/board/openings.md"), "opening-lesson");
        check.same("The opening guide maps entry, the lesson hint and replay in order",
                List.of("opening-lesson", "lesson-hint", "lesson-replay"), proofs.stream().map(Proof::step).toList());
        check.same("Each opening step selects a different JVM method", 3L,
                proofs.stream().map(Proof::selector).distinct().count());
        check.same("The opening guide retains the move, cue and replay boundaries",
                List.of(3, 2, 4), proofs.stream().map(proof -> proof.comparisons().size()).toList());
        for (var proof : proofs) {
            check.same(proof.step() + " names each comparison once in its exact JVM test body",
                    java.util.Collections.nCopies(proof.comparisons().size(), 1L), documentedComparisons(root, proof));
        }
    }

    @Test void theAnalysisBoardGuideKeepsHistoryLegalitySlotsAndWebReturnAuditable(Checks check) throws IOException {
        var root = ProjectRoot.locate();
        var proofs = readProofs(root.resolve("docs/board/README.md"), "analysis-history");
        check.same("The analysis journey tracks history, terminal legality, slot capacity and Web return",
                List.of("analysis-history", "terminal-study", "save-study", "study-web-return"),
                proofs.stream().map(Proof::step).toList());
        check.same("Each step selects a different component method", 4L,
                proofs.stream().map(Proof::selector).distinct().count());
        check.same("Both sides of the analysis boundaries remain visible", List.of(3, 3, 2, 1),
                proofs.stream().map(proof -> proof.comparisons().size()).toList());
        for (var proof : proofs) {
            check.same(proof.step() + " names each assertion once in its exact JVM component",
                    java.util.Collections.nCopies(proof.comparisons().size(), 1L), documentedComparisons(root, proof));
        }
    }

    @Test void rejectsARetiredSelectorAndALabelBorrowedFromAnotherStep(Checks check) throws IOException {
        var root = ProjectRoot.locate();
        var proofs = readProofs(root.resolve("docs/board/README.md"), "new-game");
        var first = proofs.getFirst();
        var stale = new Proof(first.step(), first.selector().replace("#", "#retired"), first.comparisons());
        check.rejects("A retired method is a broken executable reference", IOException.class,
                () -> documentedComparisons(root, stale));
        var finished = proofs.get(2);
        var borrowed = new Proof(finished.step(), finished.selector(), proofs.getLast().comparisons());
        check.same("A valid Extent label in another method of the same class cannot qualify this step",
                List.of(0L), documentedComparisons(root, borrowed));
        var puzzles = readProofs(root.resolve("docs/board/README.md"), "puzzles");
        var hint = puzzles.get(1);
        var wrongHint = new Proof(hint.step(), hint.selector(),
                List.of(hint.comparisons().getFirst(), puzzles.get(2).comparisons().getFirst()));
        check.same("A valid first hint comparison cannot mask a label from another method",
                List.of(1L, 0L), documentedComparisons(root, wrongHint));
    }

    private static List<Proof> readProofs(Path guide, String firstStep) throws IOException {
        return parseProofs(guide, Files.readString(guide), firstStep);
    }

    private static List<Proof> parseProofs(Path guide, String source, String firstStep) throws IOException {
        var evidence = Pattern.compile("(?ms)^<!-- chess-pair: example -->\\R```text\\R("
                + Pattern.quote(firstStep) + "\\R.*?)^```\\h*$");
        var block = evidence.matcher(String.join("\n", source.lines().toList()));
        if (!block.find()) throw new IOException("Missing shared evidence for " + firstStep + " in " + guide);
        String body = block.group(1).strip();
        if (block.find()) throw new IOException("Multiple evidence blocks for " + firstStep + " in " + guide);
        var proofs = new ArrayList<Proof>();
        for (String item : body.split("\\r?\\n\\h*\\r?\\n")) {
            var fields = item.lines().toList();
            if (fields.size() < 3 || fields.stream().anyMatch(String::isBlank)) {
                throw new IOException("A flow entry needs one step, one selector and at least one Extent comparison");
            }
            var comparisons = fields.subList(2, fields.size());
            if (Set.copyOf(comparisons).size() != comparisons.size()) {
                throw new IOException("Duplicate Extent comparison in " + fields.getFirst());
            }
            proofs.add(new Proof(fields.getFirst(), fields.get(1), List.copyOf(comparisons)));
        }
        return List.copyOf(proofs);
    }

    private static List<Long> documentedComparisons(Path root, Proof proof) throws IOException {
        try {
            var method = selectMethod(proof.selector()).getJavaMethod();
            var owner = method.getDeclaringClass();
            if (!method.isAnnotationPresent(Test.class) || !owner.isAnnotationPresent(AtfComponentTest.class)
                    || unavailable(owner) || unavailable(method)
                    || !proof.selector().equals(owner.getName() + "#" + method.getName()
                            + "(" + checksParameter(method.getParameterTypes()) + ")")
                    || Arrays.stream(owner.getAnnotationsByType(ExtendWith.class)).flatMap(extension -> Arrays.stream(extension.value()))
                            .noneMatch(ExtentAudit.class::isAssignableFrom)) {
                throw new IOException("Expected an independently audited JVM component for " + proof.step());
            }
            var source = root.resolve("atf-tests/src/test/java").resolve(owner.getName().replace('.', '/') + ".java");
            var facts = JavaSourceFacts.parse(Files.readString(source));
            var declarations = facts.tree().getTypeDecls().stream().filter(ClassTree.class::isInstance)
                    .map(ClassTree.class::cast).filter(type -> type.getSimpleName().contentEquals(owner.getSimpleName()))
                    .flatMap(type -> type.getMembers().stream()).filter(MethodTree.class::isInstance).map(MethodTree.class::cast)
                    .filter(tree -> tree.getName().contentEquals(method.getName())).toList();
            if (declarations.size() != 1) throw new IOException("Expected one method body for " + proof.step());
            var declaration = declarations.getFirst();
            String receiver = declaration.getParameters().getFirst().getName().toString();
            var labels = comparisonLabels(declaration, receiver);
            return proof.comparisons().stream().map(label -> labels.stream().filter(label::equals).count()).toList();
        } catch (JUnitException invalid) {
            throw new IOException("Invalid JUnit selector for " + proof.step() + ": " + proof.selector(), invalid);
        }
    }

    private static String checksParameter(Class<?>[] parameters) {
        return parameters.length == 1 && Checks.class.isAssignableFrom(parameters[0]) ? parameters[0].getName() : "";
    }

    private static boolean unavailable(AnnotatedElement element) {
        return element.isAnnotationPresent(Disabled.class)
                || Arrays.stream(element.getAnnotationsByType(Tag.class)).anyMatch(tag -> EXCLUDED.contains(tag.value()))
                || Arrays.stream(element.getDeclaredAnnotations()).anyMatch(annotation ->
                        annotation.annotationType().getPackageName().equals("org.junit.jupiter.api.condition"));
    }

    private static List<String> comparisonLabels(MethodTree declaration, String receiver) {
        var labels = new ArrayList<String>();
        new TreeScanner<Void, Void>() {
            @Override public Void visitMethodInvocation(MethodInvocationTree invocation, Void unused) {
                if (invocation.getMethodSelect() instanceof MemberSelectTree call
                        && call.getExpression() instanceof IdentifierTree parameter && parameter.getName().contentEquals(receiver)
                        && COMPARISONS.contains(call.getIdentifier().toString()) && !invocation.getArguments().isEmpty()
                        && invocation.getArguments().getFirst() instanceof LiteralTree literal && literal.getValue() instanceof String label) {
                    labels.add(label);
                }
                return super.visitMethodInvocation(invocation, unused);
            }
        }.scan(declaration.getBody(), null);
        return labels;
    }
}
