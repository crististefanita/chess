package ro.atf.chess.android.evidence;

import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.testsupport.ProjectRoot;
import atf.testkit.AtfComponentTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

@AtfComponentTest
@ExtendWith(ExtentAudit.class)
class AndroidNativeRunIdentityTest {
    @TempDir Path work;

    @Test void signedScopesShareOnlyAnExplicitValidatedRunAndStandaloneProbesStayFresh(Checks c) throws Exception {
        var helper = ProjectRoot.locate().resolve("scripts/AndroidRunIdentity.ps1");
        var script = work.resolve("identity.ps1");
        Files.writeString(script, """
                $ErrorActionPreference='Stop'
                [Console]::OutputEncoding=[Text.UTF8Encoding]::new($false)
                . '%s'
                $first=Get-ChessNativeRunId -QualificationRunId ''
                $second=Get-ChessNativeRunId
                $same='0123456789abcdef0123456789abcdef'
                $rejected=$false
                try { Get-ChessNativeRunId -QualificationRunId 'invalid' | Out-Null } catch { $rejected=$true }
                [ordered]@{first=$first;second=$second;shared1=(Get-ChessNativeRunId -QualificationRunId $same);shared2=(Get-ChessNativeRunId -QualificationRunId $same);rejected=$rejected}|ConvertTo-Json -Compress
                """.formatted(helper.toString().replace("'", "''")));
        var out = work.resolve("stdout.txt"); var error = work.resolve("stderr.txt");
        var process = new ProcessBuilder(System.getProperty("chess.pwsh", "pwsh"), "-NoProfile", "-NonInteractive", "-File", script.toString())
                .redirectOutput(out.toFile()).redirectError(error.toFile()).start();
        boolean ended = process.waitFor(30, TimeUnit.SECONDS);
        if (!ended) process.destroyForcibly();
        c.same("The real PowerShell identity helper terminates", true, ended);
        c.same("The helper exits successfully", 0, process.exitValue());
        var result = new ObjectMapper().readTree(Files.readString(out));
        c.same("Unbound probes retain distinct fresh identities", true, result.path("first").asText().matches("[a-f0-9]{32}")
                && result.path("second").asText().matches("[a-f0-9]{32}") && !result.path("first").equals(result.path("second")));
        c.same("All explicitly qualified scopes can use the same original run", "0123456789abcdef0123456789abcdef", result.path("shared1").asText());
        c.same("The same supplied identity is preserved without rewriting receipts", result.path("shared1"), result.path("shared2"));
        c.same("Malformed explicit identities fail before instrumentation", true, result.path("rejected").asBoolean());
        String runner = Files.readString(ProjectRoot.locate().resolve("scripts/run-android-sanity.ps1"));
        c.same("All three qualified native scope owners call the tested helper", 3,
                runner.split(java.util.regex.Pattern.quote("Get-ChessNativeRunId -QualificationRunId $QualificationRunId"), -1).length - 1);
        c.evidence("Original helper output", Files.readString(out));
    }
}
