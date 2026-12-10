package ro.atf.chess.release.qualification;

import ro.atf.chess.release.PromotionDocument;
import ro.atf.chess.release.ReleaseEvidence;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.*;
import java.util.regex.Pattern;
import javax.imageio.ImageIO;

/** Reads original UI observations and binds their rendered assertions and PNGs to this qualification. */
public final class UiPromotionEvidence {
    private static final String MARK="INSTRUMENTATION_RESULT: ";
    public static final List<String> REPLAY_CHECKS=List.of(
            "Compact replay uses the requested locale and enlarged Android display profile",
            "Opening Theory shows three readable choices, a square board and fixed navigation",
            "Opening Theory replays the full path, exposes its last explanation and returns to the same position",
            "Game Review shows both readable branches, a square board and fixed navigation",
            "Game Review replays both branches and exposes the complete explanation",
            "Closing the enlarged replay returns to the archived move without changing the game");
    public static final List<String> WEB_CHECKS=List.of("menu-fit","game-board-square","opening-navigation-stable",
            "review-navigation-stable","controls-visible","no-document-overflow");
    public static final List<String> WEB_FRAMES=List.of("menu.png","game.png","opening.png","review.png");
    public record View(String phase, String pid, Map<String,String> identity, List<List<String>> rows,
                       List<Path> frames, List<String> digests) { }
    private UiPromotionEvidence() { }

    public static void verify(String scope,ReleaseEvidence.Candidate candidate,String run,Path root,Path extent,Path bundle)throws IOException {
        var views=read(scope,candidate,run,root,bundle);
        String html=Files.readString(file(extent));
        var scenarios=Pattern.compile("<li class=\"test-item\"\\s+status=\"([^\"]+)\"").matcher(html).results().toList();
        require(scenarios.size()==1&&scenarios.getFirst().group(1).equals("pass"),"UI Extent has missing, failed or extra scenarios");
        var assertions=NativeQualification.ASSERTION_TABLE.matcher(html).results().toList();
        require(assertions.size()==views.size()+(scope.equals("web-compact")?0:1),"UI Extent has missing or extra assertion phases");
        for(var table:assertions) require(table.group(1).equals("pass")&&!NativeQualification.rows(table.group(3)).isEmpty()
                &&NativeQualification.rows(table.group(3)).stream().allMatch(row->row.size()==4&&row.getLast().equals("✅")),"UI Extent hides a failed assertion");
        int offset=scope.equals("web-compact")?0:1;
        for(int i=0;i<views.size();i++) {
            var expected=views.get(i).rows();var table=assertions.get(i+offset);int limit=Integer.parseInt(table.group(2));
            var rows=NativeQualification.rows(table.group(3));
            var projected=expected.stream().map(row->List.of(row.get(0),assertionPreview(row.get(1),limit),
                    assertionPreview(row.get(2),limit),"✅")).toList();
            require(rows.size()>=expected.size()&&rows.subList(0,expected.size()).equals(projected),"UI Extent does not match original assertions: "+views.get(i).phase());
        }
        var identities=new LinkedHashMap<String,Map<String,String>>();int rootRuns=0;
        var tables=NativeQualification.OBSERVATION_TABLE.matcher(html);
        while(tables.find()) {
            var rows=NativeQualification.rows(tables.group(1));if(rows.isEmpty())continue;
            if(rows.getFirst().getFirst().equals("RUN ID")){require(rows.equals(List.of(List.of("RUN ID",run))),"UI Extent run differs");rootRuns++;}
            if(!rows.getFirst().getFirst().equals("PHASE"))continue;
            var values=new LinkedHashMap<String,String>();
            for(var row:rows)require(row.size()==2&&values.putIfAbsent(row.getFirst(),row.getLast())==null,"Duplicate UI identity field");
            require(identities.putIfAbsent(values.get("PHASE"),values)==null,"Repeated UI phase identity");
        }
        require(identities.size()==views.size()&&(scope.equals("web-compact")||rootRuns==1),"UI Extent phase/run identity is incomplete");
        for(var view:views) {
            var actual=identities.get(view.phase());require(actual!=null&&view.identity().entrySet().stream().allMatch(e->e.getValue().equals(actual.get(e.getKey()))),
                    "UI Extent belongs to another receipt or execution: "+view.phase());
        }
        var images=NativeQualification.CAPTURE.matcher(html).results().toList();var wanted=views.stream().flatMap(view->view.digests().stream()).toList();
        require(images.size()==wanted.size(),"UI Extent has missing or extra captures");
        for(int i=0;i<wanted.size();i++)try {
            require(digest(Base64.getDecoder().decode(images.get(i).group(1))).equals(wanted.get(i)),"UI Extent substituted a PNG");
        }catch(IllegalArgumentException invalid){throw new IOException("Invalid UI screenshot encoding",invalid);}
    }
    private static String assertionPreview(String value, int limit) {
        // ATF renders JSON scalar arrays compactly. Only insignificant JSON spacing may differ;
        // free text and quoted values retain their exact original whitespace and characters.
        String scalar = "(?:true|false|null|-?(?:0|[1-9][0-9]*)(?:\\.[0-9]+)?(?:[eE][+-]?[0-9]+)?)";
        if (value.matches("\\[\\s*(?:" + scalar + "(?:\\s*,\\s*" + scalar + ")*)?\\s*\\]")) {
            value = value.replaceAll("\\s+", "");
        }
        return NativeQualification.preview(value, limit);
    }

