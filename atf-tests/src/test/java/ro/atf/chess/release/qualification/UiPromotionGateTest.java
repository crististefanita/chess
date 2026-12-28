package ro.atf.chess.release.qualification;

import ro.atf.chess.release.qualification.GovernancePreflight;
import ro.atf.chess.audit.Checks;
import ro.atf.chess.audit.ExtentAudit;
import ro.atf.chess.android.evidence.AndroidReceiptTest;
import ro.atf.chess.android.evidence.AndroidSanityPublication;
import ro.atf.chess.release.policy.ReleaseGovernanceTest;
import ro.atf.chess.testsupport.ProjectRoot;
import ro.atf.chess.release.rag.ReleaseRag;
import ro.atf.chess.release.qualification.PromotionQualification;
import ro.atf.chess.release.qualification.UiPromotionEvidence;
import atf.reporting.configuration.AtfReportConfigurationLoader;
import atf.reporting.configuration.ReportEnvironmentField;
import atf.reporting.configuration.ReportEnvironmentSnapshot;
import atf.reporting.contract.AtfAssertion;
import atf.reporting.contract.AtfReportStatus;
import atf.reporting.extent.session.ExtentReportSession;
import atf.testkit.AtfComponentTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import ro.atf.chess.release.*;

/** Synthetic receipts test admission policy, not actual device or browser rendering. */
@AtfComponentTest @Tag("governance") @ExtendWith(ExtentAudit.class)
class UiPromotionGateTest {
    private static final String RUN="3".repeat(32), PREFLIGHT="4".repeat(32), MARK="INSTRUMENTATION_RESULT: ";
    private static final String ANDROID="android/app/src/main/java/ro/atf/chess/android/board/BoardView.java";
    private static final String WEB="web/src/main/web/app.js";
    private final ObjectMapper json=new ObjectMapper();
    @TempDir Path folder;
    private Path checkout,apk,request,components,componentExtent,nativeRoot,nativeExtent,gov;
    private String base,commit; private ReleaseEvidence.Candidate candidate;
    private ObjectNode data; private int color=1;

    @Test void toolingDiffQualifiesWithoutAdditionalUiAndRagCannotGrantAdmission(Checks check)throws Exception {
        fixture("release-tools/README.md");
        var result=verify();
        check.same("A real clean tooling diff requires no supplemental UI",List.of(),result.requiredUi());
        check.same("The reviewed commit, base and run survive qualification",List.of(commit,base,RUN),List.of(result.source(),result.base(),result.runId()));
        ReleaseGate.main(new String[]{"qualification","0.1.0",commit,apk.toString(),request.toString()});
        check.same("A separate CLI process accepts the no-UI request",0,cli(check,"no-ui"));
        check.same("The actual CLI accepted the no-UI control",1,result.components());
        check.same("Unmapped RAG guidance stays advisory",List.of("new/advisory-path"),ReleaseRag.inspect(checkout,List.of("new/advisory-path")).needsReview());
        check.evidence("Synthetic promotion control",Files.readString(request));
    }

