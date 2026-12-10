package ro.atf.chess.calibration.anchor;

import ro.atf.chess.resources.ChessYaml;
import ro.atf.chess.calibration.rating.AiProfileRating;
import java.util.*;

/** Anchor selection never sees final outcomes; capped and interrupted games stay censored. */
final class AnchorCalibrationPolicy {
    static final Map<?,?> POLICY=ChessYaml.resource("anchor-refresh.yaml");
    record Pilot(int nodes,int wins,int draws,int losses,int unfinished) {
        Pilot {if(nodes<1||wins<0||draws<0||losses<0||unfinished<0||total(wins,draws,losses,unfinished)==0)throw new IllegalArgumentException("Invalid pilot");}
        int resolved(){return wins+draws+losses;}
        int attempted(){return resolved()+unfinished;}
        double score(){return resolved()==0?Double.NaN:(wins+.5*draws)/resolved();}
        private static int total(int a,int b,int c,int d){return a+b+c+d;}
    }
    static boolean eligible(Pilot p) {
        return p.resolved()>0&&p.resolved()/(double)p.attempted()>=number("eligible-resolved-fraction")
                &&p.score()>=number("eligible-score-low")&&p.score()<=number("eligible-score-high");
    }
    static OptionalInt select(List<Pilot> pilots) {
        return pilots.stream().filter(AnchorCalibrationPolicy::eligible)
                .min(Comparator.comparingDouble((Pilot p)->Math.abs(p.score()-.5))
                        .thenComparingInt(Pilot::unfinished).thenComparingInt(Pilot::nodes))
                .map(p->OptionalInt.of(p.nodes())).orElseGet(OptionalInt::empty);
    }
    static int fallback(List<Pilot> pilots,Map<?,?> profile) {
        double mean=pilots.stream().filter(p->p.resolved()>0).mapToDouble(Pilot::score).average().orElse(.5);
        return ChessYaml.number(profile,mean>.5?"fallback-high":"fallback-low");
    }
    static Map<?,?> profile(String name){return ChessYaml.map(ChessYaml.map(POLICY,"profiles"),name);}
    static double number(String key){return ((Number)POLICY.get(key)).doubleValue();}
    static boolean finiteInterval(AiProfileRating.Summary s) {
        return s.resolvedPerformance()!=null&&Double.isFinite(s.resolvedPerformance())
                &&Double.isFinite(s.conservativeLow95())&&Double.isFinite(s.conservativeHigh95())
                &&s.conservativeLow95()<s.conservativeHigh95();
    }
    static boolean usable(AiProfileRating.Summary s) {
        return finiteInterval(s)&&s.wins()+s.losses()>0
                &&(s.wins()+s.draws()+s.losses())/(double)s.games()>=number("eligible-resolved-fraction");
    }
    static void validate(Map<?,?> policy) {
        long maximum=0;int pairs=ChessYaml.number(policy,"pilot-pairs-per-setting");
        if(ChessYaml.number(policy,"schema")!=2||!Boolean.TRUE.equals(policy.get("allow-drawn-pilot"))
                ||pairs!=2||ChessYaml.number(policy,"max-plies")<220)throw new IllegalArgumentException("Invalid pilot or cap");
        Map<?,?> profiles=ChessYaml.map(policy,"profiles");
        if(!profiles.keySet().equals(Set.of("BASIC","STOCKFISH_LITE")))throw new IllegalArgumentException("Unexpected calibration subject");
        for(Object key:profiles.keySet()) {
            Map<?,?> p=ChessYaml.map(profiles,key.toString());var nodes=ChessYaml.list(p,"pilot-nodes");
            int finals=ChessYaml.number(p,"final-pairs"),elo=ChessYaml.number(p,"anchor-elo");
            if(nodes.size()!=2||new HashSet<>(nodes).size()!=2||nodes.stream().anyMatch(n->!(n instanceof Integer v)||v<1)
                    ||finals<2||elo<1320||elo>3190||ChessYaml.number(p,"fallback-low")<1||ChessYaml.number(p,"fallback-high")<1)
                throw new IllegalArgumentException("Invalid anchor settings");
            maximum+=2L*pairs*(nodes.size()+1)+2L*finals;
        }
        int limit=ChessYaml.number(policy,"max-attempted-games");
        double low=((Number)policy.get("eligible-score-low")).doubleValue(),high=((Number)policy.get("eligible-score-high")).doubleValue();
        double resolved=((Number)policy.get("eligible-resolved-fraction")).doubleValue();
        if(maximum>limit||limit>100||low<=0||low>=.5||high<=.5||high>=1||resolved<.75||resolved>1)
            throw new IllegalArgumentException("Over-budget or saturated calibration policy");
    }
    private AnchorCalibrationPolicy() { }
}