    public static List<View> read(String scope,ReleaseEvidence.Candidate candidate,String run,Path root,Path bundle)throws IOException {
        require(run.matches("[a-f0-9]{32}"),"Invalid qualification run");Path directory=root.toRealPath();
        var views=new ArrayList<View>();
        for(String locale:List.of("ro","en")) {
            if(scope.equals("web-compact")) views.add(browser(candidate,run,directory,locale,bundle));
            else if(scope.equals("replay-compact")) views.add(nativeView(candidate,run,directory,"replay-compact-"+locale,locale,REPLAY_CHECKS,List.of("opening-theory.png","review-why.png")));
            else if(scope.equals("analysis-compact")) {
                views.add(nativeView(candidate,run,directory,"analysis-compact-prepare-"+locale,locale,analysisChecks(false),List.of("match-history-analysis.png","match-analysis.png")));
                views.add(nativeView(candidate,run,directory,"analysis-compact-restore-"+locale,locale,analysisChecks(true),List.of("match-restored.png")));
            }else throw new IOException("Unknown mandatory UI scope: "+scope);
        }
        var pids=views.stream().map(View::pid).toList();
        require(new HashSet<>(pids).size()==pids.size(),"UI phases reuse a process");
        var hashes=views.stream().flatMap(v->v.digests().stream()).toList();
        require(new HashSet<>(hashes).size()==hashes.size(),"UI phases repeat a captured frame");
        if(!scope.equals("web-compact")) require(views.stream().map(v->List.of(v.identity().get("DEVICE"),v.identity().get("ANDROID API"),
                v.identity().get("PHYSICAL DISPLAY"),v.identity().get("CAPTURE MODE"))).distinct().count()==1,"UI phases use different devices/APIs/capture profiles");
        return List.copyOf(views);
    }
    public static List<String> analysisChecks(boolean restore) {
        // Preserve the actual native receipt sequence; never reorder observed rows for admission.
        return restore ? List.of(
                "Compact replay uses the requested locale and enlarged Android display profile",
                "The enabled setting and two moves survive a process restart",
                "The reopened match analyzes its live position with the hint hidden",
                "The compact game uses the largest available square with the meter and history controls visible",
                "The opponent name and level are fully visible before any captures",
                "The localized score, left evaluation bar and bulb are rendered at the displayed position") : List.of(
                "Compact replay uses the requested locale and enlarged Android display profile",
                "The compact game uses the largest available square with the meter and history controls visible",
                "The saved game opens analysis at the selected historical position",
                "Back and Next preserve the board, evaluation bar and bulb while selecting the correct move",
                "The opponent name and level are fully visible before any captures",
                "The historical hint marks its own legal recommendation",
                "The localized score, left evaluation bar and bulb are rendered at the displayed position",
                "Next shows the calculated reply and Previous returns to the first move",
                "The suggested line and its navigation are visible with a fixed preview board",
                "Returning to history preserves the selected move and the saved game");
    }
    private static View nativeView(ReleaseEvidence.Candidate candidate,String run,Path root,String name,String locale,List<String> labels,List<String> frames)throws IOException {
        Path dir=root.resolve(name).toRealPath();require(dir.getParent().equals(root),"UI phase escapes its root");
        Path receipt=file(dir.resolve(name+".txt"));var lines=Files.readAllLines(receipt);var metadata=PromotionDocument.read(dir.resolve("execution.json"));
        String sha=ReleaseEvidence.digest(receipt);
        require("PASS".equals(metadata.get("status"))&&name.equals(metadata.get("scope"))&&"release".equals(metadata.get("variant"))
                &&candidate.commit().equals(metadata.get("sourceCommit"))&&candidate.apkSha256().equals(metadata.get("apkSha256"))
                &&run.equals(metadata.get("runId"))&&sha.equals(metadata.get("receiptSha256"))&&Integer.valueOf(labels.size()).equals(metadata.get("assertions")),
                "UI receipt belongs to another source, APK, run or assertion scope: "+name);
        require(single(lines,MARK+"phase=").equals(name)&&single(lines,MARK+"runId=").equals(run)
                &&single(lines,MARK+"result=").equals("PASS")&&single(lines,"INSTRUMENTATION_CODE: ").equals("-1")
                &&lines.stream().noneMatch(line->line.startsWith(MARK+"diagnostic=")||line.startsWith("INSTRUMENTATION_FAILED:")||line.startsWith("INSTRUMENTATION_ABORTED:")),"Failed UI instrumentation");
        String pid=single(lines,MARK+"pid=");require(pid.matches("[1-9][0-9]*"),"Invalid UI PID");
        var rows=new TreeMap<Integer,List<String>>();
        for(String line:lines)if(line.startsWith(MARK+"check_")) {
            var m=Pattern.compile(Pattern.quote(MARK)+"check_([0-9]{2})=(.*)").matcher(line);require(m.matches(),"Malformed UI assertion");
            var cells=List.of(m.group(2).split("\\t",-1));int id=Integer.parseInt(m.group(1));
            require(cells.size()==4&&cells.get(1).equals(cells.get(2))&&cells.get(3).equals("true")&&id>=1&&id<=labels.size()
                    &&rows.putIfAbsent(id,List.of(cells.get(0),cells.get(1),cells.get(2),"✅"))==null,"Failed or repeated UI assertion");
        }
        require(rows.size()==labels.size()&&rows.values().stream().map(List::getFirst).toList().equals(labels),"UI receipt has missing or unrelated assertions");
        for(var item:Map.of("Locale",locale,"FontScale","1.3","Width","720","Height","1280","DensityDpi","320").entrySet())
            require(single(lines,MARK+"replay"+item.getKey()+"=").equals(item.getValue()),"Wrong compact UI profile: "+item.getKey());
        if(name.startsWith("analysis-compact")) {
            require(single(lines,MARK+"compactAiLayoutVersion=").equals("2"),"Outdated compact geometry proof");
            String budget=single(lines,MARK+"compactBoardBudgetPx="),square=single(lines,MARK+"compactBoardSquarePx=");
            require(budget.matches("[0-9]{1,4} [0-9]{1,4}")&&square.matches("[0-9]{1,4}"),"Missing compact measurements");
            var b=budget.split(" ");require(Integer.parseInt(square)>524&&Integer.parseInt(square)==Math.min(Integer.parseInt(b[0]),Integer.parseInt(b[1])),"Compact square is not maximal");
            require(single(lines,MARK+"compactOpponentEllipsis=").equals("0"),"Opponent label is clipped");
            require(single(lines,MARK+"matchPly=").equals(name.contains("-restore-")?"2":"1")&&single(lines,MARK+"matchCheckpoint=").equals("2|analysis|e2e4 e7e5"),"Wrong compact cursor/history");
            String geometry=single(lines,MARK+"compactMatchGeometry=");
            if(name.contains("-prepare-"))require(single(lines,MARK+"compactArrowGeometry=").equals(String.join(" / ",geometry,geometry,geometry)),"Compact geometry jumps during navigation");
            else {
                var before=Files.readAllLines(root.resolve(name.replace("-restore-","-prepare-")).resolve(name.replace("-restore-","-prepare-")+".txt"));
                require(single(before,MARK+"compactMatchGeometry=").equals(geometry),"Compact geometry changed after restart");
            }
        }
        String device=PromotionDocument.text(metadata,"device"),api=PromotionDocument.text(metadata,"api");require(api.matches("[1-9][0-9]{0,2}"),"Invalid native API");
        var identity=new LinkedHashMap<>(Map.of("PHASE",name,"ANDROID API",api,"DEVICE",device,"VARIANT","release","SOURCE COMMIT",candidate.commit(),
                "APK SHA-256",candidate.apkSha256(),"ANDROID PROCESS",pid,"RECEIPT SHA-256",sha));
        int physicalWidth=dimension(lines,"PhysicalWidth"),physicalHeight=dimension(lines,"PhysicalHeight");
        String captureMode=single(lines,MARK+"replayCaptureMode=");
        boolean fullFrame=api.equals("28")&&(physicalWidth!=720||physicalHeight!=1280);
        require(captureMode.equals(fullFrame?"screencap-full":"ui-automation"),"UI capture mode differs from the native API/profile");
        require(!fullFrame||(long)720*physicalHeight==(long)1280*physicalWidth,"UI physical frame has a foreign aspect ratio");
        identity.put("PHYSICAL DISPLAY",physicalWidth+"x"+physicalHeight);
        identity.put("CAPTURE MODE",captureMode);
        var captured=PromotionDocument.map(metadata.get("captureSha256"),"UI capture hashes");require(captured.keySet().equals(Set.copyOf(frames)),"Missing UI capture declaration");
        var paths=new ArrayList<Path>();var hashes=new ArrayList<String>();
        for(String frame:frames) {
            Path image=file(dir.resolve(frame));String hash=ReleaseEvidence.digest(image);
            png(image,fullFrame?physicalWidth:720,fullFrame?physicalHeight:1280);
            require(hash.equals(captured.get(frame))&&single(lines,MARK+"capture_"+frame.substring(0,frame.length()-4)+"=").equals(hash),"Substituted raw UI PNG");paths.add(image);hashes.add(hash);
        }
        return new View(name,pid,Map.copyOf(identity),List.copyOf(rows.values()),List.copyOf(paths),List.copyOf(hashes));
    }
    private static View browser(ReleaseEvidence.Candidate candidate,String run,Path root,String locale,Path bundle)throws IOException {
        Path receipt=file(root.resolve(locale+".json"));var data=PromotionDocument.read(receipt);String name="web-compact-"+locale;
        require(name.equals(data.get("scope"))&&candidate.commit().equals(data.get("sourceCommit"))&&run.equals(data.get("runId")),"Browser receipt belongs to another scope/source/run");
        String bundleHash=bundleDigest(bundle);require(bundleHash.equals(data.get("bundleSha256")),"Browser bundle bytes differ");
        var profile=PromotionDocument.map(data.get("viewport"),"browser profile");
        require(profile.equals(Map.of("width",360,"height",640,"fontScale","1.3","locale",locale)),"Wrong browser compact profile");
        String process=PromotionDocument.text(data,"process");String browser=PromotionDocument.text(data,"browser");
        Object observations=data.get("observations");require(observations instanceof List<?>,"Missing browser observations");var rows=new ArrayList<List<String>>();
        for(Object value:(List<?>)observations) {
            var item=PromotionDocument.map(value,"browser assertion");
            require(Boolean.TRUE.equals(item.get("expected"))&&Boolean.TRUE.equals(item.get("actual"))&&Boolean.TRUE.equals(item.get("passed")),"Failed browser assertion");
            rows.add(List.of(PromotionDocument.text(item,"id"),"true","true","✅"));
        }
        require(rows.stream().map(List::getFirst).toList().equals(WEB_CHECKS),"Missing or duplicate browser contract");
        var captures=PromotionDocument.map(data.get("captures"),"browser captures");require(captures.keySet().equals(Set.copyOf(WEB_FRAMES)),"Incomplete browser captures");
        var frames=new ArrayList<Path>();var hashes=new ArrayList<String>();
        for(String frame:WEB_FRAMES) {
            Path image=file(root.resolve(locale+"-"+frame));png(image,360,640);String hash=ReleaseEvidence.digest(image);
            require(hash.equals(captures.get(frame)),"Substituted browser PNG");frames.add(image);hashes.add(hash);
        }
        var identity=Map.of("PHASE",name,"SOURCE COMMIT",candidate.commit(),"RUN ID",run,"RECEIPT SHA-256",ReleaseEvidence.digest(receipt),"BUNDLE SHA-256",bundleHash,"BROWSER",browser,"PROCESS",process);
        return new View(name,process,identity,List.copyOf(rows),List.copyOf(frames),List.copyOf(hashes));
    }
    public static String bundleDigest(Path bundle)throws IOException {
        require(bundle!=null,"Missing browser bundle");Path root=bundle.toRealPath();var body=new StringBuilder();
        try(var paths=Files.walk(root)) {
            var files=paths.filter(path->!Files.isDirectory(path,LinkOption.NOFOLLOW_LINKS)).sorted(Comparator.comparing(path->root.relativize(path).toString().replace('\\','/'))).toList();
            require(!files.isEmpty(),"Empty browser bundle");
            for(Path path:files)body.append(ReleaseEvidence.digest(file(path))).append("  ").append(root.relativize(path).toString().replace('\\','/')).append('\n');
        }
        return digest(body.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }
    private static void png(Path path,int width,int height)throws IOException {
        NativeQualification.verifyPng(path,path.getFileName().toString());var image=ImageIO.read(path.toFile());
        require(image!=null&&image.getWidth()==width&&image.getHeight()==height,"UI PNG dimensions differ from the declared profile");
    }
    private static int dimension(List<String> lines,String field)throws IOException {
        String value=single(lines,MARK+"replay"+field+"=");
        require(value.matches("[1-9][0-9]{0,4}"),"Invalid native physical dimension: "+field);
        int number=Integer.parseInt(value);require(number<=16384,"Native physical dimension is too large: "+field);return number;
    }
    private static Path file(Path path)throws IOException {require(Files.isRegularFile(path,LinkOption.NOFOLLOW_LINKS),"Missing or linked UI evidence: "+path);return path;}
    private static String single(List<String> lines,String prefix)throws IOException {var values=lines.stream().filter(s->s.startsWith(prefix)).map(s->s.substring(prefix.length())).toList();require(values.size()==1,"Missing or duplicate UI marker: "+prefix);return values.getFirst();}
    private static String digest(byte[] data) {try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data));}catch(NoSuchAlgorithmException impossible){throw new IllegalStateException(impossible);}}
    private static void require(boolean value,String reason)throws IOException {PromotionDocument.require(value,reason);}
}