    @Test void promotionRejectsAGovernanceReportFromAnotherPreflightRun(Checks check)throws Exception {
        fixture("release-tools/README.md");
        check.same("The clean candidate qualifies with the original governance reports",commit,verify().source());
        Path extentXml=gov.resolve("TEST-"+GovernancePreflight.receiptClass("ExtentGovernanceTest")+".xml");
        String original=Files.readString(extentXml);
        Files.writeString(extentXml,original.replace(PREFLIGHT,RUN));
        check.same("Promotion refuses a passing preflight report from another invocation",
                "Governance report differs from the preflight run receipt: ExtentGovernanceTest",
                org.junit.jupiter.api.Assertions.assertThrows(IOException.class,this::verify).getMessage());
        Files.writeString(extentXml,original);
        check.same("Restoring the original report restores admission",commit,verify().source());
    }
    @Test void scopePolicyUsesActualUiOwnersAndKeepsNonUiChangesFree(Checks check) {
        check.same("Android UI needs compact analysis and replay",List.of("analysis-compact","replay-compact"),PromotionQualification.requiredUi(List.of(ANDROID)));
        check.same("Web UI needs browser compact evidence",List.of("web-compact"),PromotionQualification.requiredUi(List.of(WEB)));
        check.same("Shared layout affects both surfaces",List.of("analysis-compact","replay-compact","web-compact"),PromotionQualification.requiredUi(List.of("chess-core/src/main/java/ro/atf/chess/review/layout/GameReviewLayout.java")));
        check.same("Docs, tests and engine adapter alone do not require supplemental UI",List.of(),PromotionQualification.requiredUi(List.of("docs/testing/README.md","atf-tests/src/test/java/ExampleTest.java","android/app/src/main/java/ro/atf/chess/android/AndroidStockfish.java")));
    }
    @Test void androidDiffCannotOmitEitherScopeOrOneLocale(Checks check)throws Exception {
        fixture(ANDROID);
        check.rejects("Missing UI scopes block promotion",IOException.class,this::verify);
        check.same("A separate CLI process rejects absent mandatory UI",true,cli(check,"missing-ui")!=0);
        addNative("replay-compact");
        check.rejects("One complete scope cannot replace compact analysis",IOException.class,this::verify);
        Path analysis=addNative("analysis-compact");
        Files.move(analysis.resolve("analysis-compact-restore-en"),folder.resolve("withheld-locale"));
        check.rejects("An absent English restart phase blocks promotion",IOException.class,this::verify);
    }
    @Test void completeNativeProofsQualifyTheReviewedAndroidDiff(Checks check)throws Exception {
        fixture(ANDROID);addNative("analysis-compact");addNative("replay-compact");
        check.same("Both locale/restart proofs qualify",List.of("analysis-compact","replay-compact"),verify().requiredUi());
    }
    @Test void api28FullPhysicalRasterQualifiesWithoutChangingOriginalPngs(Checks check)throws Exception {
        fixture(ANDROID);addNative("analysis-compact");addNative("replay-compact");
        nativeGeometry(28,1080,1920,"screencap-full",1080,1920);
        var policy=new ro.atf.chess.capture.ScreenCaptureGeometry(720,1280,1080,1920);
        check.same("The native API 28 policy requires the complete physical framebuffer",true,policy.accepts(28,1080,1920)&&!policy.accepts(28,720,1280));
        var before=captureHashes();
        check.same("Both compact scopes admit complete physical frames",List.of("analysis-compact","replay-compact"),verify().requiredUi());
        check.same("Publishing and qualifying leave every original PNG byte unchanged",before,captureHashes());
        check.evidence("Original physical-frame receipt",Files.readString(folder.resolve("replay-compact/replay-compact-ro/replay-compact-ro.txt")));
    }
    @Test void cropsAndForeignNativeProfilesRemainRejectedWithCoherentHashes(Checks check)throws Exception {
        fixture(ANDROID);addNative("analysis-compact");addNative("replay-compact");
        // Each publisher and hash is regenerated, so a stale digest cannot mask the geometry cause.
        for(int[] size:List.of(new int[]{720,1280},new int[]{1080,1919},new int[]{1920,1080})) {
            nativeGeometry(28,1080,1920,"screencap-full",size[0],size[1]);
            rejectsGeometry(check,"A crop, truncated frame or rotated raster is rejected", "UI PNG dimensions differ");
        }
        nativeGeometry(28,1080,1900,"screencap-full",1080,1900);
        rejectsGeometry(check,"A physical display with a foreign aspect ratio is rejected","foreign aspect ratio");
        nativeGeometry(28,1080,1920,"ui-automation",1080,1920);
        rejectsGeometry(check,"A cropped API 28 capture cannot claim UI Automation","UI capture mode differs");
        nativeGeometry(29,1080,1920,"screencap-full",1080,1920);
        rejectsGeometry(check,"Another API cannot opt into the Android 9 workaround","UI capture mode differs");
        nativeGeometry(29,1080,1920,"ui-automation",1080,1920);
        rejectsGeometry(check,"Other APIs must retain their logical capture raster","UI PNG dimensions differ");
        nativeGeometry(29,1080,1920,"ui-automation",720,1280);
        check.same("The ordinary logical screenshot remains accepted outside API 28",2,verify().requiredUi().size());
    }
    @Test void physicalProfileMustBeCompleteUniqueConsistentAndRendered(Checks check)throws Exception {
        fixture(ANDROID);addNative("analysis-compact");Path raw=addNative("replay-compact");
        nativeGeometry(28,1080,1920,"screencap-full",1080,1920);
        Path receipt=raw.resolve("replay-compact-en/replay-compact-en.txt");String source=Files.readString(receipt);
        for(String changed:List.of(source.replace(MARK+"replayPhysicalWidth=1080\n",""),source+MARK+"replayPhysicalWidth=1080\n",
                source.replace("replayPhysicalWidth=1080","replayPhysicalWidth=-1080"),
                source.replace("replayPhysicalWidth=1080","replayPhysicalWidth=999999999999"),
                source.replace("replayWidth=720","replayWidth=1080"))) {
            Files.writeString(receipt,changed);rehash(receipt);
            if(changed.contains(MARK+"replayWidth=1080\n"))
                check.rejects("The original publisher also rejects a foreign logical profile",org.opentest4j.AssertionFailedError.class,()->republish("replay-compact"));
            else republish("replay-compact");
            check.rejects("Absent, duplicate, malformed or foreign logical geometry blocks admission",IOException.class,this::verify);
        }
        Files.writeString(receipt,source);rehash(receipt);republish("replay-compact");
        check.same("Restoring the bound physical receipt restores qualification",2,verify().requiredUi().size());
        Path html=raw.resolve("android-replay-compact.html");String rendered=Files.readString(html);
        Files.writeString(html,rendered.replace("1080x1920","720x1280"));
        check.rejects("Extent cannot render a different physical profile",IOException.class,this::verify);
        Files.writeString(html,rendered);
        var before=captureHashes();
        nativePhaseGeometry(raw.resolve("replay-compact-en"),28,1440,2560,"screencap-full",1440,2560);
        republish("replay-compact");
        rejectsGeometry(check,"Locale phases from different physical profiles cannot be combined","different devices/APIs/capture profiles");
        check.same("The other scope's original captures were not changed",before.entrySet().stream().filter(e->e.getKey().startsWith("analysis-compact/")).toList(),
                captureHashes().entrySet().stream().filter(e->e.getKey().startsWith("analysis-compact/")).toList());
    }
    @Test void nativeSourceApkRunCountsAndFailureCannotBeReassigned(Checks check)throws Exception {
        fixture(ANDROID);Path raw=addNative("replay-compact");addNative("analysis-compact");
        check.same("The unmodified source/APK/run/count control qualifies",2,verify().requiredUi().size());
        Path manifest=raw.resolve("replay-compact-en/execution.json");String original=Files.readString(manifest);
        for(String field:List.of("sourceCommit","apkSha256","runId","assertions","status")) {
            var changed=(ObjectNode)json.readTree(original);
            if(field.equals("assertions"))changed.put(field,999);else changed.put(field,"foreign");
            Files.writeString(manifest,changed.toString());
            check.rejects("Foreign or forged native "+field+" blocks promotion",IOException.class,this::verify);
        }
        Files.writeString(manifest,original);check.same("The restored receipt qualifies",2,verify().requiredUi().size());
    }
    @Test void rawAndRenderedCapturesCannotBeSubstituted(Checks check)throws Exception {
        fixture(ANDROID);Path raw=addNative("replay-compact");addNative("analysis-compact");
        check.same("The unmodified captures qualify",2,verify().requiredUi().size());
        Path frame=raw.resolve("replay-compact-en/opening-theory.png");byte[] original=Files.readAllBytes(frame);png(frame,720,1280);
        check.rejects("A substituted raw PNG blocks promotion",IOException.class,this::verify);Files.write(frame,original);
        Path html=raw.resolve("android-replay-compact.html");String source=Files.readString(html);
        String first=Base64.getEncoder().encodeToString(Files.readAllBytes(raw.resolve("replay-compact-ro/opening-theory.png")));
        Files.writeString(html,source.replace(first,Base64.getEncoder().encodeToString(original)));
        check.rejects("A substituted embedded PNG blocks promotion",IOException.class,this::verify);
        Files.writeString(html,source.replace("atf-ui-assertions","omitted-assertions"));
        check.rejects("An otherwise passing compact report without assertion results blocks promotion",IOException.class,this::verify);
        Files.writeString(html,source);check.same("Original raw and rendered captures agree",2,verify().requiredUi().size());
    }
    @Test void nativeScalarArraysReconcileWithoutAcceptingChangedValues(Checks check) throws Exception {
        fixture(ANDROID);Path raw=addNative("replay-compact");addNative("analysis-compact");
        Path receipt=raw.resolve("replay-compact-ro/replay-compact-ro.txt");
        String original=Files.readString(receipt);
        String structured=original.replace("\ttrue\ttrue\ttrue", "\t[3, true, false]\t[3, true, false]\ttrue");
        Files.writeString(receipt,structured);rehash(receipt);republish("replay-compact");
        check.same("Original JSON scalar arrays reconcile with ATF's compact preview",2,verify().requiredUi().size());
        Path html=raw.resolve("android-replay-compact.html");String rendered=Files.readString(html);
        Files.writeString(html,rendered.replace("[3,true,false]","[3,true,true]"));
        check.rejects("Changing a scalar cannot be hidden as formatting",IOException.class,this::verify);
        Files.writeString(html,rendered);
        String text=original.replace("\ttrue\ttrue\ttrue", "\t[a, b]\t[a, b]\ttrue");
        Files.writeString(receipt,text);rehash(receipt);republish("replay-compact");
        check.same("A non-JSON array-like text retains exact spacing",2,verify().requiredUi().size());
        rendered=Files.readString(html);Files.writeString(html,rendered.replace("[a, b]","[a,b]"));
        check.rejects("Free-text whitespace is not treated as JSON formatting",IOException.class,this::verify);
    }
    @Test void compactAnalysisAdmissionKeepsTheNativeObservationSequence(Checks check) throws Exception {
        fixture(ANDROID);Path analysis=addNative("analysis-compact");addNative("replay-compact");
        check.same("The original preparation and restart sequence qualifies",2,verify().requiredUi().size());
        Path receipt=analysis.resolve("analysis-compact-prepare-ro/analysis-compact-prepare-ro.txt");
        String original=Files.readString(receipt);
        String geometry="The compact game uses the largest available square with the meter and history controls visible";
        String historical="The saved game opens analysis at the selected historical position";
        String changed=original.replace(geometry,"TEMP_NATIVE_ROW").replace(historical,geometry).replace("TEMP_NATIVE_ROW",historical);
        Files.writeString(receipt,changed);rehash(receipt);republish("analysis-compact");
        check.rejects("Even passing, rehashed and republished rows cannot exchange the observed native steps",IOException.class,this::verify);
        Files.writeString(receipt,original);rehash(receipt);republish("analysis-compact");
        check.same("Restoring the original native order restores admission",2,verify().requiredUi().size());
    }
    @Test void profileAndRawAssertionsMustMatchTheRenderedReport(Checks check)throws Exception {
        fixture(ANDROID);Path raw=addNative("replay-compact");addNative("analysis-compact");
        check.same("The unmodified native rows and profile qualify",2,verify().requiredUi().size());
        Path receipt=raw.resolve("replay-compact-en/replay-compact-en.txt");String source=Files.readString(receipt);
        for(String changed:List.of(source.replace("replayFontScale=1.3","replayFontScale=1.0"),source.replace("\ttrue\ttrue\ttrue","\ttrue\tfalse\tfalse"),source.replace("runId="+RUN,"runId="+PREFLIGHT),source+MARK+"note=changed raw bytes\n")) {
            Files.writeString(receipt,changed);rehash(receipt);
            check.rejects("Wrong profile, failed row, foreign run or unrendered receipt hash blocks promotion",IOException.class,this::verify);
        }
        Files.writeString(receipt,source);rehash(receipt);check.same("Restored raw receipt qualifies",2,verify().requiredUi().size());
    }
    @Test void reviewedSourceCannotBeDirtyForeignOrUseAnEmptyDiff(Checks check)throws Exception {
        fixture("docs/guide.md");String original=Files.readString(request);
        check.same("The clean reviewed source qualifies",List.of(),verify().requiredUi());
        var qualified=candidate;candidate=new ReleaseEvidence.Candidate("0.1.0","0".repeat(40),Files.size(apk),ReleaseEvidence.digest(apk));
        check.rejects("Another producer cannot use these reviewed receipts",IOException.class,this::verify);candidate=qualified;
        data.put("reviewBase",commit);save();check.rejects("A self-base cannot hide UI changes",IOException.class,this::verify);
        Files.writeString(request,original);Files.writeString(checkout.resolve("untracked.txt"),"parallel work");
        check.rejects("An unreviewed working tree cannot be promoted",IOException.class,this::verify);
    }
    @Test void renamedUiFilesStillRequireTheirDeletedOwnerScope(Checks check)throws Exception {
        fixture(ANDROID,true);
        check.same("The fixture contains a pure, unchanged-content Git rename",true,
                git("diff","--find-renames=100%","--name-status",base,commit).startsWith("R100"));
        check.rejects("Renaming cannot erase the Android UI obligation",IOException.class,this::verify);
    }
    @Test void browserDiffRequiresBrowserProofAndExactBundle(Checks check)throws Exception {
        fixture(WEB);check.rejects("Native baseline cannot replace browser evidence",IOException.class,this::verify);
        Path bundle=addWeb();check.same("A bound browser receipt qualifies the Web diff",List.of("web-compact"),verify().requiredUi());
        Files.writeString(bundle.resolve("app.js"),"changed bytes");
        check.rejects("A different browser bundle blocks promotion",IOException.class,this::verify);
    }
    @Test void browserForeignRunAndOmittedObservationAreRejected(Checks check)throws Exception {
        fixture(WEB);addWeb();Path receipt=folder.resolve("web-ui/en.json");String source=Files.readString(receipt);
        check.same("The unmodified browser cohort qualifies",List.of("web-compact"),verify().requiredUi());
        var changed=(ObjectNode)json.readTree(source);changed.put("runId",PREFLIGHT);Files.writeString(receipt,changed.toString());
        check.rejects("A foreign browser execution blocks promotion",IOException.class,this::verify);
        changed=(ObjectNode)json.readTree(source);changed.withArray("observations").remove(0);Files.writeString(receipt,changed.toString());
        check.rejects("An omitted native browser observation blocks promotion",IOException.class,this::verify);
    }
    @Test void oldRawOnlyCommandsCannotPromoteAndExistingGuardsRemain(Checks check)throws Exception {
        fixture("docs/guide.md");
        check.rejects("The old qualification form cannot omit reviewed UI policy",IllegalArgumentException.class,()->ReleaseGate.main(new String[]{"qualification","0.1.0",commit,apk.toString(),components.toString(),componentExtent.toString(),nativeRoot.toString(),nativeExtent.toString()}));
        check.rejects("Publication cannot omit the promotion request",IllegalArgumentException.class,()->ReleaseGate.main(new String[]{"publication","0.1.0",commit,apk.toString(),commit,commit,"README","example/chess","url","AUTHENTICATED","200",apk.toString()}));
        Path old=Files.createDirectories(folder.resolve("legacy-control"));var legacy=new ReleaseGovernanceTest();legacy.folder=old;legacy.fixture();legacy.qualificationRequiresResultsInBothExtentReports(check);
    }
    @Test void authenticatedAdapterRequiresAdmissionBeforeNetworkUse(Checks check)throws Exception {
        String script=Files.readString(ProjectRoot.locate().resolve("release-tools/scripts/verify-authenticated-download.ps1"));
        check.same("The download adapter requires a promotion request",true,script.contains("[Parameter(Mandatory)][string]$PromotionRequest"));
        check.same("Qualification precedes credential or network use",true,script.indexOf("ReleaseGate qualification")<script.indexOf("git credential fill"));
        check.same("Final publication repeats the same request",true,script.contains("$download $PromotionRequest"));
        var hints=ReleaseRag.inspect(ProjectRoot.locate(),List.of("release-tools/src/main/java/ro/atf/chess/release/qualification/PromotionQualification.java"));
        check.same("Advisory guidance cites the owned gate contract",true,hints.citations().stream().anyMatch(c->c.path().equals("docs/testing/android/ui-promotion.md")));
    }
    @Test void requestCannotUseDuplicateKeysUnknownScopesOrAdvisoryWaivers(Checks check)throws Exception {
        fixture("docs/guide.md");check.same("The schema control qualifies",List.of(),verify().requiredUi());String original=Files.readString(request);
        String duplicate=original.replaceFirst("\"schema\"\\s*:\\s*1,","\"schema\":1,\"schema\":1,");
        check.same("Duplicate-key fixture retains the complete valid request",false,duplicate.equals(original));
        Files.writeString(request,duplicate);check.rejects("Duplicate YAML keys are rejected",IOException.class,this::verify);
        Files.writeString(request,original);data.put("schema",2);save();check.rejects("Unknown request schemas are rejected",IOException.class,this::verify);
        data.put("schema",1);data.put("ragApproved",true);save();check.rejects("RAG cannot grant a caller-supplied waiver",IOException.class,this::verify);
        data.remove("ragApproved");data.withObject("/ui").putObject("waive-all");save();check.rejects("Unknown UI scopes are rejected",IOException.class,this::verify);
    }

