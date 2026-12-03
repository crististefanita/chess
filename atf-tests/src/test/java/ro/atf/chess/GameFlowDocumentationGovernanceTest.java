package ro.atf.chess;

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
    private static final Pattern EVIDENCE = Pattern.compile(
            "(?ms)^<!-- chess-pair: example -->\\R```text\\R(new-game\\R.*?)^```\\h*$");
    private static final Set<String> COMPARISONS = Set.of("same", "rejects");
    private static final Set<String> EXCLUDED = Set.of("governance", "benchmark", "e2e");

    private record Proof(String step, String selector, String comparison) { }

    @Test void theGuideNamesFourIndependentAuditedComparisons(Checks check) throws IOException {
        var root = ProjectRoot.locate();
        var proofs = readProofs(root);
        check.same("The guide puts the four independent game checks in player order",
                List.of("new-game", "saved-games", "finished-games", "game-review"),
                proofs.stream().map(Proof::step).toList());
        check.same("Each step selects a different component method", 4L,
                proofs.stream().map(Proof::selector).distinct().count());
        for (var proof : proofs) {
            check.same(proof.step() + " names one comparison within its exact JVM test body",
                    1L, documentedComparisons(root, proof));
        }
    }

    @Test void rejectsARetiredSelectorAndALabelBorrowedFromAnotherStep(Checks check) throws IOException {
        var root = ProjectRoot.locate();
        var proofs = readProofs(root);
        var first = proofs.getFirst();
        var stale = new Proof(first.step(), first.selector().replace("#", "#retired"), first.comparison());
        check.rejects("A retired method is a broken executable reference", IOException.class,
                () -> documentedComparisons(root, stale));
        var finished = proofs.get(2);
        var borrowed = new Proof(finished.step(), finished.selector(), proofs.getLast().comparison());
        check.same("A valid Extent label in another method of the same class cannot qualify this step",
                0L, documentedComparisons(root, borrowed));
    }

    private static List<Proof> readProofs(Path root) throws IOException {
        var block = EVIDENCE.matcher(Files.readString(root.resolve("docs/board/README.md")));
        if (!block.find()) throw new IOException("Missing shared game flow evidence in the board guide");
        String body = block.group(1).strip();
        if (block.find()) throw new IOException("Multiple game flow evidence blocks in the board guide");
        var proofs = new ArrayList<Proof>();
        for (String item : body.split("\\R\\h*\\R")) {
            var fields = item.lines().toList();
            if (fields.size() != 3 || fields.stream().anyMatch(String::isBlank)) {
                throw new IOException("A game flow entry needs one step, selector and Extent comparison");
            }
            proofs.add(new Proof(fields.get(0), fields.get(1), fields.get(2)));
        }
        return List.copyOf(proofs);
    }

    private static long documentedComparisons(Path root, Proof proof) throws IOException {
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
            return comparisonLabels(declaration, receiver).stream().filter(proof.comparison()::equals).count();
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
