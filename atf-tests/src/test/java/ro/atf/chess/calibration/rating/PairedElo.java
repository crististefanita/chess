package ro.atf.chess.calibration.rating;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.SplittableRandom;

/** Uses the opening as the independent unit. An unfinished game contributes an interval. */
public final class PairedElo {
    public record Pair(int wins, int draws, int losses, int unfinished) {
        public Pair {
            if (wins < 0 || draws < 0 || losses < 0 || unfinished < 0 || wins + draws + losses + unfinished != 2) {
                throw new IllegalArgumentException("Each opening needs two game outcomes");
            }
        }

        double low() { return (wins + draws * .5) / 2; }
        double high() { return low() + unfinished * .5; }
    }

    public record Estimate(double scoreLow, double scoreHigh, double eloMidpoint, double eloLow95, double eloHigh95) { }
    private record Bounds(double low, double high) { }

    private PairedElo() { }

    public static Estimate estimate(List<Pair> pairs, int samples, long seed) {
        return estimateBounds(pairs.stream().map(pair -> new Bounds(pair.low(), pair.high())).toList(), samples, seed);
    }

    public static Estimate estimateRepeated(List<List<Pair>> openings, int samples, long seed) {
        if (openings.isEmpty() || openings.getFirst().isEmpty()
                || openings.stream().anyMatch(pairs -> pairs.size() != openings.getFirst().size())) {
            throw new IllegalArgumentException("Each opening needs the same number of paired sessions");
        }
        var bounds = openings.stream().map(pairs -> new Bounds(pairs.stream().mapToDouble(Pair::low).average().orElseThrow(),
                pairs.stream().mapToDouble(Pair::high).average().orElseThrow())).toList();
        return estimateBounds(bounds, samples, seed);
    }

    /** Ratio bootstrap for declared clusters containing different numbers of color pairs. */
    static Estimate estimateClusters(List<List<Pair>> clusters, int samples, long seed) {
        if(clusters.size()<2||samples<1000||clusters.stream().anyMatch(List::isEmpty))
            throw new IllegalArgumentException("Insufficient declared clusters");
        var low=clusters.stream().mapToDouble(g->g.stream().mapToDouble(Pair::low).sum()).toArray();
        var high=clusters.stream().mapToDouble(g->g.stream().mapToDouble(Pair::high).sum()).toArray();
        int total=clusters.stream().mapToInt(List::size).sum();var random=new SplittableRandom(seed);
        double[] lower=new double[samples],upper=new double[samples];
        for(int draw=0;draw<samples;draw++) {
            int count=0;
            for(int index=0;index<clusters.size();index++) {
                int group=random.nextInt(clusters.size());count+=clusters.get(group).size();
                lower[draw]+=low[group];upper[draw]+=high[group];
            }
            lower[draw]/=count;upper[draw]/=count;
        }
        Arrays.sort(lower);Arrays.sort(upper);
        double scoreLow=Arrays.stream(low).sum()/total,scoreHigh=Arrays.stream(high).sum()/total;
        return new Estimate(scoreLow,scoreHigh,elo((scoreLow+scoreHigh)/2),elo(lower[(int)(samples*.025)]),elo(upper[(int)Math.ceil(samples*.975)-1]));
    }

    private static Estimate estimateBounds(List<Bounds> openings, int samples, long seed) {
        if (openings.size() < 2 || samples < 1_000) throw new IllegalArgumentException("Insufficient paired sample");
        var random = new SplittableRandom(seed);
        double[] lower = new double[samples];
        double[] upper = new double[samples];
        for (int draw = 0; draw < samples; draw++) {
            for (int index = 0; index < openings.size(); index++) {
                Bounds pair = openings.get(random.nextInt(openings.size()));
                lower[draw] += pair.low();
                upper[draw] += pair.high();
            }
            lower[draw] /= openings.size();
            upper[draw] /= openings.size();
        }
        Arrays.sort(lower);
        Arrays.sort(upper);
        double low = openings.stream().mapToDouble(Bounds::low).average().orElseThrow();
        double high = openings.stream().mapToDouble(Bounds::high).average().orElseThrow();
        return new Estimate(low, high, elo((low + high) / 2), elo(lower[(int) (samples * .025)]),
                elo(upper[(int) Math.ceil(samples * .975) - 1]));
    }

    public record ResolvedEstimate(int games, int pairs, double score, double elo, double eloLow95, double eloHigh95) { }

    /** Resamples complete opening clusters. Unfinished games contribute no resolved score. */
    public static Optional<ResolvedEstimate> estimateResolved(List<Pair> openings, int samples, long seed) {
        if (openings.size() < 2 || samples < 1_000) throw new IllegalArgumentException("Insufficient paired sample");

        var resolved = openings.stream().filter(pair -> pair.unfinished() < 2).toList();
        if (resolved.size() < 2) return Optional.empty();
        int games = resolved.stream().mapToInt(pair -> 2 - pair.unfinished()).sum();
        double score = resolved.stream().mapToDouble(pair -> pair.wins() + pair.draws() * .5).sum() / games;

        var random = new SplittableRandom(seed);
        double[] scores = new double[samples];
        int recorded = 0;
        for (int draw = 0; draw < samples; draw++) {
            double points = 0;
            int completed = 0;
            for (int index = 0; index < openings.size(); index++) {
                Pair pair = openings.get(random.nextInt(openings.size()));
                points += pair.wins() + pair.draws() * .5;
                completed += 2 - pair.unfinished();
            }
            if (completed > 0) scores[recorded++] = points / completed;
        }
        Arrays.sort(scores, 0, recorded);
        return Optional.of(new ResolvedEstimate(games, resolved.size(), score, elo(score),
                elo(scores[(int) (recorded * .025)]), elo(scores[(int) Math.ceil(recorded * .975) - 1])));
    }

    public static double elo(double score) {
        if (score <= 0) return Double.NEGATIVE_INFINITY;
        if (score >= 1) return Double.POSITIVE_INFINITY;
        return 400 * Math.log10(score / (1 - score));
    }
}