    private PromotionQualification.Result verify()throws IOException{return PromotionQualification.verify(candidate,apk,request);}
    private void fixture(String changed)throws Exception {
        fixture(changed,false);
    }
    private void fixture(String changed,boolean rename)throws Exception {
        checkout=Files.createDirectory(folder.resolve("checkout"));git("init","-q");git("config","user.email","fixture@example.invalid");git("config","user.name","Synthetic gate test");git("config","commit.gpgsign","false");
        Path file=checkout.resolve(changed);Files.createDirectories(file.getParent());Files.writeString(file,"before\n");git("add",".");git("commit","-qm","Baseline");base=git("rev-parse","HEAD").trim();
        Files.writeString(file,"after\n");git("add",".");git("commit","-qm","Candidate");commit=git("rev-parse","HEAD").trim();
        if(rename){base=commit;git("mv",changed,"moved.txt");git("commit","-qm","Move UI owner");commit=git("rev-parse","HEAD").trim();}
        apk=folder.resolve("ChessLab-0.1.0.apk");try(var zip=new ZipOutputStream(Files.newOutputStream(apk))){for(String name:List.of("AndroidManifest.xml","classes.dex")){zip.putNextEntry(new ZipEntry(name));zip.write(name.getBytes(java.nio.charset.StandardCharsets.UTF_8));zip.closeEntry();}}
        candidate=new ReleaseEvidence.Candidate("0.1.0",commit,Files.size(apk),ReleaseEvidence.digest(apk));
        components=Files.createDirectory(folder.resolve("components"));componentExtent=folder.resolve("components.html");
        String props="<property name=\"test\" value=\"ChessComponentSuite\"/><property name=\"chess.qualification.commit\" value=\""+commit+"\"/><property name=\"chess.qualification.runId\" value=\""+RUN+"\"/>";
        xml(components,"ro.atf.chess.suites.ChessComponentSuite",props,"");xml(components,"ro.atf.chess.ExampleTest",props,"<testcase classname=\"ro.atf.chess.ExampleTest\" name=\"recordsPosition\"/>");
        try(var session=new ExtentReportSession(componentExtent,AtfReportConfigurationLoader.load().reportingSettings())) {
            session.updateEnvironment(ReportEnvironmentSnapshot.builder().put(ReportEnvironmentField.PROFILE,"ChessComponentSuite").put(ReportEnvironmentField.SOURCE_BUILD,commit).put(ReportEnvironmentField.PRECONDITION,RUN).build());
            try(var scenario=session.startScenario("ExampleTest","recordsPosition",List.of("component"));var phase=scenario.startPhase("TEST BODY");var step=phase.startAssertionStep("Assertions")){step.assertions(List.of(new AtfAssertion("Synthetic position","e4","e4",true)));step.complete(AtfReportStatus.PASS);phase.complete(AtfReportStatus.PASS);scenario.complete(AtfReportStatus.PASS);}
        }
        nativeRoot=Files.createDirectory(folder.resolve("native"));AndroidSanityPublication.publishGameReview(AndroidReceiptTest.releaseReviewReceipt(nativeRoot,commit,candidate.apkSha256(),RUN));nativeExtent=nativeRoot.resolve("android-game-review.html");
        gov=Files.createDirectory(folder.resolve("governance"));governance();
        request=folder.resolve("promotion.yaml");data=json.createObjectNode();data.put("schema",1).put("checkout",checkout.toString()).put("reviewBase",base).put("governance",gov.toString()).put("preflightRunId",PREFLIGHT).put("components",components.toString()).put("componentExtent",componentExtent.toString()).put("nativeRun",nativeRoot.toString()).put("nativeExtent",nativeExtent.toString());data.putObject("ui");save();
    }
    private void governance()throws Exception {
        var suites=List.of("DocumentationGovernanceTest","ReleaseGovernanceTest","ExtentGovernanceTest","TestChangeReview");
        String props="<property name=\"chess.preflight.commit\" value=\""+commit+"\"/><property name=\"chess.preflight.runId\" value=\""+PREFLIGHT+"\"/>"
                +"<property name=\"test\" value=\""+String.join(",",suites)+"\"/>";
        for(String name:suites) {
            String type=GovernancePreflight.receiptClass(name),method=name.equals("TestChangeReview")?"verifiesReviewedChanges(Checks)":"syntheticControl";
            String marker=name.equals("TestChangeReview")?"<system-out>J7_TEST_CHANGES "+base+" "+commit+"</system-out>":"";
            xml(gov,type,props,"<testcase classname=\""+type+"\" name=\""+method+"\">"+marker+"</testcase>");
        }
        ReleaseGate.main(new String[]{"record-preflight",gov.toString(),checkout.toString(),base,PREFLIGHT});
    }
    private static void xml(Path root,String type,String props,String cases)throws IOException {
        Files.writeString(root.resolve("TEST-"+type+".xml"),"<testsuite name=\""+type+"\" tests=\""+(cases.isEmpty()?0:1)+"\" failures=\"0\" errors=\"0\" skipped=\"0\"><properties>"+props+"</properties>"+cases+"</testsuite>");
    }
    private Path addNative(String scope)throws Exception {
        Path root=Files.createDirectory(folder.resolve(scope));
        int pid=100;
        for(String locale:List.of("ro","en")) {
            if(scope.equals("replay-compact"))phase(root,"replay-compact-"+locale,locale,++pid,UiPromotionEvidence.REPLAY_CHECKS,List.of("opening-theory.png","review-why.png"));
            else for(boolean restore:List.of(false,true))phase(root,"analysis-compact-"+(restore?"restore-":"prepare-")+locale,locale,++pid,UiPromotionEvidence.analysisChecks(restore),restore?List.of("match-restored.png"):List.of("match-history-analysis.png","match-analysis.png"));
        }
        if(scope.equals("replay-compact"))AndroidSanityPublication.publishReplayCompact(root.resolve("replay-compact-ro/replay-compact-ro.txt"));
        else AndroidSanityPublication.publishCompactMatchAnalysis(root.resolve("analysis-compact-prepare-ro/analysis-compact-prepare-ro.txt"));
        data.withObject("/ui").putObject(scope).put("root",root.toString()).put("extent",root.resolve("android-"+scope+".html").toString());save();return root;
    }
    private void phase(Path root,String name,String locale,int pid,List<String> checks,List<String> frames)throws Exception {
        Path dir=Files.createDirectory(root.resolve(name)),receipt=dir.resolve(name+".txt");var text=new StringBuilder(MARK+"phase="+name+"\n"+MARK+"runId="+RUN+"\n"+MARK+"pid="+pid+"\n");
        for(int i=0;i<checks.size();i++)text.append(MARK).append("check_%02d=%s\ttrue\ttrue\ttrue%n".formatted(i+1,checks.get(i)));
        for(var e:Map.of("Locale",locale,"FontScale","1.3","Width","720","Height","1280","DensityDpi","320").entrySet())text.append(MARK).append("replay").append(e.getKey()).append('=').append(e.getValue()).append('\n');
        text.append(MARK).append("replayPhysicalWidth=720\n").append(MARK).append("replayPhysicalHeight=1280\n")
                .append(MARK).append("replayCaptureMode=ui-automation\n");
        if(name.startsWith("analysis-compact")) {
            boolean restore=name.contains("-restore-");String geometry="board:0,0,640,640";
            for(var e:Map.of("compactAiLayoutVersion","2","compactBoardBudgetPx","640 700","compactBoardSquarePx","640","compactOpponentEllipsis","0","compactOpponentText",(restore?"":"●  ")+"Alex · AI Basic","matchPly",restore?"2":"1","matchCheckpoint","2|analysis|e2e4 e7e5","compactMatchGeometry",geometry,"compactArrowGeometry",String.join(" / ",geometry,geometry,geometry)).entrySet())text.append(MARK).append(e.getKey()).append('=').append(e.getValue()).append('\n');
        }
        var metadata=json.createObjectNode().put("status","PASS").put("scope",name).put("variant","release").put("sourceCommit",commit).put("runId",RUN).put("device","synthetic").put("api","28").put("apkSha256",candidate.apkSha256()).put("assertions",checks.size());var hashes=metadata.putObject("captureSha256");
        for(String frame:frames){Path image=dir.resolve(frame);png(image,720,1280);String sha=ReleaseEvidence.digest(image);hashes.put(frame,sha);text.append(MARK).append("capture_").append(frame.substring(0,frame.length()-4)).append('=').append(sha).append('\n');}
        text.append(MARK).append("result=PASS\nINSTRUMENTATION_CODE: -1\n");Files.writeString(receipt,text);metadata.put("receiptSha256",ReleaseEvidence.digest(receipt));Files.writeString(dir.resolve("execution.json"),metadata.toString());
    }
    private Path addWeb()throws Exception {
        Path root=Files.createDirectory(folder.resolve("web-ui")),bundle=Files.createDirectory(folder.resolve("bundle"));Files.writeString(bundle.resolve("app.js"),"synthetic bundle");
        for(String locale:List.of("ro","en")) {
            var receipt=json.createObjectNode().put("scope","web-compact-"+locale).put("sourceCommit",commit).put("runId",RUN).put("bundleSha256",UiPromotionEvidence.bundleDigest(bundle)).put("browser","Synthetic Chromium").put("process",locale);
            receipt.putObject("viewport").put("width",360).put("height",640).put("fontScale","1.3").put("locale",locale);
            var observations=receipt.putArray("observations");for(String id:UiPromotionEvidence.WEB_CHECKS)observations.addObject().put("id",id).put("expected",true).put("actual",true).put("passed",true);
            var captures=receipt.putObject("captures");for(String frame:UiPromotionEvidence.WEB_FRAMES){Path image=root.resolve(locale+"-"+frame);png(image,360,640);captures.put(frame,ReleaseEvidence.digest(image));}
            Files.writeString(root.resolve(locale+".json"),receipt.toString());
        }
        Path extent=root.resolve("web-compact.html");CompactUiProofPublisher.publish(candidate,RUN,root,bundle,extent);
        data.withObject("/ui").putObject("web-compact").put("root",root.toString()).put("extent",extent.toString()).put("bundle",bundle.toString());save();return bundle;
    }
    private void png(Path path,int width,int height)throws IOException {var image=new BufferedImage(width,height,BufferedImage.TYPE_INT_RGB);image.setRGB(0,0,color++);ImageIO.write(image,"png",path.toFile());}
    private void nativeGeometry(int api,int width,int height,String mode,int pngWidth,int pngHeight)throws Exception {
        for(String scope:List.of("analysis-compact","replay-compact")) {
            try(var dirs=Files.list(folder.resolve(scope))) {
                for(Path dir:dirs.filter(Files::isDirectory).toList())nativePhaseGeometry(dir,api,width,height,mode,pngWidth,pngHeight);
            }
            republish(scope);
        }
    }
    private void nativePhaseGeometry(Path dir,int api,int width,int height,String mode,int pngWidth,int pngHeight)throws Exception {
        Path receipt=dir.resolve(dir.getFileName()+".txt"),manifest=dir.resolve("execution.json");
        String raw=Files.readString(receipt).replaceAll("replayPhysicalWidth=[^\\n]+","replayPhysicalWidth="+width)
                .replaceAll("replayPhysicalHeight=[^\\n]+","replayPhysicalHeight="+height).replaceAll("replayCaptureMode=[^\\n]+","replayCaptureMode="+mode);
        var data=(ObjectNode)json.readTree(manifest.toFile());data.put("api",Integer.toString(api));
        var hashes=data.withObject("/captureSha256");
        for(var fields=hashes.fields();fields.hasNext();) {
            var entry=fields.next();Path image=dir.resolve(entry.getKey());png(image,pngWidth,pngHeight);
            String digest=ReleaseEvidence.digest(image);raw=raw.replace(entry.getValue().asText(),digest);entry.setValue(json.getNodeFactory().textNode(digest));
        }
        Files.writeString(receipt,raw);data.put("receiptSha256",ReleaseEvidence.digest(receipt));Files.writeString(manifest,data.toString());
    }
    private void republish(String scope)throws Exception {
        Path root=folder.resolve(scope);Files.delete(root.resolve("android-"+scope+".html"));
        if(scope.equals("replay-compact"))AndroidSanityPublication.publishReplayCompact(root.resolve("replay-compact-ro/replay-compact-ro.txt"));
        else AndroidSanityPublication.publishCompactMatchAnalysis(root.resolve("analysis-compact-prepare-ro/analysis-compact-prepare-ro.txt"));
    }
    private Map<String,String> captureHashes()throws IOException {
        var result=new TreeMap<String,String>();try(var paths=Files.walk(folder)) {
            for(Path path:paths.filter(p->p.toString().endsWith(".png")).toList())result.put(folder.relativize(path).toString().replace('\\','/'),ReleaseEvidence.digest(path));
        }return result;
    }
    private void rejectsGeometry(Checks check,String title,String reason)throws Exception {
        check.rejects(title,IOException.class,this::verify);
        try{verify();}catch(IOException rejected){check.same("The rejection identifies geometry rather than stale hashes",true,rejected.getMessage().contains(reason));}
    }
    private void rehash(Path receipt)throws IOException {Path path=receipt.resolveSibling("execution.json");var manifest=(ObjectNode)json.readTree(path.toFile());manifest.put("receiptSha256",ReleaseEvidence.digest(receipt));Files.writeString(path,manifest.toString());}
    private void save()throws IOException{Files.writeString(request,json.writerWithDefaultPrettyPrinter().writeValueAsString(data));}
    private int cli(Checks check,String name)throws Exception {
        Path output=folder.resolve(name+".out.txt");
        var process=new ProcessBuilder(Path.of(System.getProperty("java.home"),"bin","java").toString(),"-Xmx256m","-XX:ActiveProcessorCount=2","-Djava.io.tmpdir="+folder,"-cp",System.getProperty("java.class.path"),ReleaseGate.class.getName(),"qualification","0.1.0",commit,apk.toString(),request.toString()).redirectErrorStream(true).redirectOutput(output.toFile()).start();
        if(!process.waitFor(45,java.util.concurrent.TimeUnit.SECONDS)){process.destroyForcibly();throw new IOException("Promotion CLI timed out");}
        String text=Files.readString(output);check.evidence("Original CLI "+name+" · exit "+process.exitValue(),text);
        check.same("The CLI reports the expected admission reason for "+name,true,text.contains(name.equals("no-ui")?"QUALIFIED":"Missing mandatory UI evidence"));return process.exitValue();
    }
    private String git(String...args)throws Exception {
        var command=new ArrayList<>(List.of("git","-C",checkout.toString()));command.addAll(List.of(args));var builder=new ProcessBuilder(command).redirectErrorStream(true);
        builder.environment().keySet().removeIf(key->key.startsWith("GIT_"));var process=builder.start();String output=new String(process.getInputStream().readAllBytes(),java.nio.charset.StandardCharsets.UTF_8);if(process.waitFor()!=0)throw new IOException(output);return output;
    }
}
