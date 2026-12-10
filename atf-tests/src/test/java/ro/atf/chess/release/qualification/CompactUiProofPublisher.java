package ro.atf.chess.release.qualification;

import atf.reporting.configuration.AtfReportConfigurationLoader;
import atf.reporting.contract.AtfAssertion;
import atf.reporting.contract.AtfReportStatus;
import atf.reporting.extent.session.ExtentReportSession;
import atf.reporting.model.ReportField;
import atf.reporting.model.ReportObservation;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import ro.atf.chess.release.ReleaseEvidence;
import ro.atf.chess.release.qualification.UiPromotionEvidence;

/** Renders original compact browser observations; it never runs or invents a UI journey. */
public final class CompactUiProofPublisher {
    private CompactUiProofPublisher() { }
    public static void main(String[] args) throws Exception {
        if(args.length!=7) throw new IllegalArgumentException("version commit APK run raw-root bundle extent");
        Path apk=Path.of(args[2]);
        publish(new ReleaseEvidence.Candidate(args[0],args[1],Files.size(apk),ReleaseEvidence.digest(apk)),
                args[3],Path.of(args[4]),Path.of(args[5]),Path.of(args[6]));
    }
    static void publish(ReleaseEvidence.Candidate candidate,String run,Path raw,Path bundle,Path output) throws Exception {
        if(Files.exists(output)) throw new IllegalArgumentException("Use a fresh UI report");
        var views=UiPromotionEvidence.read("web-compact",candidate,run,raw,bundle);
        try(var session=new ExtentReportSession(output,AtfReportConfigurationLoader.load().reportingSettings());
            var scenario=session.startScenario("CompactUiProof","Compact browser menu, game, opening and review",List.of("ui","web"));
            var phase=scenario.startPhase("TEST BODY")) {
            for(var view:views) {
                var identity=new ArrayList<ReportField>();
                identity.add(new ReportField("Phase",view.phase()));
                view.identity().entrySet().stream().filter(e->!e.getKey().equals("PHASE")).sorted(java.util.Map.Entry.comparingByKey())
                        .forEach(e->identity.add(new ReportField(e.getKey(),e.getValue())));
                phase.observation(new ReportObservation("Original browser execution",identity,List.of(),List.of()));
                try(var step=phase.startAssertionStep(view.phase())) {
                    step.assertions(view.rows().stream().map(row->new AtfAssertion(row.get(0),row.get(1),row.get(2),true)).toList());
                    step.complete(AtfReportStatus.PASS);
                }
                for(Path png:view.frames()) try(var step=phase.startRequest("Browser driver","UI",png.getFileName().toString())) {
                    step.screenshot(png.getFileName().toString(),Base64.getEncoder().encodeToString(Files.readAllBytes(png)));
                    step.complete(AtfReportStatus.PASS);
                }
            }
            phase.complete(AtfReportStatus.PASS);scenario.complete(AtfReportStatus.PASS);
        }
        UiPromotionEvidence.verify("web-compact",candidate,run,raw,output,bundle);
    }
}
