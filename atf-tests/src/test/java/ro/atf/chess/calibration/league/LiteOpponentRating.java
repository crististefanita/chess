package ro.atf.chess.calibration.league;

import ro.atf.chess.calibration.FourProfileEvidenceTest;
import ro.atf.chess.position.ChessPosition;
import ro.atf.chess.calibration.rating.AiProfileRating;
import java.nio.file.*;
import java.util.*;
import static ro.atf.chess.calibration.FourProfileMeasurement.*;

/** Derives correlation from the starting histories, without inspecting the game outcomes. */
public final class LiteOpponentRating {
    public static String cluster(String moves) {
        var prefix=moves.trim().split("\\s+");
        if(prefix.length<2)throw new IllegalArgumentException("A rating start needs two plies");
        return prefix[0]+" "+prefix[1];
    }
    static Map<String,Object> clusterPlan(Path root)throws Exception {
        byte[] bytes=Files.readAllBytes(root.resolve("final-plan.json"));
        var groups=new TreeMap<String,List<String>>();
        for(var start:JSON.readTree(bytes))groups.computeIfAbsent(cluster(start.path("moves").asText()),ignored->new ArrayList<>()).add(start.path("id").asText());
        return Map.of("rule","SHARED_FIRST_TWO_PLIES","planSha256",sha(bytes),"clusters",groups);
    }
    public static void main(String[] args)throws Exception {
        if(args.length!=2||!Set.of("plan","summarize").contains(args[0]))throw new IllegalArgumentException("plan|summarize, external collection");
        Path root=Path.of(args[1]);
        if(args[0].equals("plan")){write(root.resolve("rating-clusters.json"),clusterPlan(root));return;}
        if(!JSON.valueToTree(clusterPlan(root)).equals(JSON.readTree(Files.readString(root.resolve("rating-clusters.json")))))throw new IllegalArgumentException("Changed rating cluster plan");
        var identity=JSON.readTree(Files.readString(root.resolve("identity.json")));var policy=identity.path("policy");
        var rows=new ArrayList<AiProfileRating.Game>();
        for(var start:JSON.readTree(Files.readString(root.resolve("final-plan.json"))))for(var side:ChessPosition.Side.values()) {
            String id=start.path("id").asText()+"-"+side;var result=FourProfileEvidenceTest.verify(root.resolve("final").resolve(id),identity.path("runId").asText());
            rows.add(new AiProfileRating.Game(id,start.path("id").asText(),cluster(start.path("moves").asText()),side.name(),result.path("scoreTwice").asInt()));
        }
        write(root.resolve("rating-clustered.json"),AiProfileRating.summarizeClusters(rows,policy.path("anchor-elo").asInt(),policy.path("bootstrap-samples").asInt(),policy.path("bootstrap-seed").asLong()));
    }
}
