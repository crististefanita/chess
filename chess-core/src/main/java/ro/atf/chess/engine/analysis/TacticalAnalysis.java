package ro.atf.chess.engine.analysis;

import ro.atf.chess.analysis.MatchPositionEvaluation;
import ro.atf.chess.engine.hard.HardAdaptivePolicy;
import ro.atf.chess.engine.hard.HardCandidateSearch;
import ro.atf.chess.engine.hard.HardMasterPolicy;
import ro.atf.chess.engine.tactics.bishop.BishopCornerDefence;
import ro.atf.chess.engine.tactics.bishop.BishopPawnBlockade;
import ro.atf.chess.engine.tactics.pawn.PawnBlockadePolicy;
import ro.atf.chess.engine.tactics.pawn.PawnPushPolicy;
import ro.atf.chess.engine.tactics.pawn.PawnPushProof;
import ro.atf.chess.engine.tactics.pawn.PawnRace;
import ro.atf.chess.engine.tactics.pawn.PromotionExchangePolicy;
import ro.atf.chess.engine.tactics.queen.QueenCounterplay;
import ro.atf.chess.engine.tactics.queen.QueenConversionChecks;
import ro.atf.chess.engine.tactics.queen.QueenSupportFork;
import ro.atf.chess.engine.tactics.queen.PerpetualCheckSearch;
import ro.atf.chess.engine.tactics.queen.QueenReplyPolicy;
import ro.atf.chess.engine.tactics.rook.DefendedRookExchange;
import ro.atf.chess.engine.tactics.rook.RookBishopActivity;
import ro.atf.chess.match.ChessMatch;
import ro.atf.chess.match.MatchSetup;
import ro.atf.chess.opening.book.OpeningRepertoire;
import ro.atf.chess.position.ChessPosition;
import ro.atf.chess.resources.ChessYaml;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CancellationException;
import java.util.stream.Collectors;
import ro.atf.chess.position.ChessPosition.Kind;
import ro.atf.chess.position.ChessPosition.Move;
import ro.atf.chess.position.ChessPosition.Side;

/** Bounded tactical search from the point of view of the side to move. */
public final class TacticalAnalysis {
    private static final int MATE = 100_000;
    private static final int LIMIT = MATE + 1;
    private static final int HINT_ROOT_LIMIT = 2;
    private static final Policy POLICY = Policy.load();
    private static final Comparator<Variation> RANK = Comparator.comparingInt(Variation::score).reversed()
            .thenComparing(entry -> entry.move().uci());

    public enum Ending { HORIZON, CHECKMATE, STALEMATE }
    private enum Objective { MATERIAL, POSITION }

    public record Variation(List<Move> line, int score, int materialChange, Ending ending) {
        public Variation { line = Collections.unmodifiableList(new ArrayList<>(line)); }

        public Move move() { return line.get(0); }

        /** Positive for a winning mate, negative for a losing mate, zero if none is proved. */
        public int signedMatePlies() {
            return Math.abs(score) >= MATE - 64
                    ? Integer.signum(score) * (MATE - Math.abs(score)) : 0;
        }
    }

    public record Result(List<Variation> ranked) {
        public Result { ranked = Collections.unmodifiableList(new ArrayList<>(ranked)); }

        public List<Variation> best() {
            if (ranked.isEmpty()) return Collections.emptyList();
            int score = ranked.get(0).score();
            int count = 1;
            while (count < ranked.size() && ranked.get(count).score() == score) count++;
            return ranked.subList(0, count);
        }
    }

    private TacticalAnalysis() { }

    public static Result analyze(ChessPosition position, int plies) {
        if (plies < 1 || plies > POLICY.maxPlies) throw new IllegalArgumentException("Unsupported analysis depth: " + plies);
        return analyze(position, plies, position.legalMoves(), Objective.MATERIAL);
    }

    public static Result checkingReplies(ChessPosition position, List<Move> replies) {
        return analyze(position, POLICY.questReplyPlies, replies, Objective.MATERIAL);
    }

    public record SearchReport(Result result, int depth, int extraNodes, List<Move> horizonLeaders,
                        Map<Move, Integer> scoreCredits, Set<Move> excludedRoots, Set<Move> nonEquivalentRoots,
                        PawnPushProof.Certificate pawnProof) {
        public SearchReport(Result result,int depth,int extraNodes,List<Move> leaders,Map<Move,Integer> credits,Set<Move> excluded,Set<Move> nonEquivalent) {
            this(result,depth,extraNodes,leaders,credits,excluded,nonEquivalent,null);
        }
        public SearchReport(Result result, int depth, int extraNodes) { this(result, depth, extraNodes, List.of(), Map.of(), Set.of(), Set.of()); }
        SearchReport(Result result, int depth, int extraNodes, List<Move> leaders) { this(result, depth, extraNodes, leaders, Map.of(), Set.of(), Set.of()); }
        public SearchReport { horizonLeaders = List.copyOf(horizonLeaders); scoreCredits = Map.copyOf(scoreCredits); excludedRoots = Set.copyOf(excludedRoots); nonEquivalentRoots = Set.copyOf(nonEquivalentRoots); }
        Variation rawLine(Variation line) {
            int credit = line.ending() == Ending.HORIZON ? scoreCredits.getOrDefault(line.move(), 0) : 0;
            return credit == 0 ? line : new Variation(line.line(), line.score() - credit, line.materialChange(), line.ending());
        }
    }

    public record ReviewSearch(Variation best, Variation played, int alternativeScore, int depth, boolean onlyProvedMate,
                        CoachingProof.Work proof,int ordinaryNodes) {
        ReviewSearch(Variation best,Variation played,int alternativeScore,int depth,boolean onlyProvedMate){this(best,played,alternativeScore,depth,onlyProvedMate,null,0);}
    }

    public static ReviewSearch review(ChessPosition position, Move played, Set<Move> draws, MatchAiPolicy.Search policy) {
        return review(position,played,draws,policy,CoachingProof.CURRENT);
    }
    public static ReviewSearch review(ChessPosition position,Move played,Set<Move> draws,MatchAiPolicy.Search policy,CoachingProof.Policy proofPolicy) {
        var seed=reviewSeed(position,played,draws,policy);
        boolean counterplay=CoachingProof.shortCheckingLine(position,seed.best(),seed.depth());
        if(!counterplay&&!CoachingProof.needed(position,List.of(seed.best(),seed.played())))return seed;
        var reference=OpeningRepertoire.CURRENT.reviewReply(position);
        var required=new java.util.HashSet<Move>();required.add(played);
        required.add(seed.best().move());
        if(reference!=null&&!draws.contains(reference))required.add(reference);
        var verified=counterplay?CoachingProof.counterplay(position,position.legalMoves(),seed.best().move(),1,proofPolicy,draws,required)
                :CoachingProof.compare(position,position.legalMoves(),seed.depth(),draws,proofPolicy,required,
                        CoachingProof.verificationPlies(position,List.of(seed.best(),seed.played()),proofPolicy,1));
        var work=verified.work().afterOrdinary(seed.ordinaryNodes());
        if(!work.complete())throw new CoachingProof.Incomplete(work);
        var ranked=verified.lines();var best=ranked.get(0);
        var incumbent=ranked.stream().filter(v->v.move().equals(seed.best().move())).findFirst().orElseThrow();
        if(counterplay){var selected=CoachingProof.selected(verified);best=ranked.stream().filter(v->v.move().equals(selected)).findFirst().orElseThrow();}
        if(incumbent.score()==best.score())best=incumbent;
        var book=ranked.stream().filter(v->v.move().equals(reference)&&!draws.contains(v.move())).findFirst().orElse(null);
        if(book!=null&&best.ending()==Ending.HORIZON&&book.ending()==Ending.HORIZON&&best.score()-book.score()<=180)best=book;
        var chosen=ranked.stream().filter(v->v.move().equals(played)).findFirst().orElseThrow();
        int other=ranked.stream().filter(v->!v.move().equals(played)).mapToInt(Variation::score).max().orElse(-LIMIT);
        boolean onlyMate=chosen.signedMatePlies()>0&&ranked.stream().noneMatch(v->!v.move().equals(played)&&v.signedMatePlies()>0);
        return new ReviewSearch(best,chosen,other,work.ordinaryPlies(),onlyMate,work,seed.ordinaryNodes());
    }

    private static ReviewSearch reviewSeed(ChessPosition position, Move played, Set<Move> draws, MatchAiPolicy.Search policy) {
        var root = new RootSearch(position, draws);
        var reference = OpeningRepertoire.CURRENT.reviewReply(position);
        if (reference != null && draws.contains(reference)) reference = null;
        var ranked = analyze(root, MatchAiPolicy.BASE_PLIES, position.legalMoves(), Objective.POSITION).ranked();
        var result = reviewAt(root, ranked, played, reference, MatchAiPolicy.BASE_PLIES, -LIMIT);
        var moves = new ArrayList<Move>();
        for (var line : ranked) moves.add(line.move());
        var budget = new SearchBudget(policy.extraNodes(), 1);
        final int window = 180;
        for (int depth = MatchAiPolicy.BASE_PLIES + 1; depth <= policy.maxPlies(); depth++) {
            try {
                var next = new ArrayList<>(deepen(root, moves, depth, budget, window, Map.of()).ranked());
                var leader = next.get(0);
                completeReviewLine(root, next, played, depth, budget);
                if (reference != null) completeReviewLine(root, next, reference, depth, budget);
                result = reviewAt(root, next, played, reference, depth, leader.score() - window);
                moves.remove(leader.move());
                moves.add(0, leader.move());
            } catch (BudgetExhausted exhausted) {
                break;
            }
        }
        return new ReviewSearch(result.best(),result.played(),result.alternativeScore(),result.depth(),result.onlyProvedMate(),null,policy.extraNodes()-budget.remaining);
    }

    private static void completeReviewLine(RootSearch root, List<Variation> lines, Move move, int depth, SearchBudget budget) {
        if (lines.stream().anyMatch(line -> line.move().equals(move))) return;
        int balance = material(root.position());
        var line = root.line(move, depth, LIMIT, budget, Objective.POSITION, balance);
        lines.add(new Variation(line.moves(), line.score(), line.balance() - balance, line.ending()));
    }

    private static ReviewSearch reviewAt(RootSearch root, List<Variation> ranked, Move played, Move reference, int depth, int alternativeFloor) {
        var chosen = ranked.stream().filter(line -> line.move().equals(played)).findFirst().orElseThrow();
        var leader = ranked.get(0);
        var book = ranked.stream().filter(line -> line.move().equals(reference)).findFirst().orElse(null);
        boolean useReference = book != null && leader.ending() == Ending.HORIZON && book.ending() == Ending.HORIZON
                && !root.repetitionOffers().contains(leader.move());
        var recommendation = useReference ? book : leader;
        int alternative = ranked.stream().filter(line -> !line.move().equals(played)).mapToInt(Variation::score)
                .reduce(alternativeFloor, Math::max);
        // Any other proved mate at this depth is within the root score window.
        boolean onlyMate = chosen.signedMatePlies() > 0 && ranked.stream()
                .noneMatch(line -> !line.move().equals(played) && line.signedMatePlies() > 0);
        return new ReviewSearch(recommendation, chosen, alternative, depth, onlyMate);
    }

    public static int offeredMaterial(ChessPosition position, Variation variation) {
        if (variation.line().size() < 2) return 0;
        var reply = position.playGenerated(variation.move()).playGenerated(variation.line().get(1));
        return material(position) - material(reply);
    }

    public static SearchReport botAnalysis(ChessPosition position, MatchSetup.Level level) {
        return botAnalysis(position, level, 0);
    }

    public static SearchReport botAnalysis(ChessPosition position, MatchSetup.Level level, int gap) {
        return botAnalysis(position, level, gap, Set.of());
    }

    static SearchReport botAnalysis(ChessPosition position, MatchSetup.Level level, int gap, Set<Move> repetitionOffers) {
        return botAnalysis(position, level, gap, repetitionOffers, List.of());
    }

    static SearchReport botAnalysis(ChessPosition position, MatchSetup.Level level, int gap, Set<Move> repetitionOffers,
                                    List<ChessPosition> repetitionHistory) {
        return botAnalysis(position,level,gap,repetitionOffers,repetitionHistory,0);
    }
    static SearchReport botAnalysis(ChessPosition position, MatchSetup.Level level, int gap, Set<Move> repetitionOffers,
                                    List<ChessPosition> repetitionHistory,int quietPlies) {
        return botAnalysis(position, level, gap, repetitionOffers, repetitionHistory, quietPlies, 0);
    }

    static SearchReport botAnalysis(ChessPosition position, MatchSetup.Level level, int gap, Set<Move> repetitionOffers,
                                    List<ChessPosition> repetitionHistory, int quietPlies, long openingChoice) {
        return botAnalysis(position, level, gap, repetitionOffers, repetitionHistory, quietPlies, openingChoice, null);
    }

    public static SearchReport botAnalysis(ChessPosition position, MatchSetup.Level level, int gap, Set<Move> repetitionOffers,
                                    List<ChessPosition> repetitionHistory, int quietPlies, long openingChoice, String openingPrefix) {
        boolean hard = level == MatchSetup.Level.HARD;
        var repertoire = gap == 0 ? OpeningRepertoire.CURRENT.playReply(position, level, openingChoice, openingPrefix) : null;
        var root = new RootSearch(position, repetitionOffers);
        var moves = repertoire == null ? position.legalMoves() : List.of(repertoire);
        int depth = level == MatchSetup.Level.BASIC && !bareKingMateEndgame(position)
                ? MatchAiPolicy.CURRENT.basicPlies : MatchAiPolicy.BASE_PLIES;
        var base = analyze(root, depth, moves, Objective.POSITION);
        if (depth < MatchAiPolicy.BASE_PLIES) return new SearchReport(base, depth, 0);
        var adaptive = hard && repertoire == null ? HardAdaptivePolicy.CURRENT : null;
        var searchPolicy = adaptive == null ? MatchAiPolicy.CURRENT.opponent(level) : adaptive.search();
        if (hard && repertoire == null && rookEndgame(position)) {
            var policy = MatchAiPolicy.CURRENT.rookEndgame;
            return rookEndgameSearch(root, searchPolicy,
                    Math.max(gap, policy.candidateGapCp()), base, repetitionHistory, policy, adaptive);
        }
        var ordinary = matchSearch(root, searchPolicy, gap, 0, hard && repertoire == null,
                hard && repertoire == null, base, adaptive,repetitionHistory,quietPlies);
        if (adaptive == null || gap != 0) return ordinary;
        var pressure = verifyCounterPressure(root, moves, ordinary, searchPolicy, adaptive.maxNodes());
        var evasion = verifyQueenCheckEvasion(root, moves, pressure, searchPolicy, adaptive.maxNodes());
        var checked = verifyMaintainedQueenThreat(root, moves, evasion, searchPolicy);
        var verified = verifyQueenConversionCheck(root, moves, checked, searchPolicy);
        var progressed = verifyProtectedPawnProgress(root, moves, verified, searchPolicy, repetitionHistory);
        var escorted = verifyQueenEscort(root, moves, progressed, searchPolicy, repetitionHistory);
        var shielded = verifyQueenInterposition(root, moves, escorted, searchPolicy, repetitionHistory);
        var escaped = verifyQueenCycleEscape(root, moves, shielded, searchPolicy, repetitionHistory);
        var sheltered = verifyQueenShelter(root, moves, escaped, searchPolicy, repetitionHistory);
        var verifiedEndgame = verifySupportedQueenCheck(root, moves, sheltered, searchPolicy, repetitionHistory);
        var supported = verifyQueenSupportFork(root, moves, verifiedEndgame, searchPolicy);
        var blockade = verifyQueenAgainstPromotionBlockade(root, moves, supported, searchPolicy, repetitionHistory);
        var guarded = verifyQuietPromotionGuard(root, moves, blockade, searchPolicy, repetitionHistory);
        var blockaded = verifyBishopPawnEnding(root, moves, guarded, searchPolicy, repetitionHistory);
        var unpinned = verifyPinnedKnightKingEscape(root, moves, blockaded, searchPolicy, repetitionHistory);
        var retreated = verifyKnightRetreatAheadOfQueenExchange(root, moves, unpinned, searchPolicy, repetitionHistory);
        var deflection = verifyDeflectionBeforeRepeatingCheck(root, moves, retreated, searchPolicy, repetitionHistory);
        var invasion = verifySupportedRookInvasion(root, moves, deflection, searchPolicy);
        return verifyQueenRookConversion(root, moves, invasion, searchPolicy, repetitionHistory);
    }

    private static boolean bareKingMateEndgame(ChessPosition position) {
        boolean hasMajor = false;
        for (int square = 0; square < 64; square++) {
            var piece = position.pieceAt(square);
            if (piece == null || piece.kind() == Kind.KING) continue;
            if (hasMajor || (piece.kind() != Kind.ROOK && piece.kind() != Kind.QUEEN)) return false;
            hasMajor = true;
        }
        return hasMajor;
    }

    public static SearchReport hintAnalysis(ChessPosition position) {
        var policy = MatchAiPolicy.CURRENT.hint;
        var repertoire = OpeningRepertoire.CURRENT.reply(position);
        return hintAnalysis(position, repertoire, policy, policy.search().extraNodes());
    }

    private static SearchReport hintAnalysis(ChessPosition position, Move repertoire, MatchAiPolicy.Hint policy, int nodes) {
        return hintAnalysis(position, repertoire, policy, hintBudget(nodes));
    }

    private static SearchBudget hintBudget(int nodes) {
        var budget = new SearchBudget(nodes, MatchAiPolicy.CURRENT.hint.tacticalExtensionPlies(),
                MatchAiPolicy.CURRENT.hardTranspositions.entryLimit(nodes));
        budget.checkOrderBonus = MatchAiPolicy.CURRENT.hardOrdering.checkBonus();
        budget.quietMoveOrdering = new QuietMoveOrdering();
        return budget;
    }

    private static SearchReport hintAnalysis(ChessPosition position, Move repertoire, MatchAiPolicy.Hint policy, SearchBudget budget) {
        var root = new RootSearch(position, Set.of());
        var moves = repertoire == null ? position.legalMoves() : List.of(repertoire);
        if (moves.isEmpty()) return new SearchReport(new Result(List.of()), 0, 0);
        int before = budget.remaining;
        Result best = new Result(List.of());
        Map<Move, Integer> shallowScores = Map.of();
        Map<Move, Integer> retainedCredits = Map.of();
        Set<Move> excludedRoots = Set.of();
        Set<Move> nonEquivalentRoots = Set.of();
        var horizonLeaders = new ArrayList<Move>();
        int completed = 0;
        // The seed, every completed horizon and frontier exchange share one charged budget.
        for (int depth = 1; depth <= policy.search().maxPlies(); depth++) {
            try {
                var confirmation = depth == MatchAiPolicy.BASE_PLIES + 1 ? shallowScores : Map.<Move, Integer>of();
                var evidence = confirmation.isEmpty() ? null : new HashMap<Move, Line>();
                var candidate = deepen(root, moves, depth, budget, policy.maxLossCp(), confirmation, evidence);
                if (depth == MatchAiPolicy.BASE_PLIES && repertoire == null
                        && candidate.best().size() == 1 && candidate.best().get(0).signedMatePlies() == 0
                        && MatchMaterial.victim(position, candidate.best().get(0).move()) == null
                        && attacksQueen(position, List.of(candidate.best().get(0).move()))
                        && policy.verificationRecapturePlies() > 0) {
                    // Confirm an already leading forcing idea, not every speculative queen attack.
                    budget.queenRecaptureExtension = 1;
                    try {
                        candidate = deepen(root, moves, depth, budget, policy.maxLossCp(), confirmation, evidence);
                    } catch (BudgetExhausted exhausted) {
                        // The ordinary horizon is already complete; keep it when confirmation runs out.
                    }
                }
                var outsideRawWindow = outsideRawHintWindow(evidence, policy.maxLossCp());
                var excluded = excludedHintRoots(position, candidate, outsideRawWindow, confirmation);
                if (!excluded.isEmpty()) candidate = new Result(candidate.ranked().stream()
                        .filter(line -> !excluded.contains(line.move())).collect(Collectors.toList()));
                if (candidate.ranked().isEmpty()) {
                    // The credited window may have hidden the exact alternative that disproved the offer.
                    var replacement = evidence.entrySet().stream().filter(entry -> entry.getValue().exact() && !excluded.contains(entry.getKey()))
                            .max(Comparator.comparingInt(entry -> entry.getValue().score())).orElseThrow();
                    var line = replacement.getValue();
                    int credit = line.ending() == Ending.HORIZON ? confirmation.getOrDefault(replacement.getKey(), 0) : 0;
                    candidate = new Result(List.of(new Variation(line.moves(), line.score() + credit,
                            line.balance() - material(position), line.ending())));
                }
                horizonLeaders.add(candidate.ranked().get(0).move());
                // A changed odd-horizon leader needs an equal-turn confirmation before replacing the completed ranking.
                if (depth > MatchAiPolicy.BASE_PLIES && depth % 2 == 1 && completed == depth - 1
                        && candidate.ranked().get(0).signedMatePlies() == 0
                        && !candidate.ranked().get(0).move().equals(best.ranked().get(0).move())) continue;
                best = candidate;
                completed = depth;
                retainedCredits = confirmation;
                excludedRoots = excluded;
                nonEquivalentRoots = outsideRawWindow;
                if (depth == MatchAiPolicy.BASE_PLIES && material(position) == 0) shallowScores = boundedShallowScores(position, candidate);
                if (candidate.ranked().get(0).signedMatePlies() > 0) break;
                var ordered = new ArrayList<>(moves);
                var leader = candidate.ranked().get(0).move();
                ordered.remove(leader);
                ordered.add(0, leader);
                moves = ordered;
            } catch (BudgetExhausted exhausted) {
                break;
            }
        }
        return new SearchReport(new Result(coachingOrder(position, best)), completed, before - budget.remaining,
                horizonLeaders, retainedCredits, excludedRoots, nonEquivalentRoots);
    }

    private static Set<Move> outsideRawHintWindow(Map<Move, Line> evidence, int gap) {
        if (evidence == null) return Set.of();
        int bestExact = evidence.values().stream().filter(Line::exact).mapToInt(Line::score).max().orElse(-LIMIT);
        if (bestExact == -LIMIT) return Set.of();
        // An unbounded lower child window makes a non-exact root value an upper bound.
        return evidence.entrySet().stream().filter(entry -> entry.getValue().score() < bestExact - gap)
                .map(Map.Entry::getKey).collect(Collectors.toSet());
    }

    private static Set<Move> excludedHintRoots(ChessPosition position, Result candidate, Set<Move> outsideRawWindow,
                                               Map<Move, Integer> credits) {
        // Historical credit cannot justify an immediate material offer already outside the raw window.
        // Balanced exchanges and uncertain historical challengers still need free comparison.
        var incumbent = candidate.ranked().get(0);
        return credits.getOrDefault(incumbent.move(), 0) > 0
                && incumbent.ending() == Ending.HORIZON
                && offeredMaterial(position, incumbent) > 0
                && outsideRawWindow.contains(incumbent.move())
                ? Set.of(incumbent.move()) : Set.of();
    }

    private static List<Variation> coachingOrder(ChessPosition position, Result result) {
        var ranked = new ArrayList<>(result.ranked());
        ranked.sort(Comparator.comparingInt(Variation::score).reversed()
                .thenComparing(Comparator.comparingInt((Variation line) -> ChessMatch.activity(position, line.move())).reversed())
                .thenComparing(line -> line.move().uci()));
        return ranked;
    }

    public static int positionValue(ChessPosition position, Side perspective) {
        int score = positionScore(position, material(position));
        return position.turn() == perspective ? score : -score;
    }

    private static int positionScore(ChessPosition position, int materialBalance) {
        return materialBalance + MatchPositionEvaluation.bonus(position);
    }

    public static List<Variation> recommendations(ChessPosition position) {
        return verifiedHints(position).lines();
    }

    public record HintSearch(List<Variation> lines, SearchReport comparison, int extraNodes, int seedDepth, int selectedDepth,
                      CoachingProof.Work proof) {
        public HintSearch(List<Variation> lines,SearchReport comparison,int extraNodes,int seedDepth,int selectedDepth){this(lines,comparison,extraNodes,seedDepth,selectedDepth,null);}
        public HintSearch {lines=List.copyOf(lines);if(proof!=null&&!proof.complete()&&(!lines.isEmpty()||comparison!=null))throw new IllegalArgumentException("Incomplete hint cannot publish scores");}
        public int totalNodes(){return extraNodes+(proof==null?0:proof.nodes());}
    }

    public static HintSearch verifiedHints(ChessPosition position) {
        return verifiedHints(position, MatchAiPolicy.CURRENT.hint.search().extraNodes());
    }

    /** Ordinary search keeps its ceiling; tactical verification has a separately configured, audited reserve. */
    public static HintSearch verifiedHints(ChessPosition position, int totalNodes) {
        var seed=seedHints(position,totalNodes);
        var scope=new ArrayList<>(seed.lines());
        if(seed.comparison()!=null)scope.addAll(seed.comparison().result().ranked());
        if(seed.proof()!=null||seed.lines().isEmpty()||!CoachingProof.needed(position,scope))return seed;
        return certifyHints(position,seed,CoachingProof.CURRENT);
    }

    public static HintSearch certifyHints(ChessPosition position,HintSearch seed,CoachingProof.Policy policy) {
        var roots=new java.util.LinkedHashSet<Move>();
        for(var line:seed.lines())roots.add(line.move());
        if(seed.comparison()!=null)for(var line:seed.comparison().result().ranked())roots.add(line.move());
        var scope=new ArrayList<>(seed.lines());if(seed.comparison()!=null)scope.addAll(seed.comparison().result().ranked());
        int tactical=CoachingProof.verificationPlies(position,scope,policy,MatchAiPolicy.CURRENT.hint.tacticalExtensionPlies());
        var proof=CoachingProof.compare(position,List.copyOf(roots),seed.selectedDepth(),Set.of(),policy,Set.copyOf(roots),tactical);
        if(proof.work().complete()) {
            var ranked=new ArrayList<>(proof.lines());HintPinSupport.sort(position,ranked);proof=new CoachingProof.Result(ranked,proof.work());
        }
        proof=CoachingProof.confirmLeader(position,proof,seed.lines().get(0).move(),policy);
        var work=proof.work().afterOrdinary(seed.extraNodes());
        if(!work.complete())return new HintSearch(List.of(),null,seed.extraNodes(),seed.seedDepth(),0,work);
        var result=new Result(proof.lines());
        var comparison=proof.lines().size()<2?null:new SearchReport(result,seed.selectedDepth(),0);
        var eligible=hintLines(result,MatchAiPolicy.CURRENT.hint).stream().filter(v->v.move().equals(result.ranked().get(0).move())||seed.lines().stream().anyMatch(original->original.move().equals(v.move()))).collect(Collectors.toList());
        return new HintSearch(eligible,comparison,seed.extraNodes(),seed.seedDepth(),seed.selectedDepth(),work);
    }

    private static HintSearch seedHints(ChessPosition position, int totalNodes) {
        if (totalNodes < 1_000 || totalNodes > 200_000) throw new IllegalArgumentException("Hint budget must be between 1,000 and 200,000 total nodes");
        var policy = MatchAiPolicy.CURRENT.hint;
        var repertoire = OpeningRepertoire.CURRENT.reply(position);
        int verificationLimit = Math.min(policy.verificationNodes(), repertoire == null
                ? totalNodes - totalNodes / 4 : totalNodes / 6);
        var budget = hintBudget(totalNodes);
        budget.reserve = verificationLimit;
        var seed = hintAnalysis(position, repertoire, policy, budget);
        budget.reserve = Math.max(0, budget.remaining - verificationLimit);
        var ranked = seed.result().ranked();
        var offered = hintLines(seed.result(), policy);
        var lines = Collections.unmodifiableList(offered.stream()
                .filter(line -> line == offered.get(0) || !seed.nonEquivalentRoots().contains(line.move()))
                .map(seed::rawLine).collect(Collectors.toList()));
        var legal = position.legalMoves();
        if (legal.size() < 2 || lines.isEmpty()) return hintSearch(lines, null, seed.extraNodes(), seed);

        var eligibleRoots = lines.get(0).signedMatePlies() == 0 ? ranked : lines;
        var roots = hintVerificationRoots(eligibleRoots, seed.horizonLeaders(), seed.excludedRoots());
        if (lines.get(0).signedMatePlies() == 0) roots = HintCandidateCoverage.expand(position, roots, seed.excludedRoots());
        int verificationNodes = budget.remaining;
        int shortlistNodes = 0;
        if (roots.size() == 1 && lines.get(0).signedMatePlies() == 0) {
            var shortlist = budget;
            var alternatives = new ArrayList<>(legal);
            alternatives.remove(roots.get(0));
            alternatives.removeAll(seed.excludedRoots());
            if (alternatives.isEmpty()) return hintSearch(lines, null, seed.extraNodes(), seed);
            try {
                var shallow = hintRootLines(position, alternatives, 2, Collections.nCopies(alternatives.size(), shortlist));
                var next = coachingOrder(position, new Result(shallow));
                roots.add(next.get(0).move());
                if (roots.size() < HINT_ROOT_LIMIT && next.size() > 1 && next.get(0).score() - next.get(1).score() <= policy.maxLossCp()) {
                    roots.add(next.get(1).move());
                }
            } catch (BudgetExhausted exhausted) {
                return hintSearch(lines, null, seed.extraNodes() + verificationNodes - shortlist.remaining, seed);
            }
            shortlistNodes = verificationNodes - shortlist.remaining;
        }
        if (roots.size() < 2) return hintSearch(lines, null, seed.extraNodes() + shortlistNodes, seed);
        // A known unresolved seed must not be restored when the deeper comparison runs out.
        resolveOfferedQueenPawnCapture(position, lines, budget);
        var comparison = verifyHintRoots(position, roots, budget, policy.search().maxPlies(), seed.depth());
        return verifiedHints(position, lines, seed, comparison, shortlistNodes, repertoire, policy, roots.size() > HINT_ROOT_LIMIT);
    }

    private record HintVerification(SearchReport search, List<Variation> balancedLines, boolean recaptureCheck,
                                    boolean queenClosure) { }

    private static ArrayList<Move> hintVerificationRoots(List<Variation> ranked, List<Move> horizonLeaders, Set<Move> excluded) {
        var roots = new ArrayList<Move>();
        roots.add(ranked.get(0).move());
        // A close challenger from another completed horizon is more informative than a third tied static line.
        for (int index = horizonLeaders.size() - 1; index >= 0 && roots.size() < HINT_ROOT_LIMIT; index--) {
            var move = horizonLeaders.get(index);
            if (!roots.contains(move) && !excluded.contains(move)) roots.add(move);
        }
        for (var line : ranked) {
            if (roots.size() == HINT_ROOT_LIMIT) break;
            if (!roots.contains(line.move())) roots.add(line.move());
        }
        return roots;
    }

    private static HintSearch verifiedHints(ChessPosition position, List<Variation> lines, SearchReport seed, HintVerification verified, int shortlistNodes,
                                            Move repertoire, MatchAiPolicy.Hint policy, boolean widerCoverage) {
        var comparison = verified.search();
        int used = seed.extraNodes() + shortlistNodes + comparison.extraNodes();
        var ranked = comparison.result().ranked();
        if (ranked.isEmpty()) return queenPawnCaptureNeedsRecapture(position, lines.get(0))
                ? new HintSearch(List.of(), null, used, seed.depth(), 0) : hintSearch(lines, null, used, seed);
        var original = lines.get(0);
        var best = ranked.get(0);
        boolean lostMateProof = original.signedMatePlies() != 0
                && (best.signedMatePlies() == 0 || best.score() < original.score());
        boolean shallowerBookReversal = repertoire != null && !best.move().equals(repertoire) && comparison.depth() < seed.depth();
        // Reversals use the total position score. A material swing at an unanswered ply proves neither line is better.
        var comparedOriginal = ranked.stream().filter(line -> line.move().equals(original.move())).findFirst().orElseThrow();
        boolean beatsLosingSeed = original.score() < 0 && best.score() > 0;
        boolean decisiveExactGain = (comparison.depth() == seed.depth() || comparison.depth() > seed.depth() && beatsLosingSeed)
                && original.line().size() <= comparison.depth() && best.score() - comparedOriginal.score() > policy.maxLossCp();
        boolean defensiveTie = best.score() == comparedOriginal.score() && best.signedMatePlies() == 0
                && HintPinSupport.reinforces(position, best.move())
                && ranked.stream().anyMatch(line -> line.score() == best.score() && !HintPinSupport.reinforces(position, line.move()));
        boolean unsupportedReversal = !decisiveExactGain && !defensiveTie && !best.move().equals(original.move()) && best.signedMatePlies() == 0
                && (comparison.depth() <= seed.depth() || !supportsAtEqualTurns(verified.balancedLines(), best.move(), original.move()));
        boolean shorterDivergentReplay = comparison.depth() < seed.depth() && !extendsLine(original, best);
        if(unsupportedReversal&&comparison.depth()>seed.depth()&&comparedOriginal.materialChange()<0
                &&CoachingProof.shortCheckingLine(position,original,seed.depth()))
            return confirmCheckingHint(position,ranked.stream().map(Variation::move).collect(Collectors.toList()),original.move(),used,seed.depth(),CoachingProof.CURRENT);
        if (lostMateProof || shallowerBookReversal || unsupportedReversal || shorterDivergentReplay) {
            if (verified.queenClosure()) {
                // Keep the incumbent, but only its actually scored, closed continuation.
                return new HintSearch(List.of(comparedOriginal), null, used, seed.depth(), comparison.depth());
            }
            if (queenPawnCaptureNeedsRecapture(position, original)) return new HintSearch(List.of(), null, used, seed.depth(), 0);
            return hintSearch(lines, null, used, seed);
        }
        var eligible = hintLines(comparison.result(), policy).stream()
                .filter(line -> line.move().equals(best.move()) || !seed.nonEquivalentRoots().contains(line.move())).collect(Collectors.toList());
        if (defensiveTie) eligible.removeIf(line -> !line.move().equals(best.move()));
        if (verified.recaptureCheck()) {
            // A selective challenger can replace the leader, but cannot manufacture additional equivalent offers.
            eligible.removeIf(line -> !line.move().equals(best.move())
                    && lines.stream().noneMatch(saved -> saved.move().equals(line.move())));
        }
        var replays = eligible.stream().map(line -> verified.queenClosure() ? line : lines.stream().filter(saved -> extendsLine(saved, line))
                .findFirst().orElse(line)).collect(Collectors.toList());
        int comparisonSize = widerCoverage ? ranked.size()
                : best.signedMatePlies() == 0 ? Math.min(ranked.size(), Math.max(2, eligible.size())) : eligible.size();
        comparison = new SearchReport(new Result(ranked.subList(0, comparisonSize)), comparison.depth(), comparison.extraNodes());
        return new HintSearch(Collections.unmodifiableList(replays), comparison.result().ranked().size() > 1 ? comparison : null,
                used, seed.depth(), comparison.depth());
    }

    private static HintSearch hintSearch(List<Variation> lines, SearchReport comparison, int used, SearchReport seed) {
        return new HintSearch(lines, comparison, used, seed.depth(), comparison == null ? seed.depth() : comparison.depth());
    }

    public static HintSearch confirmCheckingHint(ChessPosition position,List<Move> roots,Move incumbent,int ordinaryNodes,int seedDepth,CoachingProof.Policy policy) {
        var proof=CoachingProof.counterplay(position,roots,incumbent,MatchAiPolicy.CURRENT.hint.tacticalExtensionPlies(),policy,Set.of(),Set.copyOf(roots));
        var work=proof.work().afterOrdinary(ordinaryNodes);
        if(!work.complete())return new HintSearch(List.of(),null,ordinaryNodes,seedDepth,0,work);
        var choice=work.counterplay();Move selected=CoachingProof.selected(proof);
        var line=proof.lines().stream().filter(v->v.move().equals(selected)).findFirst().orElseThrow();
        var others=proof.lines().stream().filter(v->!v.move().equals(selected)&&v.score()<=line.score()).collect(Collectors.toList());
        var compared=new ArrayList<Variation>();compared.add(line);compared.addAll(others);
        boolean accepted=choice!=null&&choice.accepted();
        return new HintSearch(List.of(line),accepted&&compared.size()>1?new SearchReport(new Result(compared),work.ordinaryPlies(),0):null,ordinaryNodes,seedDepth,work.ordinaryPlies(),work);
    }

    private static boolean extendsLine(Variation replay, Variation compared) {
        int length = compared.line().size();
        return replay.line().size() > length && replay.line().subList(0, length).equals(compared.line());
    }

    private static boolean supportsAtEqualTurns(List<Variation> lines, Move proposed, Move incumbent) {
        if (lines.isEmpty()) return false;
        var next = lines.stream().filter(line -> line.move().equals(proposed)).findFirst().orElseThrow();
        var previous = lines.stream().filter(line -> line.move().equals(incumbent)).findFirst().orElseThrow();
        return next.score() > previous.score();
    }

    /** Verifies both root moves with full windows and one completed horizon. */
    public static java.util.Optional<HintComparison> compareHints(ChessPosition position, Move preferred, Move alternative) {
        var legal = position.legalMoves();
        if (legal.size() < 2 || !legal.contains(preferred)
                || alternative != null && (!legal.contains(alternative) || alternative.equals(preferred))) {
            return java.util.Optional.empty();
        }
        var policy = MatchAiPolicy.CURRENT.hint;
        var roots = alternative == null ? legal : List.of(preferred, alternative);
        var comparison = verifyHintRoots(position, roots, policy.verificationNodes(), policy.search().maxPlies()).search();
        var lines = comparison.result().ranked();
        var publicHint=verifiedHints(position);
        if(publicHint.proof()!=null&&publicHint.proof().roots().contains(preferred)
                    &&(alternative==null||publicHint.proof().roots().contains(alternative))) {
                if(!publicHint.proof().complete()||publicHint.comparison()==null)return java.util.Optional.empty();
                comparison=publicHint.comparison();lines=comparison.result().ranked().stream()
                        .filter(v->alternative==null||v.move().equals(preferred)||v.move().equals(alternative)).collect(Collectors.toList());
        } else if(CoachingProof.needed(position,lines)) {
                var proof=CoachingProof.compare(position,roots,comparison.depth(),Set.of(),CoachingProof.CURRENT,Set.of(preferred));
                if(!proof.work().complete())return java.util.Optional.empty();
                lines=proof.lines();
        }
        if (alternative == null && !lines.isEmpty()) {
            var selected = lines.stream().filter(line -> line.move().equals(preferred)).findFirst().orElseThrow();
            var other = lines.stream().filter(line -> !line.move().equals(preferred)).findFirst().orElseThrow();
            lines = new ArrayList<>(List.of(selected, other));
            lines.sort(RANK);
        }
        return lines.isEmpty() ? java.util.Optional.empty()
                : java.util.Optional.of(HintComparison.of(position, lines.get(0), lines.get(1), comparison.depth()));
    }

    private static HintVerification verifyHintRoots(ChessPosition position, List<Move> moves, int nodes, int maxPlies) {
        var budget = hintBudget(nodes);
        budget.queenRecaptureExtension = attacksQueen(position, moves)
                ? Math.min(1, MatchAiPolicy.CURRENT.hint.verificationRecapturePlies()) : 0;
        return verifyHintRoots(position, moves, budget, maxPlies);
    }

    private static HintVerification verifyHintRoots(ChessPosition position, List<Move> moves, SearchBudget budget, int maxPlies) {
        return verifyHintRoots(position, moves, budget, maxPlies, MatchAiPolicy.BASE_PLIES);
    }

    private static HintVerification verifyHintRoots(ChessPosition position, List<Move> moves, SearchBudget budget, int maxPlies,
                                                   int seedDepth) {
        // A checking pawn reply can push the recapture of a valuable victim beyond the frontier.
        // Keep seed, ordinary opponent and display searches unchanged; all extra visits use this budget.
        budget.recaptureExtension = competingCaptures(position, moves)
                ? MatchAiPolicy.CURRENT.hint.verificationRecapturePlies() : 0;
        int before = budget.remaining;
        var budgets = Collections.nCopies(moves.size(), budget);
        List<Variation> ranked = List.of();
        List<Variation> balanced = List.of();
        List<Variation> latestEven = List.of();
        int completed = 0;
        boolean queenClosure = false;
        for (int depth = 2; depth <= maxPlies; depth++) {
            try {
                var candidate = hintRootLines(position, moves, depth, budgets);
                // Preliminary comparisons must not displace the already completed seed frontier.
                if (depth >= seedDepth && resolveOfferedQueenPawnCapture(position, candidate, budget)) {
                    candidate = hintRootLines(position, moves, depth, budgets);
                    // Earlier even-horizon values used another frontier mode.
                    latestEven = List.of();
                }
                ranked = candidate;
                queenClosure = budget.queenPieceRecaptureExtension > 0;
                balanced = latestEven;
                if (depth % 2 == 0) latestEven = ranked;
                completed = depth;
            } catch (BudgetExhausted exhausted) {
                break;
            }
        }
        return new HintVerification(new SearchReport(new Result(ranked), completed, before - budget.remaining), balanced,
                budget.recaptureExtension > 0 || budget.queenPieceRecaptureExtension > 0 || budget.queenRecaptures > 0, queenClosure);
    }

    private static boolean competingCaptures(ChessPosition position, List<Move> moves) {
        boolean capturesPawn = false;
        boolean forcingReply = false;
        if (moves.size() < 2) return false;
        for (var move : moves) {
            var victim = MatchMaterial.victim(position, move);
            if (victim == null) return false;
            capturesPawn |= victim.kind() == Kind.PAWN;
            if (victim.kind() != Kind.PAWN) {
                var after = position.playGenerated(move);
                forcingReply |= after.legalCapturesAndPromotions().stream().anyMatch(reply ->
                        after.pieceAt(reply.from()).kind() == Kind.PAWN
                                && MatchMaterial.victim(after, reply) != null && after.playGenerated(reply).isCheck());
            }
        }
        return forcingReply && capturesPawn;
    }

    private static boolean resolveOfferedQueenPawnCapture(ChessPosition position, List<Variation> ranked, SearchBudget budget) {
        if (budget.queenPieceRecaptureExtension > 0 || ranked.isEmpty()
                || MatchAiPolicy.CURRENT.hint.verificationRecapturePlies() == 0) return false;
        if (!queenPawnCaptureNeedsRecapture(position, ranked.get(0))) return false;
        // Re-run every compared root, not just the displayed line, within the same allowance.
        budget.queenPieceRecaptureExtension = MatchAiPolicy.CURRENT.hint.verificationRecapturePlies();
        return true;
    }

    private static boolean queenPawnCaptureNeedsRecapture(ChessPosition position, Variation variation) {
        var path = variation.line();
        if (path.isEmpty()) return false;
        var before = position;
        for (int index = 0; index < path.size() - 1; index++) before = before.playGenerated(path.get(index));
        var move = path.get(path.size() - 1);
        var victim = MatchMaterial.victim(before, move);
        var after = before.playGenerated(move);
        return victim != null && victim.kind() == Kind.PAWN && nonPawnCanRecaptureQueen(after, move.to());
    }

    private static boolean attacksQueen(ChessPosition position, List<Move> moves) {
        for (var move : moves) {
            var after = position.playGenerated(move);
            for (int square = 0; square < 64; square++) {
                var victim = after.pieceAt(square);
                if (victim != null && victim.kind() == Kind.QUEEN && victim.side() != position.turn()
                        && after.attacksFrom(move.to(), square) && !position.attacksFrom(move.from(), square)) return true;
            }
        }
        return false;
    }

    private static List<Variation> hintRootLines(ChessPosition position, List<Move> moves, int depth, List<SearchBudget> budgets) {
        var root = new RootSearch(position, Set.of());
        int balance = material(position);
        var ranked = new ArrayList<Variation>(moves.size());
        for (int index = 0; index < moves.size(); index++) {
            var line = root.line(moves.get(index), depth, LIMIT, budgets.get(index), Objective.POSITION, balance);
            ranked.add(new Variation(line.moves(), line.score(), line.balance() - balance, line.ending()));
        }
        HintPinSupport.sort(position, ranked);
        return ranked;
    }

    public static int positionEstimate(ChessPosition position, int fallback) {
        var policy = MatchAiPolicy.CURRENT.evaluation;
        var budget = new SearchBudget(policy.nodes(), 2);
        int estimate = fallback;
        try {
            // Start with equal turns for both sides, then admit bounded evidence from the next ply.
            var even = search(position, 2, 0, -LIMIT, LIMIT, budget, Objective.POSITION);
            if (even.ending() != Ending.HORIZON) {
                return estimate;
            }
            estimate = even.score();
            var odd = search(position, 3, 0, -LIMIT, LIMIT, budget, Objective.POSITION);
            if (odd.ending() == Ending.HORIZON) {
                int correction = (odd.score() - estimate) / 2;
                int limit = policy.maxHorizonCorrectionCp();
                estimate += Math.max(-limit, Math.min(limit, correction));
                if ((long) even.score() * estimate < 0) {
                    // A sign reversal needs a second horizon with equal turns.
                    var confirmation = search(position, 4, 0, -LIMIT, LIMIT, budget, Objective.POSITION);
                    if (confirmation.ending() == Ending.HORIZON) estimate = (even.score() + confirmation.score()) / 2;
                }
            }
        } catch (BudgetExhausted exhausted) {
            // Keep the last complete estimate when the display budget is used up.
        }
        return estimate;
    }

    public static List<Variation> hintLines(Result result, MatchAiPolicy.Hint policy) {
        if (result.ranked().isEmpty()) return List.of();
        Variation best = result.ranked().get(0);
        var selected = new ArrayList<Variation>();
        for (Variation line : result.ranked()) {
            if (selected.size() == policy.maxVariants()) break;
            if (best.signedMatePlies() != 0 || line.signedMatePlies() != 0) {
                if (line.score() != best.score()) break;
            } else if (best.score() - line.score() > policy.maxLossCp()) break;
            selected.add(line);
        }
        return List.copyOf(selected);
    }

    private static SearchReport matchSearch(RootSearch root, MatchAiPolicy.Search policy, int gap, int tacticalExtension,
                                            boolean confirmAcrossHorizons, boolean prioritizeChecks, Result base) {
        return matchSearch(root, policy, gap, tacticalExtension, confirmAcrossHorizons, prioritizeChecks, base, null);
    }

    private static SearchReport matchSearch(RootSearch root, MatchAiPolicy.Search policy, int gap, int tacticalExtension,
                                            boolean confirmAcrossHorizons, boolean prioritizeChecks, Result base,
                                            HardAdaptivePolicy adaptive) {
        return matchSearch(root,policy,gap,tacticalExtension,confirmAcrossHorizons,prioritizeChecks,base,adaptive,List.of(),0);
    }

    private static SearchReport matchSearch(RootSearch root, MatchAiPolicy.Search policy, int gap, int tacticalExtension,
                                            boolean confirmAcrossHorizons, boolean prioritizeChecks, Result base,
                                            HardAdaptivePolicy adaptive,List<ChessPosition> history,int quietPlies) {
        int completed = MatchAiPolicy.BASE_PLIES;
        Result best = base;
        if (policy.maxPlies() == completed || best.ranked().isEmpty() || best.ranked().get(0).signedMatePlies() == 1) {
            return new SearchReport(best, completed, 0);
        }
        var moves = new ArrayList<Move>();
        for (var line : best.ranked()) moves.add(line.move());
        if (prioritizeChecks) orderCheckingRootMovesFirst(root.position(), moves);
        // In an unequal position, let the deeper search resolve immediate material recovery on its own.
        var shallowScores = confirmAcrossHorizons && material(root.position()) == 0
                ? boundedShallowScores(root.position(), best) : Map.<Move, Integer>of();
        int transpositionLimit = prioritizeChecks
                ? MatchAiPolicy.CURRENT.hardTranspositions.entryLimit(policy.extraNodes()) : 0;
        if (adaptive != null && adaptive.maxNodes() < policy.extraNodes()) {
            policy = new MatchAiPolicy.Search(policy.maxPlies(), adaptive.maxNodes());
        }
        var budget = new SearchBudget(policy.extraNodes(), tacticalExtension, transpositionLimit);
        budget.adaptive = adaptive == null ? null : adaptive.budget(root.position());
        budget.checkOrderBonus = prioritizeChecks ? MatchAiPolicy.CURRENT.hardOrdering.checkBonus() : 0;
        budget.principalVariationSearch = prioritizeChecks && tacticalExtension == 0;
        budget.quietMoveOrdering = prioritizeChecks ? new QuietMoveOrdering() : null;
        budget.verifyFilePinRecapture = prioritizeChecks;
        budget.verifyAdvancedPawnExchange = prioritizeChecks && hasContestedAdvancedPawn(root.position(), moves);
        budget.orderNativeReplies = prioritizeChecks && hasFilePinnedKnight(root.position(), root.position().turn());
        int exchangeLimit = MatchAiPolicy.CURRENT.pawnExchangeNodes;
        var pawnCandidate = prioritizeChecks && gap == 0 && exchangeLimit > 0 && !shallowScores.isEmpty() && !root.position().isCheck()
                ? pawnExchangeCandidate(root.position(), base) : null;
        int exchangeNodes = pawnCandidate == null ? 0 : Math.min(exchangeLimit, policy.extraNodes() / 6);
        Move evenLeader = null;
        int evenScore = 0;
        Move earlierEvenLeader = null;
        Map<Move, Line> lastEvenRoots = Map.of();
        Map<Move, Line> lastOddRoots = Map.of();
        boolean exhaustedHorizon = false;
        boolean pendingPawnRecapture = false;
        boolean openingMaterial = MatchPositionEvaluation.phase(root.position()) >= QueenReplyPolicy.CURRENT.minimumPhase();
        for (int depth = completed + 1; depth <= policy.maxPlies(); depth++) {
            try {
                boolean queenReply = prioritizeChecks && gap == 0 && completed == depth - 1 && depth % 2 == 0
                        && evenLeader != null && QueenReplyPolicy.CURRENT.verifies(root.position(), best.ranked().get(0), completed);
                budget.rootPrediction = queenReply ? evenScore : null;
                if (queenReply) {
                    // Confirm the prior even-horizon leader by searching every root at H6, never by returning H4.
                    moves.remove(evenLeader);
                    moves.add(0, evenLeader);
                    if (!budget.reuseFrontierWork) budget.reuseFrontierWork();
                    if (budget.adaptive != null) budget.adaptive.exchangeProof(true);
                }
                // Give Hard a two-horizon ranking if the next full iteration cannot finish.
                var confirmation = depth == MatchAiPolicy.BASE_PLIES + 1 ? shallowScores : Map.<Move, Integer>of();
                if (depth == MatchAiPolicy.BASE_PLIES + 2 && exchangeNodes > 0 && best.ranked().get(0).ending() == Ending.HORIZON
                        && !best.ranked().get(0).move().equals(pawnCandidate)) {
                    budget.reserve = Math.min(exchangeNodes, budget.remaining);
                }
                boolean closePawnReply = prioritizeChecks && depth == policy.maxPlies()
                        && completed == depth - 1 && unresolvedPawnRecapture(root.position(), best.ranked().get(0), completed);
                pendingPawnRecapture = closePawnReply;
                if (!queenReply && !closePawnReply) {
                    if (prioritizeChecks && adaptive != null && gap == 0 && depth == MatchAiPolicy.BASE_PLIES + 2) {
                        var deflection = verifyPasserDeflection(root, moves, best, depth, budget, transpositionLimit);
                        if (deflection != null) {
                            return new SearchReport(new Result(List.of(deflection)), depth, policy.extraNodes() - budget.remaining);
                        }
                    }
                    if (prioritizeChecks && adaptive != null && gap == 0 && depth == MatchAiPolicy.BASE_PLIES + 3) {
                        var attack = verifyQuietRookAttack(root, moves, best.ranked().get(0), completed, budget, transpositionLimit);
                        if (attack != null) {
                            return new SearchReport(new Result(List.of(attack)), completed, policy.extraNodes() - budget.remaining);
                        }
                        var support = verifyPinnedKnightRookShelter(root, moves, best.ranked().get(0), depth,
                                budget, transpositionLimit, history);
                        if (support != null) {
                            return new SearchReport(new Result(List.of(support)), depth, policy.extraNodes() - budget.remaining);
                        }
                        var redirect = verifyQueenCheckRedirection(root, moves, best, depth, budget, transpositionLimit);
                        if (redirect != null) {
                            return new SearchReport(new Result(List.of(redirect)), depth + 1, policy.extraNodes() - budget.remaining);
                        }
                    }
                }
                Map<Move, Line> evidence = closePawnReply ? new HashMap<>() : null;
                if (prioritizeChecks && !budget.reuseFrontierWork
                        && unresolvedPawnRecapture(root.position(), best.ranked().get(0), completed)
                        && (completed > MatchAiPolicy.BASE_PLIES || root.position().playGenerated(best.ranked().get(0).move()).isCheck())) {
                    budget.reuseFrontierWork();
                    if (budget.adaptive != null) budget.adaptive.exchangeProof(true);
                }
                if (depth == MatchAiPolicy.BASE_PLIES + 3 && completed == depth - 1 && budget.adaptive != null && gap == 0) {
                    earlierEvenLeader = evenLeader;
                    lastEvenRoots = new HashMap<>();
                    evidence = lastEvenRoots;
                }
                if (depth == MatchAiPolicy.BASE_PLIES + 2 && budget.adaptive != null && gap == 0) {
                    lastOddRoots = new HashMap<>();
                    evidence = lastOddRoots;
                }
                if (!queenReply && !closePawnReply && evidence == lastEvenRoots && evidence != null
                        && prioritizeChecks && budget.reserve == 0) {
                    var incumbent = best.ranked().get(0);
                    if (incumbent.ending() == Ending.HORIZON && incumbent.score() > -POLICY.values[Kind.PAWN.ordinal()]
                            && !root.position().playGenerated(incumbent.move()).isCheck()
                            && !forcingChecks(root, moves, incumbent.move()).isEmpty()) {
                        budget.interruptedCheckScore = incumbent.score();
                    }
                }
                var candidate = deepen(root, moves, depth, budget, gap, confirmation, evidence);
                budget.interruptedCheckScore = null;
                if (budget.adaptive != null) budget.adaptive.completed(depth);
                if (prioritizeChecks && candidate.ranked().get(0).signedMatePlies() > 0) {
                    // The earlier horizons already had a chance to prove a shorter mate.
                    return new SearchReport(candidate, depth, policy.extraNodes() - budget.remaining);
                }
                boolean sameLeader = stableHardLeader(best.ranked().get(0).move(), candidate);
                boolean verifiedQueenReply = queenReply && !sameLeader
                        && corroboratedEvenLeader(root, best.ranked().get(0).move(), candidate, depth, budget);
                boolean verifiedPawnRace = prioritizeChecks && gap == 0 && depth == policy.maxPlies()
                        && depth % 2 == 0 && !sameLeader
                        && PawnBlockadePolicy.CURRENT.confirms(root.position(), candidate.ranked().get(0).move())
                        && corroboratedEvenLeader(root, best.ranked().get(0).move(), candidate, depth, budget);
                if (closePawnReply && !sameLeader
                        && closedPawnRecapture(root.position(), best.ranked().get(0), candidate, evidence.get(moves.get(0)))) {
                    return new SearchReport(candidate, depth, policy.extraNodes() - budget.remaining);
                }
                if (prioritizeChecks && depth == policy.maxPlies()
                        && !sameLeader && !verifiedQueenReply && !verifiedPawnRace
                        && !closedPawnRecapture(root.position(), best.ranked().get(0), candidate,
                                evidence == null ? null : evidence.get(moves.get(0)))) {
                    var promotion = confirmPromotionExchange(root, best.ranked().get(0).move(),
                            candidate.ranked().get(0), depth, budget);
                    if (promotion != null) {
                        candidate = new Result(List.of(promotion));
                    } else if (adaptive == null || gap != 0 || depth % 2 != 0
                            || openingMaterial && best.ranked().get(0).score() >= 0) {
                        break;
                    } else if (!recoversEvenHorizonLoss(root, best.ranked().get(0).move(), candidate, depth, budget)) {
                        var incumbent = best.ranked().get(0);
                        var verified = confirmQueenDeflection(root, incumbent.move(), candidate, depth, budget, transpositionLimit);
                        if (verified == null && depth == MatchAiPolicy.BASE_PLIES + 3) {
                            var leader = candidate.ranked().get(0);
                            verified = verifyEvenComparison(root, incumbent, leader.move(), depth - 2,
                                    depth, budget, transpositionLimit, 2, leader.move().equals(evenLeader));
                            if (verified == null && leader.score() < 0) {
                                verified = verifyEvenComparison(root, incumbent, leader.move(), depth - 1,
                                        depth, budget, transpositionLimit, 2, false);
                            }
                            if (verified == null && incumbent.score() < 0 && leader.score() < 0) {
                                var incumbentAtDepth = lastEvenRoots.get(incumbent.move());
                                var leaderAtDepth = lastEvenRoots.get(leader.move());
                                if (incumbentAtDepth != null && incumbentAtDepth.exact() && leaderAtDepth != null
                                        && leaderAtDepth.exact() && leaderAtDepth.score() > incumbentAtDepth.score()) {
                                    verified = verifyEvenLeader(root, incumbent.move(), leader.move(), depth + 1,
                                            budget, transpositionLimit);
                                    if (verified != null) {
                                        return new SearchReport(new Result(List.of(verified)), depth + 1,
                                                policy.extraNodes() - budget.remaining);
                                    }
                                }
                            }
                        }
                        if (verified == null && depth == MatchAiPolicy.BASE_PLIES + 3) {
                            verified = confirmPromotionSupport(root, moves, incumbent, depth, budget, transpositionLimit);
                        }
                        if (verified == null && depth == MatchAiPolicy.BASE_PLIES + 3) {
                            var shelter = verifyQuietKing(root, incumbent, candidate.ranked().get(0), lastEvenRoots,
                                    depth + 1, budget, transpositionLimit);
                            if (shelter != null) {
                                return new SearchReport(new Result(List.of(shelter)), depth + 1,
                                        policy.extraNodes() - budget.remaining);
                            }
                        }
                        if (verified == null && depth == MatchAiPolicy.BASE_PLIES + 3) {
                            var leader = candidate.ranked().get(0).move();
                            verified = verifyCheckingRookCapture(root, incumbent, leader, lastEvenRoots,
                                    depth, budget, transpositionLimit);
                        }
                        if (verified == null) break;
                        candidate = new Result(List.of(verified));
                    }
                }
                if (sameLeader && prioritizeChecks && adaptive != null && gap == 0 && depth == policy.maxPlies()
                        && depth == MatchAiPolicy.BASE_PLIES + 3 && candidate.ranked().get(0).score() < 0) {
                    // Revisit the earlier even leader if the completed search still sees a loss.
                    var verified = verifyEvenComparison(root, candidate.ranked().get(0), evenLeader, depth - 1,
                            depth, budget, transpositionLimit, 2, false);
                    if (verified != null) candidate = new Result(List.of(verified));
                }
                // The later capture has no opponent reply at an odd horizon. Keep the completed even ranking.
                if (prioritizeChecks && gap == 0 && MatchAiPolicy.CURRENT.preservePawnCapture && depth % 2 == 1
                        && completed == depth - 1 && defersPawnCapture(root.position(), best.ranked().get(0), candidate.ranked().get(0), depth)) {
                    continue;
                }
                if (budget.adaptive != null && gap == 0 && depth == MatchAiPolicy.BASE_PLIES + 2
                        && exchangeNodes > 0 && candidate.ranked().get(0).ending() == Ending.HORIZON
                        && !candidate.ranked().get(0).move().equals(pawnCandidate)) {
                    int available = budget.remaining;
                    var verification = new SearchBudget(available, 2);
                    verification.adaptive = budget.adaptive;
                    verification.adaptiveOffset = policy.extraNodes() - budget.remaining;
                    budget.adaptive.exchangeProof(true);
                    Variation capture;
                    try {
                        capture = verifyPawnExchange(root, candidate.ranked().get(0).move(), pawnCandidate,
                                depth, verification);
                    } finally {
                        budget.adaptive.exchangeProof(false);
                    }
                    budget.remaining -= available - verification.remaining;
                    if (capture != null) candidate = new Result(List.of(capture));
                }
                best = candidate;
                completed = depth;
                if (depth % 2 == 0) {
                    evenLeader = best.ranked().get(0).move();
                    evenScore = best.ranked().get(0).score();
                }
                if (budget.adaptive != null) budget.adaptive.completed(completed);
                budget.reserve = 0;
                var leader = best.ranked().get(0).move();
                moves.remove(leader);
                moves.add(0, leader);
            }
            catch (BudgetExhausted exhausted) {
                if (depth == MatchAiPolicy.BASE_PLIES + 3 && budget.interruptedCheckScore != null) {
                    budget.interruptedCheckScore = null;
                }
                exhaustedHorizon = true;
                break;
            }
        }
        if (completed == MatchAiPolicy.BASE_PLIES + 1 && budget.reserve > 0) {
            var verification = new SearchBudget(budget.reserve, 2);
            var capture = verifyPawnExchange(root, best.ranked().get(0).move(), pawnCandidate, completed, verification);
            budget.remaining -= budget.reserve - verification.remaining;
            if (capture != null) best = new Result(List.of(capture));
        }
        if (exhaustedHorizon && pendingPawnRecapture) {
            return new SearchReport(best, completed, policy.extraNodes() - budget.remaining);
        }
        int pawnProofCache = Math.max(0, transpositionLimit - budget.transpositions.size());
        if (exhaustedHorizon && prioritizeChecks && adaptive != null && gap == 0 && completed == MatchAiPolicy.BASE_PLIES + 2) {
            budget.reserve = 0;
            var incumbent = best.ranked().get(0);
            var verified = lastEvenRoots.isEmpty()
                    ? verifyInterruptedCapture(root, incumbent, evenLeader, lastOddRoots.get(evenLeader),
                            completed + 1, budget, transpositionLimit)
                    : null;
            if (verified == null && lastEvenRoots.isEmpty() && evenScore <= -POLICY.values[Kind.PAWN.ordinal()]) {
                var sacrifice = verifyRookSacrifice(root, moves, incumbent, completed, budget, history, quietPlies);
                if (sacrifice != null) {
                    return new SearchReport(new Result(List.of(sacrifice)), completed, policy.extraNodes() - budget.remaining);
                }
            }
            if (verified == null) {
                verified = verifyFileShelter(root, moves, incumbent, lastEvenRoots.get(incumbent.move()),
                        completed + 1, budget, transpositionLimit);
                if (verified != null) {
                    return new SearchReport(new Result(List.of(verified)), completed + 1,
                            policy.extraNodes() - budget.remaining);
                }
            }
            if (verified == null) {
                verified = verifyPasserRelease(root, incumbent, lastEvenRoots.get(incumbent.move()), evenLeader,
                        completed, budget, history, quietPlies);
                if (verified != null) {
                    return new SearchReport(new Result(List.of(verified)), completed,
                            policy.extraNodes() - budget.remaining);
                }
            }
            if (verified == null) {
                verified = verifyQueenCounterattack(root, moves, incumbent, lastEvenRoots.get(incumbent.move()),
                        completed + 2, budget, transpositionLimit);
                if (verified != null) {
                    return new SearchReport(new Result(List.of(verified)), completed + 2,
                            policy.extraNodes() - budget.remaining);
                }
            }
            if (verified == null) verified = confirmRookExchange(root, moves, incumbent, budget, transpositionLimit);
            if (verified == null) {
                verified = verifyPreparedQueenCheck(root, moves, incumbent, lastEvenRoots.get(incumbent.move()),
                        completed, budget, history, quietPlies);
                if (verified != null) {
                    return new SearchReport(new Result(List.of(verified)), completed, policy.extraNodes() - budget.remaining);
                }
            }
            if (verified == null) {
                verified = confirmInterruptedCheck(root, moves, incumbent, lastEvenRoots, completed + 2,
                        budget, transpositionLimit);
                if (verified != null) {
                    return new SearchReport(new Result(List.of(verified)), completed + 2,
                            policy.extraNodes() - budget.remaining);
                }
            }
            if (verified == null) {
                verified = verifyQueenShield(root, moves, incumbent, lastEvenRoots.get(incumbent.move()),
                        completed + 1, budget, transpositionLimit);
            }
            if (verified == null) verified = confirmTacticalFrontier(root, moves, incumbent, budget, transpositionLimit);
            if (verified == null && evenScore >= 0 && (!openingMaterial || incumbent.score() < 0
                    || minorThreatensMajorAfterQuietPawn(root.position(), incumbent.move(), evenLeader))) {
                verified = verifyEvenComparison(root, incumbent, evenLeader, completed - 1,
                        completed + 1, budget, transpositionLimit, 0, false);
                if (verified == null) {
                    verified = verifyEvenComparison(root, incumbent, evenLeader, completed - 1,
                            completed + 1, budget, transpositionLimit, 2, false);
                }
            }
            if (verified == null) {
                var previous = lastEvenRoots.get(incumbent.move());
                if (previous != null && previous.exact() && previous.ending() == Ending.HORIZON && previous.score() < 0) {
                    Move contender = strongestExactAlternative(moves, lastEvenRoots, incumbent.move());
                    if (contender != null && lastEvenRoots.get(contender).score() > previous.score()
                            && (!contender.equals(evenLeader) || evenScore < 0)) {
                        verified = verifyEvenComparison(root, incumbent, contender, completed - 1,
                                completed + 1, budget, transpositionLimit, 2, false);
                    }
                }
            }
            if (verified != null) {
                return new SearchReport(new Result(List.of(verified)), completed + 1, policy.extraNodes() - budget.remaining);
            }
        }
        if(prioritizeChecks&&gap==0) {
            var promotion=confirmPawnPlan(root,budget,policy,completed,pawnProofCache,history,quietPlies);
            if(promotion!=null)return promotion;
        }
        if (completed == MatchAiPolicy.BASE_PLIES + 3 && earlierEvenLeader != null
                && best.ranked().get(0).score() < 0 && !earlierEvenLeader.equals(best.ranked().get(0).move())) {
            var verified = verifyEvenComparison(root, best.ranked().get(0), earlierEvenLeader, completed - 2,
                    completed + 1, budget, transpositionLimit, 0, true);
            if (verified != null) {
                return new SearchReport(new Result(List.of(verified)), completed + 1, policy.extraNodes() - budget.remaining);
            }
        }
        if (lastEvenRoots.size() == moves.size()) {
            var recovery = confirmForcingAlternative(root, moves, best.ranked().get(0), lastEvenRoots,
                    budget, transpositionLimit);
            if (recovery != null) {
                return new SearchReport(new Result(List.of(recovery)), MatchAiPolicy.BASE_PLIES + 4,
                        policy.extraNodes() - budget.remaining);
            }
        }
        if (prioritizeChecks && gap == 0 && adaptive != null) {
            var recovery = confirmQuietRecovery(root, moves, best.ranked().get(0), lastEvenRoots, budget, transpositionLimit);
            if (recovery != null) {
                return new SearchReport(new Result(List.of(recovery)), MatchAiPolicy.BASE_PLIES + 4,
                        policy.extraNodes() - budget.remaining);
            }
        }
        if (prioritizeChecks && gap == 0 && adaptive != null && admitsDefensiveScout(root.position(), best.ranked().get(0).move())) {
            var recovery = confirmIndependentCandidate(root, best.ranked().get(0), lastEvenRoots.get(best.ranked().get(0).move()),
                    budget, transpositionLimit, history, quietPlies);
            if (recovery != null) {
                return new SearchReport(new Result(List.of(recovery)), MatchAiPolicy.BASE_PLIES + 3,
                        policy.extraNodes() - budget.remaining);
            }
        }
        if (prioritizeChecks && gap == 0 && adaptive != null) {
            var rescue = verifyLosingRoot(root, moves, best.ranked().get(0), lastEvenRoots, lastOddRoots, budget, transpositionLimit);
            if (rescue != null) {
                return new SearchReport(new Result(List.of(rescue)), MatchAiPolicy.BASE_PLIES + 4,
                        policy.extraNodes() - budget.remaining);
            }
        }
        if (prioritizeChecks && gap == 0 && adaptive != null && completed == MatchAiPolicy.BASE_PLIES + 3) {
            var forcing = verifyForcingCapture(root, moves, best.ranked().get(0), completed + 1, budget, transpositionLimit);
            if (forcing != null) {
                return new SearchReport(new Result(List.of(forcing)), completed + 1, policy.extraNodes() - budget.remaining);
            }
        }
        if (prioritizeChecks && gap == 0 && adaptive != null && completed == MatchAiPolicy.BASE_PLIES + 2
                && !lastEvenRoots.isEmpty()) {
            var exchange = verifyLooseRookCapture(root, moves, best.ranked().get(0), completed + 1,
                    budget, transpositionLimit);
            if (exchange != null) {
                return new SearchReport(new Result(List.of(exchange)), completed + 2, policy.extraNodes() - budget.remaining);
            }
        }
        if (prioritizeChecks && gap == 0 && adaptive != null && completed == MatchAiPolicy.BASE_PLIES + 2
                && (exhaustedHorizon || !lastEvenRoots.isEmpty())) {
            var retreat = verifyProtectedQueenRetreat(root, moves, best.ranked().get(0), completed + 1,
                    budget, transpositionLimit);
            if (retreat != null) {
                return new SearchReport(new Result(List.of(retreat)), completed + 1, policy.extraNodes() - budget.remaining);
            }
        }
        return new SearchReport(best, completed, policy.extraNodes() - budget.remaining);
    }

    private static Variation verifyInterruptedCapture(RootSearch root, Variation incumbent, Move capture,
                                                       Line previousCapture, int depth, SearchBudget ordinary,
                                                       int cacheLimit) {
        int pawn = POLICY.values[Kind.PAWN.ordinal()];
        if (capture == null || capture.equals(incumbent.move()) || root.repetitionOffers().contains(capture)
                || previousCapture == null || !previousCapture.exact() || previousCapture.ending() != Ending.HORIZON
                || previousCapture.score() < pawn || incumbent.ending() != Ending.HORIZON
                || incumbent.score() - previousCapture.score() < pawn || ordinary.remaining < 85_000 || cacheLimit == 0) {
            return null;
        }

        var position = root.position();
        if (position.isCheck() || captureOrder(position, incumbent.move()) != 0
                || position.playGenerated(incumbent.move()).isCheck()) return null;
        var victim = MatchMaterial.victim(position, capture);
        if (victim == null || victim.kind() != Kind.PAWN || !isMinor(position.pieceAt(capture.from()).kind())) return null;
        var reply = position.playGenerated(capture);
        if (reply.isCheck() || !pawnThreatensSquare(position, capture.to())
                || reply.legalCapturesAndPromotions().stream().anyMatch(move -> move.to() == capture.to()
                        && reply.pieceAt(move.from()).kind() == Kind.PAWN)) return null;

        // The odd iteration favoured a quiet move. First check whether that edge survives
        // the missing reply. The pawn's apparent recapture is illegal, so compare again
        // with tactical replies enabled without carrying scores across search settings.
        var provisional = verifyCapturePair(root, incumbent.move(), capture, depth, 0, -pawn / 2, pawn, 25_000,
                ordinary, cacheLimit);
        return provisional == null ? null : verifyCapturePair(root, incumbent.move(), capture, depth, 2, 0,
                3 * pawn / 4, 75_000, ordinary, cacheLimit);
    }

    private static Variation verifyCapturePair(RootSearch root, Move incumbent, Move capture, int depth, int tacticalPlies,
                                               int minimum, int margin, int maxNodes, SearchBudget ordinary,
                                               int cacheLimit) {
        int available = Math.min(maxNodes, ordinary.remaining);
        var proof = frontierVerification(ordinary, available, cacheLimit, tacticalPlies);
        int balance = material(root.position());
        try {
            var candidate = root.lineWindow(capture, depth, -LIMIT, LIMIT, proof, balance);
            if (!candidate.exact() || candidate.ending() != Ending.HORIZON || candidate.score() < minimum) return null;
            int ceiling = Math.min(-1, candidate.score() - margin);
            var old = root.lineWindow(incumbent, depth, ceiling, ceiling + 1, proof, balance);
            if (old.ending() != Ending.HORIZON || old.score() > ceiling) return null;
            return candidate.moves().size() > depth ? nominalVariation(root, candidate, depth, balance)
                    : new Variation(candidate.moves(), candidate.score(), candidate.balance() - balance, candidate.ending());
        } catch (BudgetExhausted exhausted) {
            return null;
        } finally {
            ordinary.remaining -= available - proof.remaining;
        }
    }

    private static Variation verifyFileShelter(RootSearch root, List<Move> moves, Variation incumbent,
                                               Line atDepth, int depth, SearchBudget ordinary, int cacheLimit) {
        int pawn = POLICY.values[Kind.PAWN.ordinal()];
        int available = Math.min(95_000, ordinary.remaining);
        if (available < 75_000 || cacheLimit == 0 || atDepth == null || !atDepth.exact()
                || incumbent.ending() != Ending.HORIZON || atDepth.ending() != Ending.HORIZON
                || atDepth.score() > pawn || incumbent.score() - atDepth.score() < 2 * pawn) return null;

        var position = root.position();
        int minor = incumbent.move().from();
        int king = position.kingSquare(position.turn());
        if (position.isCheck() || !isMinor(position.pieceAt(minor).kind())
                || !position.attacksFrom(king, minor) || captureOrder(position, incumbent.move()) != 0
                || position.playGenerated(incumbent.move()).isCheck()) return null;

        Move shelter = fileShelterMove(root, moves, minor, king);
        if (shelter == null) return null;
        var proof = frontierVerification(ordinary, available, cacheLimit, 2);
        proof.verifyFrontierEvasions = true;
        int balance = material(position);
        try {
            var candidate = root.lineWindow(shelter, depth, -LIMIT, LIMIT, proof, balance);
            if (!candidate.exact() || candidate.ending() != Ending.HORIZON || candidate.score() < pawn) return null;
            int ceiling = candidate.score() - 3 * pawn / 4;
            var original = root.lineWindow(incumbent.move(), depth, ceiling, ceiling + 1, proof, balance);
            if (original.ending() != Ending.HORIZON || original.score() > ceiling) return null;
            return candidate.moves().size() > depth ? nominalVariation(root, candidate, depth, balance)
                    : new Variation(candidate.moves(), candidate.score(), candidate.balance() - balance, candidate.ending());
        } catch (BudgetExhausted exhausted) {
            return null;
        } finally {
            ordinary.remaining -= available - proof.remaining;
        }
    }

    private static Move fileShelterMove(RootSearch root, List<Move> moves, int minor, int king) {
        var position = root.position();
        for (int step : new int[] { -8, 8 }) {
            int attacker = nextFilePiece(position, minor, step);
            if (attacker < 0) continue;
            var slider = position.pieceAt(attacker);
            if (slider.side() == position.turn() || slider.kind() != Kind.ROOK && slider.kind() != Kind.QUEEN) continue;
            int target = minor - step;
            for (Move move : moves) {
                if (move.from() == king && move.to() == target && position.pieceAt(target) == null
                        && !root.repetitionOffers().contains(move)) return move;
            }
        }
        return null;
    }

    private static Variation verifyProtectedQueenRetreat(RootSearch root, List<Move> moves, Variation incumbent,
                                                          int depth, SearchBudget budget, int cacheLimit) {
        var position = root.position();
        var original = incumbent.move();
        var queen = position.pieceAt(original.from());
        int king = position.kingSquare(position.turn());
        int available = Math.min(60_000, budget.remaining);
        if (available < 30_000 || cacheLimit == 0 || incumbent.ending() != Ending.HORIZON
                || queen.kind() != Kind.QUEEN || position.isCheck() || captureOrder(position, original) != 0
                || position.attacksFrom(king, original.to()) || !pawnThreatensSquare(position, original.from())) return null;

        int betweenFiles = Integer.signum(original.to() % 8 - original.from() % 8);
        int betweenRanks = Integer.signum(original.to() / 8 - original.from() / 8);
        Move retreat = null;
        for (Move move : moves) {
            if (move.from() != original.from() || !position.attacksFrom(king, move.to())
                    || captureOrder(position, move) != 0 || root.repetitionOffers().contains(move)) continue;
            int files = move.to() % 8 - original.to() % 8;
            int ranks = move.to() / 8 - original.to() / 8;
            if (Integer.signum(files) != betweenFiles || Integer.signum(ranks) != betweenRanks) continue;
            if (retreat != null) return null;
            retreat = move;
        }
        if (retreat == null) return null;

        var proof = frontierVerification(budget, available, cacheLimit, 0);
        try {
            return compareRecovery(root, original, retreat, depth, material(position), proof, true, -LIMIT);
        } catch (BudgetExhausted exhausted) {
            return null;
        } finally {
            budget.remaining -= available - proof.remaining;
        }
    }

    private static boolean pawnThreatensSquare(ChessPosition position, int target) {
        for (int square = 0; square < 64; square++) {
            var piece = position.pieceAt(square);
            if (piece != null && piece.side() != position.turn() && piece.kind() == Kind.PAWN
                    && position.attacksFrom(square, target)) return true;
        }
        return false;
    }

    private static Variation verifyCheckingRookCapture(RootSearch root, Variation incumbent, Move contender,
                                                        Map<Move, Line> scores, int depth,
                                                        SearchBudget budget, int cacheLimit) {
        var position = root.position();
        var reply = MatchMaterial.victim(position, contender);
        int pawn = POLICY.values[Kind.PAWN.ordinal()];
        if (reply == null || reply.kind() != Kind.PAWN || position.pieceAt(contender.from()).kind() != Kind.ROOK
                || position.pieceAt(incumbent.move().from()).kind() != Kind.PAWN
                || captureOrder(position, incumbent.move()) != 0 || !position.playGenerated(contender).isCheck()) return null;

        var old = scores.get(incumbent.move());
        var alternative = scores.get(contender);
        if (old == null || alternative == null || !old.exact() || !alternative.exact()
                || old.ending() != Ending.HORIZON || alternative.ending() != Ending.HORIZON
                || Math.abs(old.score()) > pawn / 2 || alternative.score() - old.score() < pawn / 2) return null;
        return verifyCaptureMargin(root, incumbent.move(), contender, depth, 1, pawn, budget, cacheLimit);
    }

    private static Variation verifyQueenShield(RootSearch root, List<Move> moves, Variation incumbent, Line deeper,
                                               int depth, SearchBudget budget, int cacheLimit) {
        var position = root.position();
        int pawn = POLICY.values[Kind.PAWN.ordinal()];
        if (deeper == null || !deeper.exact() || deeper.ending() != Ending.HORIZON || deeper.score() > -pawn
                || incumbent.score() < 0 || position.isCheck()
                || position.pieceAt(incumbent.move().from()).kind() != Kind.PAWN
                || captureOrder(position, incumbent.move()) != 0) return null;

        long shieldSquares = queenShieldSquares(position);
        if (shieldSquares == 0) return null;
        Move shield = null;
        for (Move move : moves) {
            if ((shieldSquares & (1L << move.to())) == 0 || position.pieceAt(move.from()).kind() != Kind.QUEEN
                    || root.repetitionOffers().contains(move)) continue;
            if (shield != null) return null;
            shield = move;
        }
        return shield == null ? null : verifyCaptureMargin(root, incumbent.move(), shield, depth, 3, pawn, budget, cacheLimit);
    }

    private static long queenShieldSquares(ChessPosition position) {
        long shields = 0;
        for (int queen = 0; queen < 64; queen++) {
            var attacker = position.pieceAt(queen);
            if (attacker == null || attacker.side() == position.turn() || attacker.kind() != Kind.QUEEN) continue;
            for (int square = 0; square < 64; square++) {
                var defended = position.pieceAt(square);
                if (defended == null || defended.side() != position.turn() || !isMinor(defended.kind())
                        || !position.attacksFrom(queen, square)) continue;
                int file = square % 8 + Integer.signum(square % 8 - queen % 8);
                int rank = square / 8 + Integer.signum(square / 8 - queen / 8);
                if (file < 0 || file > 7 || rank < 0 || rank > 7) continue;
                int behind = rank * 8 + file;
                if (position.pieceAt(behind) == null) shields |= 1L << behind;
            }
        }
        return shields;
    }

    private static Variation verifyLooseRookCapture(RootSearch root, List<Move> moves, Variation incumbent,
                                                     int depth, SearchBudget ordinary, int cacheLimit) {
        var position = root.position();
        var original = incumbent.move();
        var victim = MatchMaterial.victim(position, original);
        if (incumbent.ending() != Ending.HORIZON || victim == null || victim.kind() != Kind.PAWN
                || !isMinor(position.pieceAt(original.from()).kind()) || !position.playGenerated(original).isCheck()) return null;

        for (Move move : moves) {
            var target = MatchMaterial.victim(position, move);
            if (target == null || target.kind() != Kind.ROOK || position.pieceAt(move.from()).kind() != Kind.QUEEN) continue;
            int pawn = POLICY.values[Kind.PAWN.ordinal()];
            var first = verifyCaptureMargin(root, original, move, depth, 1, pawn, ordinary, cacheLimit);
            if (first != null) {
                return verifyCaptureMargin(root, original, move, depth + 1, 3, pawn, ordinary, cacheLimit);
            }
        }
        return null;
    }

    private static Variation verifyCaptureMargin(RootSearch root, Move incumbent, Move contender, int depth,
                                                  int tacticalPlies, int margin, SearchBudget ordinary, int cacheLimit) {
        int available = Math.min(60_000, ordinary.remaining);
        if (available < 12_000 || cacheLimit == 0 || root.repetitionOffers().contains(contender)) return null;

        var proof = frontierVerification(ordinary, available, cacheLimit, tacticalPlies);
        int balance = material(root.position());
        try {
            var proposed = root.lineWindow(contender, depth, -LIMIT, LIMIT, proof, balance);
            if (!proposed.exact() || proposed.ending() != Ending.HORIZON || proposed.score() < margin) return null;
            int ceiling = proposed.score() - margin;
            var old = root.lineWindow(incumbent, depth, ceiling, ceiling + 1, proof, balance);
            if (old.ending() != Ending.HORIZON || old.score() > ceiling) return null;
            return proposed.moves().size() > depth ? nominalVariation(root, proposed, depth, balance)
                    : new Variation(proposed.moves(), proposed.score(), proposed.balance() - balance, proposed.ending());
        } catch (BudgetExhausted exhausted) {
            return null;
        } finally {
            ordinary.remaining -= available - proof.remaining;
        }
    }

    private static Variation verifyForcingCapture(RootSearch root, List<Move> moves, Variation incumbent,
                                                  int depth, SearchBudget ordinary, int cacheLimit) {
        var position = root.position();
        var victim = MatchMaterial.victim(position, incumbent.move());
        if (incumbent.ending() != Ending.HORIZON || victim == null || victim.kind() != Kind.ROOK
                || position.isCheck() || position.playGenerated(incumbent.move()).isCheck()) return null;

        int available = Math.min(60_000, ordinary.remaining);
        if (available < 20_000 || cacheLimit == 0) return null;
        Move challenger = null;
        for (Move move : moves) {
            if (move.equals(incumbent.move()) || root.repetitionOffers().contains(move)
                    || position.pieceAt(move.from()).kind() != Kind.QUEEN) continue;
            var target = MatchMaterial.victim(position, move);
            if (target == null || target.kind() != Kind.PAWN) continue;
            var next = position.playGenerated(move);
            if (!next.isCheckedFrom(move.to())) continue;
            var replies = next.legalMoves();
            // Two blocks of the same line leave the queen in play for the next check.
            if (replies.size() == 2 && replies.get(0).to() == replies.get(1).to()
                    && next.pieceAt(replies.get(0).to()) == null) {
                challenger = move;
                break;
            }
        }
        if (challenger == null) return null;

        var verification = frontierVerification(ordinary, available, cacheLimit, 2);
        int balance = material(position);
        int pawn = POLICY.values[Kind.PAWN.ordinal()];
        try {
            var proposed = root.lineWindow(challenger, depth, -LIMIT, LIMIT, verification, balance);
            if (!proposed.exact() || proposed.ending() != Ending.HORIZON || proposed.score() < pawn) return null;
            int ceiling = proposed.score() - pawn;
            var original = root.lineWindow(incumbent.move(), depth, ceiling, ceiling + 1, verification, balance);
            if (original.ending() != Ending.HORIZON || original.score() > ceiling) return null;
            return proposed.moves().size() > depth ? nominalVariation(root, proposed, depth, balance)
                    : new Variation(proposed.moves(), proposed.score(), proposed.balance() - balance, proposed.ending());
        } catch (BudgetExhausted exhausted) {
            return null;
        } finally {
            ordinary.remaining -= available - verification.remaining;
        }
    }

    private static Variation confirmPromotionSupport(RootSearch root, List<Move> moves, Variation incumbent,
                                                      int depth, SearchBudget ordinary, int cacheLimit) {
        var position = root.position();
        if (incumbent.ending() != Ending.HORIZON || ordinary.remaining < 12_000
                || position.isCheck() || position.playGenerated(incumbent.move()).isCheck()) return null;

        int step = position.turn() == Side.WHITE ? 8 : -8;
        int seventhRank = position.turn() == Side.WHITE ? 6 : 1;
        for (int file = 0; file < 8; file++) {
            int pawnSquare = 8 * seventhRank + file;
            int promotion = pawnSquare + step;
            var pawn = position.pieceAt(pawnSquare);
            if (pawn == null || pawn.side() != position.turn() || pawn.kind() != Kind.PAWN
                    || position.pieceAt(promotion) != null || !rookAttacksFromBehind(position, pawnSquare, step)) continue;

            for (Move move : moves) {
                if (move.equals(incumbent.move()) || root.repetitionOffers().contains(move)
                        || position.pieceAt(move.from()).kind() != Kind.KNIGHT) continue;
                if (position.playGenerated(move).attacksFrom(move.to(), promotion)) {
                    return verifyEvenLeader(root, incumbent.move(), move, depth, ordinary, cacheLimit);
                }
            }
        }
        return null;
    }

    private static boolean rookAttacksFromBehind(ChessPosition position, int pawn, int towardPromotion) {
        int square = nextFilePiece(position, pawn, -towardPromotion);
        if (square < 0) return false;
        var blocker = position.pieceAt(square);
        return blocker.side() != position.turn() && blocker.kind() == Kind.ROOK;
    }

    private static SearchReport verifySupportedQueenCheck(RootSearch root, List<Move> moves, SearchReport ordinary,
                                                         MatchAiPolicy.Search policy, List<ChessPosition> history) {
        var position = root.position();
        int remaining = policy.extraNodes() - ordinary.extraNodes();
        if (remaining < 22_000 || position.isCheck() || ordinary.pawnProof() != null || history.size() < 4) return ordinary;
        var leaders = ordinary.result().best();
        if (leaders.size() > 5 || leaders.stream().anyMatch(leader -> leader.ending() != Ending.HORIZON)) return ordinary;
        Move supported = null;
        for (var leader : leaders) {
            var move = QueenConversionChecks.checksWithKingSupport(position, moves, leader.move());
            if (move == null) continue;
            if (supported != null && !supported.equals(move)) return ordinary;
            supported = move;
        }
        if (supported == null || root.repetitionOffers().contains(supported)) return ordinary;

        int depth = MatchAiPolicy.BASE_PLIES + 2;
        int available = Math.min(42_000, remaining);
        var ordering = new SearchBudget(remaining, 0);
        ordering.checkOrderBonus = MatchAiPolicy.CURRENT.hardOrdering.checkBonus();
        var proof = tacticalVerification(ordering, available, MatchAiPolicy.CURRENT.hardTranspositions.entryLimit(available), 2);
        proof.repetitions = new RookSearchBudget.RookRepetitionContext(history, position);
        int balance = material(position);
        int pawn = POLICY.values[Kind.PAWN.ordinal()];
        try {
            var line = root.lineWindow(supported, depth, -LIMIT, LIMIT, proof, balance);
            if (line.exact() && line.ending() == Ending.HORIZON && line.score() >= pawn) {
                int ceiling = line.score() + pawn / 5;
                boolean comparable = true;
                for (var leader : leaders) {
                    if (supported.equals(leader.move())) continue;
                    var previous = root.lineWindow(leader.move(), depth, ceiling, ceiling + 1, proof, balance);
                    if (previous.ending() != Ending.HORIZON || previous.score() > ceiling) {
                        comparable = false;
                        break;
                    }
                }
                if (comparable) {
                    var move = line.moves().size() > depth ? nominalVariation(root, line, depth, balance)
                            : new Variation(line.moves(), line.score(), line.balance() - balance, line.ending());
                    return new SearchReport(new Result(List.of(move)), depth,
                            ordinary.extraNodes() + available - proof.remaining);
                }
            }
        } catch (BudgetExhausted exhausted) {
            // An unfinished comparison keeps the last completed decision.
        }
        return new SearchReport(ordinary.result(), ordinary.depth(), ordinary.extraNodes() + available - proof.remaining,
                ordinary.horizonLeaders(), ordinary.scoreCredits(), ordinary.excludedRoots(), ordinary.nonEquivalentRoots(), ordinary.pawnProof());
    }

    private static SearchReport verifyQueenSupportFork(RootSearch root, List<Move> moves, SearchReport ordinary,
                                                       MatchAiPolicy.Search policy) {
        int remaining = policy.extraNodes() - ordinary.extraNodes();
        var position = root.position();
        if (remaining < 24_000 || position.isCheck() || ordinary.pawnProof() != null || ordinary.result().best().size() != 1) return ordinary;
        var leader = ordinary.result().best().get(0);
        if (leader.ending() != Ending.HORIZON) return ordinary;
        Move supported = QueenSupportFork.attacksWhileSupportingQueen(position, moves, leader.move());
        if (supported == null || root.repetitionOffers().contains(supported)) return ordinary;

        int available = Math.min(42_000, remaining);
        int depth = MatchAiPolicy.BASE_PLIES + 2;
        int pawn = POLICY.values[Kind.PAWN.ordinal()];
        int balance = material(position);
        var ordering = new SearchBudget(remaining, 0);
        ordering.checkOrderBonus = MatchAiPolicy.CURRENT.hardOrdering.checkBonus();
        var proof = tacticalVerification(ordering, available, MatchAiPolicy.CURRENT.hardTranspositions.entryLimit(available), 2);
        try {
            var attack = root.lineWindow(supported, depth, -LIMIT, LIMIT, proof, balance);
            if (attack.exact() && attack.ending() == Ending.HORIZON && attack.score() >= pawn) {
                int ceiling = attack.score() - pawn / 2;
                var previous = root.lineWindow(leader.move(), depth, ceiling, ceiling + 1, proof, balance);
                if (previous.ending() == Ending.HORIZON && previous.score() <= ceiling) {
                    var move = attack.moves().size() > depth ? nominalVariation(root, attack, depth, balance)
                            : new Variation(attack.moves(), attack.score(), attack.balance() - balance, attack.ending());
                    return new SearchReport(new Result(List.of(move)), depth,
                            ordinary.extraNodes() + available - proof.remaining);
                }
            }
        } catch (BudgetExhausted exhausted) {
            // An unfinished comparison keeps the last completed decision.
        }
        return new SearchReport(ordinary.result(), ordinary.depth(), ordinary.extraNodes() + available - proof.remaining,
                ordinary.horizonLeaders(), ordinary.scoreCredits(), ordinary.excludedRoots(), ordinary.nonEquivalentRoots(), ordinary.pawnProof());
    }

    private static SearchReport verifyQueenShelter(RootSearch root, List<Move> moves, SearchReport ordinary,
                                                  MatchAiPolicy.Search policy, List<ChessPosition> history) {
        var position = root.position();
        int remaining = policy.extraNodes() - ordinary.extraNodes();
        if (remaining < 22_000 || !position.isCheck() || ordinary.pawnProof() != null || history.size() < 4) return ordinary;
        var lead = ordinary.result().best().get(0);
        if (lead.ending() != Ending.HORIZON) return ordinary;
        Move escape = QueenConversionChecks.retainsQueenShelter(position, moves, lead.move());
        if (escape == null || root.repetitionOffers().contains(escape)) return ordinary;

        int depth = MatchAiPolicy.BASE_PLIES + 2;
        int available = Math.min(60_000, remaining);
        var ordering = new SearchBudget(remaining, 0);
        ordering.checkOrderBonus = MatchAiPolicy.CURRENT.hardOrdering.checkBonus();
        var proof = tacticalVerification(ordering, available, MatchAiPolicy.CURRENT.hardTranspositions.entryLimit(available), 2);
        proof.repetitions = new RookSearchBudget.RookRepetitionContext(history, position);
        int balance = material(position);
        try {
            for (int horizon = depth; horizon <= depth + 1; horizon++) {
                var candidate = root.lineWindow(escape, horizon, -LIMIT, LIMIT, proof, balance);
                if (!candidate.exact() || candidate.ending() != Ending.HORIZON
                        || candidate.score() < POLICY.values[Kind.PAWN.ordinal()]) break;
                int ceiling = candidate.score();
                var incumbent = root.lineWindow(lead.move(), horizon, ceiling - 1, ceiling + 1, proof, balance);
                if (incumbent.ending() != Ending.HORIZON || incumbent.score() > ceiling) break;
                if (incumbent.score() < ceiling) {
                    var move = candidate.moves().size() > horizon ? nominalVariation(root, candidate, horizon, balance)
                            : new Variation(candidate.moves(), candidate.score(), candidate.balance() - balance, candidate.ending());
                    return new SearchReport(new Result(List.of(move)), horizon,
                            ordinary.extraNodes() + available - proof.remaining);
                }
            }
        } catch (BudgetExhausted exhausted) {
            // An unfinished comparison keeps the last completed decision.
        }
        return new SearchReport(ordinary.result(), ordinary.depth(), ordinary.extraNodes() + available - proof.remaining,
                ordinary.horizonLeaders(), ordinary.scoreCredits(), ordinary.excludedRoots(), ordinary.nonEquivalentRoots(), ordinary.pawnProof());
    }

    private static SearchReport verifyQueenAgainstPromotionBlockade(RootSearch root, List<Move> moves, SearchReport ordinary,
                                                                      MatchAiPolicy.Search policy, List<ChessPosition> history) {
        int remaining = policy.extraNodes() - ordinary.extraNodes();
        if (remaining < 35_000 || ordinary.pawnProof() != null) return ordinary;
        var leaders = ordinary.result().best();
        if (leaders.stream().anyMatch(line -> line.ending() != Ending.HORIZON)) return ordinary;
        var position = root.position();
        int king = position.kingSquare(position.turn());
        int forward = position.turn() == Side.WHITE ? 8 : -8;
        var incumbent = leaders.stream().map(Variation::move)
                .filter(move -> move.from() == king && move.to() - king == forward).findFirst().orElse(null);
        if (incumbent == null) return ordinary;
        var candidates = QueenConversionChecks.queenMovesAgainstPromotionBlockade(position, moves, incumbent);
        if (candidates.isEmpty()) return ordinary;

        int available = Math.min(60_000, remaining);
        var ordering = new SearchBudget(remaining, 0);
        ordering.checkOrderBonus = MatchAiPolicy.CURRENT.hardOrdering.checkBonus();
        var proof = tacticalVerification(ordering, available, MatchAiPolicy.CURRENT.hardTranspositions.entryLimit(available), 3);
        proof.repetitions = new RookSearchBudget.RookRepetitionContext(history, position);
        int depth = MatchAiPolicy.BASE_PLIES + 2;
        int balance = material(position);
        int pawn = POLICY.values[Kind.PAWN.ordinal()];
        Line best = null;
        try {
            for (Move candidate : candidates) {
                var after = position.playGenerated(candidate);
                if (root.repetitionOffers().contains(candidate) || history.stream().anyMatch(after::sameForRepetition)) continue;
                var line = root.lineWindow(candidate, depth, best == null ? pawn - 1 : best.score(), LIMIT, proof, balance);
                if (line.exact() && line.ending() == Ending.HORIZON && (best == null || line.score() > best.score())) best = line;
            }
            if (best != null) {
                int ceiling = best.score() + pawn / 4;
                var previous = root.lineWindow(incumbent, depth, ceiling, ceiling + 1, proof, balance);
                if (previous.ending() == Ending.HORIZON && previous.score() <= ceiling) {
                    var checked = best.moves().size() > depth ? nominalVariation(root, best, depth, balance)
                            : new Variation(best.moves(), best.score(), best.balance() - balance, best.ending());
                    return new SearchReport(new Result(List.of(checked)), depth, ordinary.extraNodes() + available - proof.remaining);
                }
            }
        } catch (BudgetExhausted exhausted) {
            // An unfinished comparison keeps the last completed decision.
        }
        return new SearchReport(ordinary.result(), ordinary.depth(), ordinary.extraNodes() + available - proof.remaining,
                ordinary.horizonLeaders(), ordinary.scoreCredits(), ordinary.excludedRoots(), ordinary.nonEquivalentRoots(), ordinary.pawnProof());
    }

    private static SearchReport verifyBishopPawnEnding(RootSearch root, List<Move> moves, SearchReport ordinary,
                                                           MatchAiPolicy.Search policy, List<ChessPosition> history) {
        var leaders = ordinary.result().best();
        int available = Math.min(24_000, policy.extraNodes() - ordinary.extraNodes());
        if (available < 12_000 || ordinary.pawnProof() != null || leaders.isEmpty() || leaders.size() > 3
                || leaders.stream().anyMatch(line -> line.ending() != Ending.HORIZON)) return ordinary;
        var incumbent = leaders.get(0).move();
        var position = root.position();
        if (leaders.size() == 1) {
            var challenger = BishopPawnBlockade.betweenDoubledPawns(position, moves, incumbent);
            if (challenger == null) challenger = BishopPawnBlockade.kingOppositionInsteadOfSacrifice(position, moves, incumbent);
            if (challenger != null) {
                return compareEndgameMoves(root, ordinary, incumbent, challenger, MatchAiPolicy.BASE_PLIES + 2, available, history);
            }
        }
        var leverDefence = BishopCornerDefence.preventCornerExchange(position, moves, incumbent);
        if (leverDefence == null) return ordinary;
        var alternatives = leaders.stream().map(Variation::move).collect(Collectors.collectingAndThen(Collectors.toList(), Collections::unmodifiableList));
        if (alternatives.size() > 1) {
            for (Move alternative : alternatives.subList(1, alternatives.size())) {
                if (!leverDefence.equals(BishopCornerDefence.preventCornerExchange(position, moves, alternative))) return ordinary;
            }
            available = Math.min(32_000, policy.extraNodes() - ordinary.extraNodes());
        }
        return compareEndgameMoves(root, ordinary, alternatives, leverDefence, MatchAiPolicy.BASE_PLIES + 3, available, history);
    }

    private static SearchReport verifyQuietPromotionGuard(RootSearch root, List<Move> moves, SearchReport ordinary,
                                                           MatchAiPolicy.Search policy, List<ChessPosition> history) {
        var leaders = ordinary.result().best();
        int available = Math.min(32_000, policy.extraNodes() - ordinary.extraNodes());
        if (available < 26_000 || ordinary.pawnProof() != null || leaders.size() != 1
                || leaders.get(0).ending() != Ending.HORIZON) return ordinary;
        var incumbent = leaders.get(0).move();
        var position = root.position();
        var guard = QueenConversionChecks.quietPromotionGuard(position, moves, incumbent);
        if (guard == null) return ordinary;
        return compareEndgameMoves(root, ordinary, incumbent, guard, MatchAiPolicy.BASE_PLIES + 3, available, history);
    }

    private static SearchReport compareEndgameMoves(RootSearch root, SearchReport ordinary, Move incumbent, Move challenger,
                                                    int depth, int available, List<ChessPosition> history) {
        return compareEndgameMoves(root, ordinary, List.of(incumbent), challenger, depth, available, history);
    }

    private static SearchReport compareEndgameMoves(RootSearch root, SearchReport ordinary, List<Move> incumbents, Move challenger,
                                                    int depth, int available, List<ChessPosition> history) {
        if (root.repetitionOffers().contains(challenger)) return ordinary;
        var position = root.position();
        var guarded = position.playGenerated(challenger);
        if (history.stream().anyMatch(guarded::sameForRepetition)) return ordinary;

        var ordering = new SearchBudget(available, 0);
        ordering.checkOrderBonus = MatchAiPolicy.CURRENT.hardOrdering.checkBonus();
        int cache = MatchAiPolicy.CURRENT.hardTranspositions.entryLimit(available);
        var proof = tacticalVerification(ordering, available, cache, 3);
        proof.repetitions = new RookSearchBudget.RookRepetitionContext(history, position);
        int balance = material(position);
        try {
            var candidate = root.lineWindow(challenger, depth, -LIMIT, LIMIT, proof, balance);
            boolean preferred = candidate.exact() && candidate.ending() == Ending.HORIZON;
            for (Move incumbent : incumbents) {
                var line = root.lineWindow(incumbent, depth, -LIMIT, LIMIT, proof, balance);
                if (!line.exact() || line.ending() != Ending.HORIZON || candidate.score() <= line.score()) {
                    preferred = false;
                    break;
                }
            }
            if (preferred) {
                return new SearchReport(new Result(List.of(nominalVariation(root, candidate, depth, balance))), depth,
                        ordinary.extraNodes() + available - proof.remaining);
            }
        } catch (BudgetExhausted exhausted) {
            // An unfinished comparison keeps the last completed decision.
        }
        return new SearchReport(ordinary.result(), ordinary.depth(), ordinary.extraNodes() + available - proof.remaining,
                ordinary.horizonLeaders(), ordinary.scoreCredits(), ordinary.excludedRoots(), ordinary.nonEquivalentRoots(), ordinary.pawnProof());
    }

    private static SearchReport verifyQueenCycleEscape(RootSearch root, List<Move> moves, SearchReport ordinary,
                                                      MatchAiPolicy.Search policy, List<ChessPosition> history) {
        var position = root.position();
        int remaining = policy.extraNodes() - ordinary.extraNodes();
        if (remaining < 30_000 || moves.size() < 2 || !position.isCheck() || history.size() < 4
                || ordinary.pawnProof() != null || !QueenConversionChecks.queenGuardsAdvancedPasser(position)) return ordinary;
        var leader = ordinary.result().best().get(0);
        if (leader.ending() != Ending.HORIZON) return ordinary;

        var historyCounts = new RookSearchBudget.RookRepetitionContext(history, position);
        int coveredVisits = 2;
        if (!permitsRepeatedCheck(position.playGenerated(leader.move()), historyCounts, coveredVisits)) return ordinary;
        var exits = new ArrayList<Move>();
        for (Move move : moves) {
            if (move.equals(leader.move()) || root.repetitionOffers().contains(move)) continue;
            if (!permitsRepeatedCheck(position.playGenerated(move), historyCounts, coveredVisits)) exits.add(move);
        }
        if (exits.isEmpty()) return ordinary;

        int depth = MatchAiPolicy.BASE_PLIES + 2;
        int available = Math.min(60_000, remaining);
        var ordering = new SearchBudget(remaining, 0);
        ordering.checkOrderBonus = MatchAiPolicy.CURRENT.hardOrdering.checkBonus();
        var proof = tacticalVerification(ordering, available, MatchAiPolicy.CURRENT.hardTranspositions.entryLimit(available), 2);
        proof.repetitions = historyCounts;
        int balance = material(position);
        int pawn = POLICY.values[Kind.PAWN.ordinal()];
        int bestScore = pawn - 1;
        Line best = null;
        try {
            for (Move move : exits) {
                var line = root.lineWindow(move, depth, bestScore, LIMIT, proof, balance);
                if (line.exact() && line.ending() == Ending.HORIZON && line.score() > bestScore) {
                    best = line;
                    bestScore = line.score();
                }
            }
            if (best != null && coveredVisits == 1) {
                int ceiling = best.score() + pawn / 8;
                var previous = root.lineWindow(leader.move(), depth, ceiling, ceiling + 1, proof, balance);
                if (previous.ending() != Ending.HORIZON || previous.score() > ceiling) best = null;
            }
        } catch (BudgetExhausted exhausted) {
            best = null;
        }
        int used = ordinary.extraNodes() + available - proof.remaining;
        if (best != null) {
            var line = best.moves().size() > depth ? nominalVariation(root, best, depth, balance)
                    : new Variation(best.moves(), best.score(), best.balance() - balance, best.ending());
            return new SearchReport(new Result(List.of(line)), depth, used);
        }
        return new SearchReport(ordinary.result(), ordinary.depth(), used, ordinary.horizonLeaders(), ordinary.scoreCredits(),
                ordinary.excludedRoots(), ordinary.nonEquivalentRoots(), ordinary.pawnProof());
    }

    private static boolean permitsRepeatedCheck(ChessPosition afterMove, RookSearchBudget.RookRepetitionContext counts, int visits) {
        if (counts.count(afterMove) >= visits) return true;
        for (Move reply : afterMove.legalMoves()) {
            var checked = afterMove.playGenerated(reply);
            if (checked.isCheck() && counts.count(checked) >= visits) return true;
        }
        return false;
    }

    private static SearchReport verifyDeflectionBeforeRepeatingCheck(RootSearch root, List<Move> moves, SearchReport ordinary,
                                                                      MatchAiPolicy.Search policy, List<ChessPosition> history) {
        int available = Math.min(35_000, policy.extraNodes() - ordinary.extraNodes());
        var position = root.position();
        var best = ordinary.result().best();
        if (available < 20_000 || position.isCheck() || history.size() < 4 || ordinary.pawnProof() != null || best.size() != 1) return ordinary;
        var incumbent = best.get(0);
        if (incumbent.ending() != Ending.HORIZON || position.pieceAt(incumbent.move().from()).kind() != Kind.QUEEN) return ordinary;
        var after = position.playGenerated(incumbent.move());
        if (!after.isCheckedFrom(incumbent.move().to()) || history.stream().noneMatch(after::sameForRepetition)) return ordinary;

        Move candidate = null;
        for (Move move : moves) {
            if (position.pieceAt(move.from()).kind() != Kind.ROOK || MatchMaterial.victim(position, move) == null
                    || root.repetitionOffers().contains(move)) continue;
            var capture = position.playGenerated(move);
            if (capture.isCheck() || !deflectsPawnFromQueen(capture, move.to(), incumbent.move().from())) continue;
            if (candidate != null) return ordinary;
            candidate = move;
        }
        if (candidate == null) return ordinary;

        int depth = MatchAiPolicy.BASE_PLIES + 2;
        int pawn = POLICY.values[Kind.PAWN.ordinal()];
        var ordering = new SearchBudget(available, 0);
        ordering.checkOrderBonus = MatchAiPolicy.CURRENT.hardOrdering.checkBonus();
        var proof = tacticalVerification(ordering, available, MatchAiPolicy.CURRENT.hardTranspositions.entryLimit(available), 2);
        var verified = compareTacticalPressure(root, incumbent.move(), candidate, depth, pawn, pawn / 2, proof);
        int spent = ordinary.extraNodes() + available - proof.remaining;
        return verified == null
                ? new SearchReport(ordinary.result(), ordinary.depth(), spent, ordinary.horizonLeaders(), ordinary.scoreCredits(),
                        ordinary.excludedRoots(), ordinary.nonEquivalentRoots(), null)
                : new SearchReport(new Result(List.of(verified)), depth, spent);
    }

    private static boolean deflectsPawnFromQueen(ChessPosition capture, int target, int queen) {
        for (Move reply : capture.legalCapturesAndPromotions()) {
            if (reply.to() != target || capture.pieceAt(reply.from()).kind() != Kind.PAWN) continue;
            var deflected = capture.playGenerated(reply);
            for (Move next : deflected.legalCapturesAndPromotions()) {
                var victim = MatchMaterial.victim(deflected, next);
                if (next.from() == queen && victim != null && victim.kind() == Kind.QUEEN && !capture.attacksFrom(queen, next.to())) return true;
            }
        }
        return false;
    }

    private static SearchReport verifyQueenInterposition(RootSearch root, List<Move> moves, SearchReport ordinary,
                                                        MatchAiPolicy.Search policy, List<ChessPosition> history) {
        int remaining = policy.extraNodes() - ordinary.extraNodes();
        var position = root.position();
        if (remaining < 30_000 || history.size() < 2 || !position.isCheck() || ordinary.pawnProof() != null) return ordinary;
        var leaders = ordinary.result().best();
        if (leaders.size() > 5 || leaders.stream().anyMatch(line -> line.ending() != Ending.HORIZON)) return ordinary;
        Move contender = null;
        boolean returns = false;
        int previousKing = history.get(history.size() - 2).kingSquare(position.turn());
        for (var leader : leaders) {
            boolean kingReturns = leader.move().to() == previousKing;
            boolean breaksShelter = kingReturns || QueenConversionChecks.leavesQueenShelter(position, leader.move());
            var block = QueenConversionChecks.interposesForAdvancedPasser(position, moves, leader.move(), breaksShelter);
            if (block == null) continue;
            if (contender != null && !contender.equals(block)) return ordinary;
            contender = block;
            returns |= kingReturns;
        }
        if (contender == null || root.repetitionOffers().contains(contender)) return ordinary;

        int depth = MatchAiPolicy.BASE_PLIES + (returns ? 2 : 3);
        int available = Math.min(60_000, remaining);
        var ordering = new SearchBudget(remaining, 0);
        ordering.checkOrderBonus = MatchAiPolicy.CURRENT.hardOrdering.checkBonus();
        var proof = tacticalVerification(ordering, available, MatchAiPolicy.CURRENT.hardTranspositions.entryLimit(available), 2);
        proof.repetitions = new RookSearchBudget.RookRepetitionContext(history, position);
        int balance = material(position);
        int pawn = POLICY.values[Kind.PAWN.ordinal()];
        try {
            var shielding = root.lineWindow(contender, depth, -LIMIT, LIMIT, proof, balance);
            if (shielding.exact() && shielding.ending() == Ending.HORIZON && shielding.score() >= pawn) {
                int ceiling = returns ? shielding.score() - Math.max(1, pawn / 20) : shielding.score() + pawn / 8;
                boolean better = true;
                for (var leader : leaders) {
                    if (contender.equals(leader.move())) continue;
                    var previous = root.lineWindow(leader.move(), depth, ceiling, ceiling + 1, proof, balance);
                    if (previous.ending() != Ending.HORIZON || previous.score() > ceiling) {
                        better = false;
                        break;
                    }
                }
                if (better) {
                    var move = shielding.moves().size() > depth ? nominalVariation(root, shielding, depth, balance)
                            : new Variation(shielding.moves(), shielding.score(), shielding.balance() - balance, shielding.ending());
                    return new SearchReport(new Result(List.of(move)), depth,
                            ordinary.extraNodes() + available - proof.remaining);
                }
            }
        } catch (BudgetExhausted exhausted) {
            // An unfinished comparison keeps the last completed decision.
        }
        return new SearchReport(ordinary.result(), ordinary.depth(), ordinary.extraNodes() + available - proof.remaining,
                ordinary.horizonLeaders(), ordinary.scoreCredits(), ordinary.excludedRoots(), ordinary.nonEquivalentRoots(), ordinary.pawnProof());
    }

    private static SearchReport verifyQueenEscort(RootSearch root, List<Move> moves, SearchReport ordinary,
                                                    MatchAiPolicy.Search policy, List<ChessPosition> history) {
        int remaining = policy.extraNodes() - ordinary.extraNodes();
        if (remaining < 45_000 || ordinary.pawnProof() != null || ordinary.result().best().size() != 1) return ordinary;
        var leader = ordinary.result().best().get(0);
        if (leader.ending() != Ending.HORIZON) return ordinary;
        var position = root.position();
        Move contender = QueenConversionChecks.preparesContestedPromotion(position, moves, leader.move());
        boolean repeated = false;
        if (contender == null && position.pieceAt(leader.move().from()).kind() == Kind.KING) {
            var next = position.playGenerated(leader.move());
            repeated = history.stream().anyMatch(next::sameForRepetition);
            if (repeated) contender = QueenConversionChecks.checksWhileGuardingPromotion(position, moves, leader.move());
        }
        if (contender == null || root.repetitionOffers().contains(contender)) return ordinary;

        int depth = MatchAiPolicy.BASE_PLIES + 3;
        int cache = MatchAiPolicy.CURRENT.hardTranspositions.entryLimit(policy.extraNodes());
        int available = Math.min(60_000, remaining);
        var ordering = new SearchBudget(remaining, 0);
        ordering.checkOrderBonus = MatchAiPolicy.CURRENT.hardOrdering.checkBonus();
        var proof = tacticalVerification(ordering, available, cache, 2);
        int balance = material(root.position());
        int pawn = POLICY.values[Kind.PAWN.ordinal()];
        boolean kingSupportsPromotion = root.position().pieceAt(contender.from()).kind() == Kind.KING;
        int promotion = leader.move().to() + (root.position().turn() == Side.WHITE ? 8 : -8);
        boolean kingBlocksPromotion = root.position().pieceAt(leader.move().from()).kind() == Kind.PAWN
                && root.position().kingSquare(root.position().turn()) == promotion;
        boolean comparableProgress = kingSupportsPromotion || repeated || kingBlocksPromotion;
        int margin = comparableProgress ? -pawn / 4 : pawn / 2;
        try {
            var escort = root.lineWindow(contender, depth, -LIMIT, LIMIT, proof, balance);
            if (escort.exact() && escort.ending() == Ending.HORIZON && escort.score() >= (comparableProgress ? pawn : margin)) {
                int ceiling = escort.score() - margin;
                var previous = root.lineWindow(leader.move(), depth, ceiling, ceiling + 1, proof, balance);
                if (previous.ending() == Ending.HORIZON && previous.score() <= ceiling) {
                    var move = escort.moves().size() > depth ? nominalVariation(root, escort, depth, balance)
                            : new Variation(escort.moves(), escort.score(), escort.balance() - balance, escort.ending());
                    return new SearchReport(new Result(List.of(move)), depth,
                            ordinary.extraNodes() + available - proof.remaining);
                }
            }
        } catch (BudgetExhausted exhausted) {
            // An unfinished comparison keeps the last completed decision.
        }
        return new SearchReport(ordinary.result(), ordinary.depth(), ordinary.extraNodes() + available - proof.remaining,
                ordinary.horizonLeaders(), ordinary.scoreCredits(), ordinary.excludedRoots(), ordinary.nonEquivalentRoots(), ordinary.pawnProof());
    }

    private static SearchReport verifyProtectedPawnProgress(RootSearch root, List<Move> moves, SearchReport ordinary,
                                                             MatchAiPolicy.Search policy, List<ChessPosition> history) {
        int remaining = policy.extraNodes() - ordinary.extraNodes();
        if (history.size() < 2 || remaining < 24_000 || ordinary.pawnProof() != null || ordinary.result().best().size() != 1
                || root.position().isCheck()) return ordinary;
        var leader = ordinary.result().best().get(0);
        if (leader.ending() != Ending.HORIZON) return ordinary;
        var contender = QueenConversionChecks.protectedAdvanceAfterQueenRetreat(root.position(), history.get(history.size() - 2),
                moves, leader.move());
        if (contender == null || root.repetitionOffers().contains(contender)) return ordinary;

        int depth = MatchAiPolicy.BASE_PLIES + 3;
        int cache = MatchAiPolicy.CURRENT.hardTranspositions.entryLimit(policy.extraNodes());
        int available = Math.min(60_000, remaining);
        var ordering = new SearchBudget(remaining, 0);
        ordering.checkOrderBonus = MatchAiPolicy.CURRENT.hardOrdering.checkBonus();
        var proof = tacticalVerification(ordering, available, cache, 2);
        int balance = material(root.position());
        try {
            var advanced = root.lineWindow(contender, depth, -LIMIT, LIMIT, proof, balance);
            if (advanced.exact() && advanced.ending() == Ending.HORIZON && advanced.score() >= POLICY.values[Kind.PAWN.ordinal()] / 5) {
                int ceiling = advanced.score() - 1;
                var previous = root.lineWindow(leader.move(), depth, ceiling, ceiling + 1, proof, balance);
                if (previous.ending() == Ending.HORIZON && previous.score() <= ceiling) {
                    var move = advanced.moves().size() > depth ? nominalVariation(root, advanced, depth, balance)
                            : new Variation(advanced.moves(), advanced.score(), advanced.balance() - balance, advanced.ending());
                    return new SearchReport(new Result(List.of(move)), depth,
                            ordinary.extraNodes() + available - proof.remaining);
                }
            }
        } catch (BudgetExhausted exhausted) {
            // Incomplete probes keep the last completed decision.
        }
        return new SearchReport(ordinary.result(), ordinary.depth(), ordinary.extraNodes() + available - proof.remaining,
                ordinary.horizonLeaders(), ordinary.scoreCredits(), ordinary.excludedRoots(), ordinary.nonEquivalentRoots(), ordinary.pawnProof());
    }

    private static SearchReport verifyCounterPressure(RootSearch root, List<Move> moves, SearchReport ordinary,
                                                       MatchAiPolicy.Search policy, int cap) {
        int available = Math.min(60_000, Math.min(cap, policy.extraNodes()) - ordinary.extraNodes());
        var position = root.position();
        var best = ordinary.result().best();
        if (available < 20_000 || position.isCheck() || ordinary.pawnProof() != null || best.size() != 1) return ordinary;
        var leader = best.get(0);
        if (leader.ending() != Ending.HORIZON) return ordinary;

        int pawn = POLICY.values[Kind.PAWN.ordinal()];
        var incumbent = leader.move();
        if (position.pieceAt(incumbent.from()).kind() != Kind.PAWN || MatchMaterial.victim(position, incumbent) != null
                || leader.score() > -pawn) return ordinary;
        var challenger = QueenSupportFork.checkingQueenFork(position, moves);
        if (challenger == null || root.repetitionOffers().contains(challenger)) return ordinary;

        int depth = Math.max(ordinary.depth(), MatchAiPolicy.BASE_PLIES + 3);
        var ordering = new SearchBudget(available, 0);
        ordering.checkOrderBonus = MatchAiPolicy.CURRENT.hardOrdering.checkBonus();
        var proof = tacticalVerification(ordering, available, MatchAiPolicy.CURRENT.hardTranspositions.entryLimit(cap), 2);
        var checked = compareTacticalPressure(root, incumbent, challenger, depth, -2 * pawn, pawn, proof);
        int spent = ordinary.extraNodes() + available - proof.remaining;
        return checked == null
                ? new SearchReport(ordinary.result(), ordinary.depth(), spent, ordinary.horizonLeaders(), ordinary.scoreCredits(),
                        ordinary.excludedRoots(), ordinary.nonEquivalentRoots(), null)
                : new SearchReport(new Result(List.of(checked)), depth, spent);
    }

    private static Variation verifyQuietRookAttack(RootSearch root, List<Move> moves, Variation leader,
                                                   int depth, SearchBudget ordinary, int cache) {
        var position = root.position();
        var incumbent = leader.move();
        if (position.isCheck() || leader.ending() != Ending.HORIZON || position.pieceAt(incumbent.from()).kind() != Kind.ROOK
                || MatchMaterial.victim(position, incumbent) != null || position.playGenerated(incumbent).isCheck()) return null;
        var threat = QueenSupportFork.supportedRookAttack(position, moves);
        if (threat == null || threat.from() != incumbent.from() || threat.equals(incumbent)
                || root.repetitionOffers().contains(threat) || cache == 0) return null;
        int available = Math.min(35_000, ordinary.remaining);
        if (available < 20_000) return null;
        var proof = tacticalVerification(ordinary, available, cache, 2);
        var result = compareTacticalPressure(root, incumbent, threat, depth, 0, POLICY.values[Kind.PAWN.ordinal()] / 2, proof);
        ordinary.remaining -= available - proof.remaining;
        return result;
    }

    private static SearchReport verifySupportedRookInvasion(RootSearch root, List<Move> moves, SearchReport ordinary,
                                                            MatchAiPolicy.Search policy) {
        int available = Math.min(125_000, policy.extraNodes() - ordinary.extraNodes());
        var position = root.position();
        var best = ordinary.result().best();
        if (available < 75_000 || position.isCheck() || ordinary.pawnProof() != null || best.size() != 1) return ordinary;
        var leader = best.get(0);
        var incumbent = leader.move();
        if (leader.ending() != Ending.HORIZON || position.pieceAt(incumbent.from()).kind() != Kind.QUEEN) return ordinary;
        var victim = MatchMaterial.victim(position, incumbent);
        if (victim == null || victim.kind() != Kind.PAWN || !position.playGenerated(incumbent).isCheck()) return ordinary;

        var challenger = QueenSupportFork.supportedRookAttack(position, moves);
        int invasionRank = position.turn() == Side.WHITE ? 6 : 1;
        if (challenger == null || challenger.to() / 8 != invasionRank || root.repetitionOffers().contains(challenger)) return ordinary;

        int depth = MatchAiPolicy.MAX_PLIES;
        int pawn = POLICY.values[Kind.PAWN.ordinal()];
        var ordering = new SearchBudget(available, 0);
        ordering.checkOrderBonus = MatchAiPolicy.CURRENT.hardOrdering.checkBonus();
        var proof = tacticalVerification(ordering, available, MatchAiPolicy.CURRENT.hardTranspositions.entryLimit(available), 2);
        proof.extendOnlyEvasion = true;
        var verified = compareTacticalPressure(root, incumbent, challenger, depth, pawn, pawn / 2, proof);
        int spent = ordinary.extraNodes() + available - proof.remaining;
        return verified == null
                ? new SearchReport(ordinary.result(), ordinary.depth(), spent, ordinary.horizonLeaders(), ordinary.scoreCredits(),
                        ordinary.excludedRoots(), ordinary.nonEquivalentRoots(), null)
                : new SearchReport(new Result(List.of(verified)), depth, spent);
    }

    private static SearchReport verifyQueenRookConversion(RootSearch root, List<Move> moves, SearchReport ordinary,
                                                          MatchAiPolicy.Search policy, List<ChessPosition> history) {
        int available = Math.min(60_000, policy.extraNodes() - ordinary.extraNodes());
        var position = root.position();
        var best = ordinary.result().best();
        if (position.isCheck() || ordinary.pawnProof() != null || best.isEmpty()) return ordinary;
        var leader = best.get(0);
        if (leader.ending() != Ending.HORIZON) return ordinary;
        if (best.size() > 1) {
            int score = ordinary.rawLine(leader).score();
            var tied = best.stream().filter(line -> ordinary.rawLine(line).score() == score).map(Variation::move).collect(Collectors.collectingAndThen(Collectors.toList(), Collections::unmodifiableList));
            var blocker = QueenConversionChecks.retainsPawnBlock(position, tied);
            if (blocker == null || root.repetitionOffers().contains(blocker)) return ordinary;
            var defend = best.stream().filter(line -> line.move().equals(blocker)).findFirst().orElseThrow();
            return new SearchReport(new Result(List.of(defend)), ordinary.depth(), ordinary.extraNodes());
        }
        if (available < 30_000) return ordinary;
        var incumbent = leader.move();
        if (position.pieceAt(incumbent.from()).kind() != Kind.QUEEN) return ordinary;

        Move alternative = QueenConversionChecks.contestsRookEntry(position, moves, incumbent);
        if (alternative == null && !history.isEmpty()) {
            var repeated = position.playGenerated(incumbent);
            if (history.stream().anyMatch(repeated::sameForRepetition)) {
                alternative = QueenConversionChecks.guardedPromotionAgainstRook(position, moves, incumbent);
            }
        }
        boolean pressuresPasser = alternative == null;
        if (pressuresPasser) alternative = QueenConversionChecks.pressuresPasserNearKing(position, moves, incumbent);
        if (alternative == null || root.repetitionOffers().contains(alternative)) return ordinary;

        int depth = MatchAiPolicy.BASE_PLIES + 3;
        int pawn = POLICY.values[Kind.PAWN.ordinal()];
        boolean promotion = alternative.promotion() != null;
        var ordering = new SearchBudget(available, 0);
        ordering.checkOrderBonus = MatchAiPolicy.CURRENT.hardOrdering.checkBonus();
        var proof = tacticalVerification(ordering, available, MatchAiPolicy.CURRENT.hardTranspositions.entryLimit(available),
                pressuresPasser ? 1 : 2);
        proof.extendOnlyEvasion = pressuresPasser;
        int margin = promotion ? -pawn / 2 : -pawn / 4;
        if (pressuresPasser) margin = pawn / 8;
        var verified = compareTacticalPressure(root, incumbent, alternative, depth, (promotion ? 5 : 3) * pawn, margin, proof);
        int spent = ordinary.extraNodes() + available - proof.remaining;
        return verified == null
                ? new SearchReport(ordinary.result(), ordinary.depth(), spent, ordinary.horizonLeaders(), ordinary.scoreCredits(),
                        ordinary.excludedRoots(), ordinary.nonEquivalentRoots(), null)
                : new SearchReport(new Result(List.of(verified)), depth, spent);
    }

    private static Variation compareTacticalPressure(RootSearch root, Move incumbent, Move challenger,
                                                      int depth, int minimum, int margin, SearchBudget proof) {
        int balance = material(root.position());
        try {
            var alternative = root.lineWindow(challenger, depth, -LIMIT, LIMIT, proof, balance);
            if (!alternative.exact() || alternative.ending() != Ending.HORIZON || alternative.score() < minimum) return null;
            int ceiling = alternative.score() - margin;
            var original = root.lineWindow(incumbent, depth, ceiling, ceiling + 1, proof, balance);
            if (original.ending() != Ending.HORIZON || original.score() > ceiling) return null;
            return alternative.moves().size() > depth ? nominalVariation(root, alternative, depth, balance)
                    : new Variation(alternative.moves(), alternative.score(), alternative.balance() - balance, alternative.ending());
        } catch (BudgetExhausted unfinished) {
            return null;
        }
    }

    private static SearchReport verifyQueenCheckEvasion(RootSearch root, List<Move> moves, SearchReport ordinary,
                                                        MatchAiPolicy.Search policy, int cap) {
        int depth = MatchAiPolicy.BASE_PLIES + 3;
        int available = Math.min(60_000, Math.min(cap, policy.extraNodes()) - ordinary.extraNodes());
        var best = ordinary.result().best();
        if (ordinary.depth() >= depth || available < 30_000 || ordinary.pawnProof() != null || best.size() != 1
                || best.get(0).ending() != Ending.HORIZON) return ordinary;
        int balance = material(root.position());
        if (balance <= 0) return ordinary;
        Move incumbent = best.get(0).move();
        var escapes = QueenConversionChecks.kingEvasionsFromQueenCheck(root.position(), moves, incumbent);
        if (escapes.isEmpty()) return ordinary;

        var ordering = new SearchBudget(available, 0);
        ordering.checkOrderBonus = MatchAiPolicy.CURRENT.hardOrdering.checkBonus();
        var verification = tacticalVerification(ordering, available,
                MatchAiPolicy.CURRENT.hardTranspositions.entryLimit(cap), 3);
        try {
            var original = root.lineWindow(incumbent, depth, -LIMIT, LIMIT, verification, balance);
            if (original.exact() && original.ending() == Ending.HORIZON) {
                Line strongest = null;
                int threshold = Math.max(0, original.score()) + POLICY.values[Kind.PAWN.ordinal()] / 2;
                // At a tied score, keep the king closer to its own queen so it can support an exchange.
                for (Move escape : escapes) {
                    if (root.repetitionOffers().contains(escape)) continue;
                    var evaluated = root.lineWindow(escape, depth, -LIMIT, LIMIT, verification, balance);
                    if (evaluated.exact() && evaluated.ending() == Ending.HORIZON && evaluated.score() >= threshold
                            && (strongest == null || evaluated.score() > strongest.score())) strongest = evaluated;
                }
                if (strongest != null) {
                    var result = nominalVariation(root, strongest, depth, balance);
                    return new SearchReport(new Result(List.of(result)), depth,
                            ordinary.extraNodes() + available - verification.remaining);
                }
            }
        } catch (BudgetExhausted unfinished) {
            // Until all the relevant routes close, keep the last completed decision.
        }
        return new SearchReport(ordinary.result(), ordinary.depth(), ordinary.extraNodes() + available - verification.remaining,
                ordinary.horizonLeaders(), ordinary.scoreCredits(), ordinary.excludedRoots(), ordinary.nonEquivalentRoots(), null);
    }

    private static SearchReport verifyQueenConversionCheck(RootSearch root, List<Move> moves, SearchReport ordinary,
                                                            MatchAiPolicy.Search policy) {
        int remaining = policy.extraNodes() - ordinary.extraNodes();
        if (remaining < 40_000 || ordinary.pawnProof() != null || ordinary.result().best().size() != 1
                || root.position().isCheck()) return ordinary;
        var leader = ordinary.result().best().get(0);
        if (leader.ending() != Ending.HORIZON) return ordinary;
        Move incumbent = leader.move();
        Move contender = QueenConversionChecks.checkingDefenseOfPasser(root.position(), moves, incumbent);
        if (contender == null || root.repetitionOffers().contains(contender)) return ordinary;

        int cache = MatchAiPolicy.CURRENT.hardTranspositions.entryLimit(policy.extraNodes());
        if (cache == 0) return ordinary;
        int available = Math.min(95_000, remaining);
        var ordering = new SearchBudget(remaining, 0);
        ordering.checkOrderBonus = MatchAiPolicy.CURRENT.hardOrdering.checkBonus();
        var verification = tacticalVerification(ordering, available, cache, 3);
        int depth = MatchAiPolicy.MAX_PLIES;
        int balance = material(root.position());
        int margin = POLICY.values[Kind.PAWN.ordinal()] / 4;
        try {
            var proposed = root.lineWindow(contender, depth, -LIMIT, LIMIT, verification, balance);
            if (proposed.exact() && proposed.ending() == Ending.HORIZON && proposed.score() >= margin) {
                int ceiling = proposed.score() - margin;
                var previous = root.lineWindow(incumbent, depth, ceiling, ceiling + 1, verification, balance);
                if (previous.ending() == Ending.HORIZON && previous.score() <= ceiling) {
                    var move = proposed.moves().size() > depth ? nominalVariation(root, proposed, depth, balance)
                            : new Variation(proposed.moves(), proposed.score(), proposed.balance() - balance, proposed.ending());
                    return new SearchReport(new Result(List.of(move)), depth,
                            ordinary.extraNodes() + available - verification.remaining);
                }
            }
        } catch (BudgetExhausted exhausted) {
            // An incomplete comparison cannot replace the completed decision.
        }
        return new SearchReport(ordinary.result(), ordinary.depth(), ordinary.extraNodes() + available - verification.remaining,
                ordinary.horizonLeaders(), ordinary.scoreCredits(), ordinary.excludedRoots(), ordinary.nonEquivalentRoots(), ordinary.pawnProof());
    }

    private static SearchReport verifyMaintainedQueenThreat(RootSearch root, List<Move> moves, SearchReport ordinary,
                                                            MatchAiPolicy.Search policy) {
        int remaining = policy.extraNodes() - ordinary.extraNodes();
        var best = ordinary.result().best();
        if (remaining < 40_000 || best.size() != 1 || ordinary.pawnProof() != null
                || best.get(0).ending() != Ending.HORIZON) return ordinary;
        var position = root.position();
        Move incumbent = best.get(0).move();
        if (position.isCheck() || position.pieceAt(incumbent.from()).kind() != Kind.QUEEN
                || root.repetitionOffers().contains(incumbent) || position.playGenerated(incumbent).isCheck()) return ordinary;

        var victim = MatchMaterial.victim(position, incumbent);
        if (victim == null) return ordinary;
        if (isMinor(victim.kind())) return verifyPerpetualCounterplay(root, moves, ordinary, policy, incumbent, remaining);
        if (victim.kind() != Kind.ROOK && victim.kind() != Kind.QUEEN) return ordinary;
        Move candidate = minorCaptureNearKing(root, moves, incumbent);
        if (candidate == null) return ordinary;
        int pawn = POLICY.values[Kind.PAWN.ordinal()];
        int depth = MatchAiPolicy.BASE_PLIES + 2;
        int cache = MatchAiPolicy.CURRENT.hardTranspositions.entryLimit(policy.extraNodes());
        if (cache == 0) return ordinary;
        var reserve = new SearchBudget(remaining, 0);
        reserve.checkOrderBonus = MatchAiPolicy.CURRENT.hardOrdering.checkBonus();
        int margin = 3 * pawn / 4;
        var preliminary = compareQueenThreat(root, incumbent, candidate, depth, margin, 15_000, reserve, cache);
        var confirmed = preliminary == null ? null : compareQueenThreat(root, incumbent, candidate, depth + 1,
                margin, 25_000, reserve, cache);
        int spent = policy.extraNodes() - reserve.remaining;
        if (confirmed != null) return new SearchReport(new Result(List.of(confirmed)), depth + 1, spent);
        return new SearchReport(ordinary.result(), ordinary.depth(), spent, ordinary.horizonLeaders(),
                ordinary.scoreCredits(), ordinary.excludedRoots(), ordinary.nonEquivalentRoots(), ordinary.pawnProof());
    }

    private static SearchReport verifyPerpetualCounterplay(RootSearch root, List<Move> moves, SearchReport ordinary,
                                                          MatchAiPolicy.Search policy, Move incumbent, int remaining) {
        if (remaining < 100_000) return ordinary;
        var position = root.position();
        var lift = rookLiftAgainstExtraQueen(root, moves, incumbent);
        if (lift == null) return ordinary;
        int cache = MatchAiPolicy.CURRENT.hardTranspositions.entryLimit(policy.extraNodes());
        if (cache == 0) return ordinary;

        var reserve = new SearchBudget(remaining, 0);
        reserve.checkOrderBonus = MatchAiPolicy.CURRENT.hardOrdering.checkBonus();
        var proof = new SearchBudget(Math.min(95_000, reserve.remaining), 0);
        boolean repeatAvoided = false;
        try {
            repeatAvoided = exposesPerpetual(position.playGenerated(incumbent), proof)
                    && !exposesPerpetual(position.playGenerated(lift), proof);
        } catch (BudgetExhausted exhausted) {
            // An unfinished sequence establishes no bound on the capture.
        } finally {
            reserve.remaining -= proof.allocated - proof.remaining;
        }
        if (repeatAvoided && reserve.remaining > 0) {
            int depth = MatchAiPolicy.MAX_PLIES;
            var continuation = tacticalVerification(reserve, reserve.remaining, cache, 4);
            continuation.verifyFrontierEvasions = true;
            continuation.verifyQueenPressure = true;
            int balance = material(position);
            try {
                var line = root.lineWindow(lift, depth, -LIMIT, LIMIT, continuation, balance);
                if (line.exact() && line.ending() == Ending.HORIZON && line.score() >= POLICY.values[Kind.PAWN.ordinal()]) {
                    int spent = policy.extraNodes() - continuation.remaining;
                    var move = line.moves().size() > depth ? nominalVariation(root, line, depth, balance)
                            : new Variation(line.moves(), line.score(), line.balance() - balance, line.ending());
                    return new SearchReport(new Result(List.of(move)), depth, spent);
                }
            } catch (BudgetExhausted exhausted) {
                // Keep the completed root decision when verification cannot finish.
            } finally {
                reserve.remaining = continuation.remaining;
            }
        }
        int spent = policy.extraNodes() - reserve.remaining;
        return new SearchReport(ordinary.result(), ordinary.depth(), spent, ordinary.horizonLeaders(),
                ordinary.scoreCredits(), ordinary.excludedRoots(), ordinary.nonEquivalentRoots(), ordinary.pawnProof());
    }

    private static boolean exposesPerpetual(ChessPosition position, SearchBudget proof) {
        for (var move : position.legalCapturesAndPromotions()) {
            var victim = position.pieceAt(move.to());
            if (victim == null || victim.kind() != Kind.PAWN || position.pieceAt(move.from()).kind() != Kind.QUEEN) continue;
            var checked = position.playGenerated(move);
            int king = checked.kingSquare(checked.turn());
            if (!checked.isCheckedFrom(move.to())
                    || checked.legalMovesFrom(king).stream().noneMatch(reply -> reply.to() == move.to())) continue;
            if (PerpetualCheckSearch.canForce(checked, 18, proof::visit)) return true;
        }
        return false;
    }

    private static Move rookLiftAgainstExtraQueen(RootSearch root, List<Move> moves, Move incumbent) {
        var position = root.position();
        Side defender = position.turn().other();
        int backRank = defender == Side.WHITE ? 0 : 7;
        int king = position.kingSquare(defender);
        int kingRank = king / 8;
        if (incumbent.from() / 8 != backRank || incumbent.to() / 8 != backRank
                || Math.abs(kingRank - backRank) != 1
                || queens(position, defender) < 2) return null;

        Move found = null;
        for (Move move : moves) {
            if (position.pieceAt(move.from()).kind() != Kind.ROOK || position.pieceAt(move.to()) != null
                    || move.from() / 8 != backRank || move.to() / 8 != kingRank
                    || move.from() % 8 != move.to() % 8 || root.repetitionOffers().contains(move)
                    || !position.reachesFrom(move.from(), incumbent.from())) continue;
            var lifted = position.playGenerated(move);
            if (lifted.isCheck() || !pinsKingPawn(lifted, move.to(), king)) continue;
            if (found != null) return null;
            found = move;
        }
        return found;
    }

    private static boolean pinsKingPawn(ChessPosition position, int rook, int king) {
        int step = Integer.signum(rook - king);
        boolean foundPawn = false;
        for (int square = king + step; square != rook; square += step) {
            var piece = position.pieceAt(square);
            if (piece == null) continue;
            if (foundPawn || piece.side() != position.turn() || piece.kind() != Kind.PAWN
                    || Math.abs(square - king) > 2) return false;
            foundPawn = true;
        }
        return foundPawn;
    }

    private static int queens(ChessPosition position, Side side) {
        int count = 0;
        for (int square = 0; square < 64; square++) {
            var piece = position.pieceAt(square);
            if (piece != null && piece.side() == side && piece.kind() == Kind.QUEEN) count++;
        }
        return count;
    }

    private static Move minorCaptureNearKing(RootSearch root, List<Move> moves, Move queen) {
        var position = root.position();
        int king = position.kingSquare(position.turn().other());
        if (Math.max(Math.abs(king % 8 - queen.from() % 8), Math.abs(king / 8 - queen.from() / 8)) > 2) return null;
        Move found = null;
        for (Move move : moves) {
            if (move.to() != queen.to() || !isMinor(position.pieceAt(move.from()).kind())
                    || root.repetitionOffers().contains(move)) continue;
            if (found != null) return null;
            found = move;
        }
        return found;
    }

    private static Variation compareQueenThreat(RootSearch root, Move incumbent, Move candidate, int depth,
                                                int margin, int allocation, SearchBudget ordinary, int cache) {
        var proof = tacticalVerification(ordinary, allocation, cache, 1);
        proof.verifyQueenPressure = true;
        proof.verifyFrontierEvasions = true;
        int balance = material(root.position());
        try {
            var proposed = root.lineWindow(candidate, depth, -LIMIT, LIMIT, proof, balance);
            if (!proposed.exact() || proposed.ending() != Ending.HORIZON || proposed.score() < margin) return null;
            int ceiling = proposed.score() - margin;
            var original = root.lineWindow(incumbent, depth, ceiling, ceiling + 1, proof, balance);
            if (original.ending() != Ending.HORIZON || original.score() > ceiling) return null;
            return proposed.moves().size() > depth ? nominalVariation(root, proposed, depth, balance)
                    : new Variation(proposed.moves(), proposed.score(), proposed.balance() - balance, proposed.ending());
        } catch (BudgetExhausted exhausted) {
            return null;
        } finally {
            ordinary.remaining -= allocation - proof.remaining;
        }
    }

    private static Variation verifyQueenCounterattack(RootSearch root, List<Move> moves, Variation incumbent,
                                                        Line atDepth, int depth, SearchBudget ordinary, int cacheLimit) {
        int pawn = POLICY.values[Kind.PAWN.ordinal()];
        var position = root.position();
        if (cacheLimit == 0 || ordinary.remaining < 90_000 || position.isCheck() || atDepth == null
                || !atDepth.exact() || atDepth.ending() != Ending.HORIZON || atDepth.score() > -pawn
                || incumbent.ending() != Ending.HORIZON
                || incumbent.score() > pawn || incumbent.score() - atDepth.score() < 2 * pawn
                || position.playGenerated(incumbent.move()).isCheck()) return null;

        Move candidate = null;
        int tacticalPlies = 0;
        boolean promotionThreat = hasPromotionRankPawn(position, position.turn().other());
        for (Move move : moves) {
            if (move.equals(incumbent.move()) || root.repetitionOffers().contains(move)) continue;
            boolean rookOffer = drawsPawnFromQueenRay(position, move);
            if (!rookOffer && !(promotionThreat && buildsQueenBattery(position, move))) continue;
            if (candidate != null) return null;
            candidate = move;
            tacticalPlies = rookOffer ? 2 : 0;
        }
        if (candidate == null) return null;
        int available = Math.min(tacticalPlies == 0 ? 45_000 : 90_000, ordinary.remaining);
        var proof = frontierVerification(ordinary, available, cacheLimit, tacticalPlies);
        proof.verifyQueenPressure = true;
        proof.verifyFrontierEvasions = true;
        int balance = material(position);
        try {
            var recovery = root.lineWindow(candidate, depth, -LIMIT, LIMIT, proof, balance);
            if (!recovery.exact() || recovery.ending() != Ending.HORIZON || recovery.score() < pawn / 2) return null;
            int ceiling = Math.min(3 * pawn / 5, recovery.score() - 3 * pawn / 4);
            var previous = root.lineWindow(incumbent.move(), depth, ceiling, ceiling + 1, proof, balance);
            if (previous.ending() != Ending.HORIZON || previous.score() > ceiling) return null;
            return recovery.moves().size() > depth ? nominalVariation(root, recovery, depth, balance)
                    : new Variation(recovery.moves(), recovery.score(), recovery.balance() - balance, recovery.ending());
        } catch (BudgetExhausted exhausted) {
            return null;
        } finally {
            ordinary.remaining -= available - proof.remaining;
        }
    }

    private static boolean drawsPawnFromQueenRay(ChessPosition position, Move move) {
        int king = position.kingSquare(position.turn().other());
        var target = MatchMaterial.victim(position, move);
        if (position.pieceAt(move.from()).kind() != Kind.ROOK || target == null || !isMinor(target.kind())
                || move.to() % 8 != king % 8 || Math.abs(move.to() / 8 - king / 8) > 3) return false;
        var capture = position.playGenerated(move);
        if (capture.isCheck()) return false;
        for (Move reply : capture.legalCapturesAndPromotions()) {
            if (reply.to() != move.to() || capture.pieceAt(reply.from()).kind() != Kind.PAWN) continue;
            var exchange = capture.playGenerated(reply);
            if (exchange.legalCapturesAndPromotions().stream().anyMatch(recapture -> recapture.to() == move.to()
                    && exchange.pieceAt(recapture.from()).kind() == Kind.QUEEN
                    && !position.reachesFrom(recapture.from(), move.to()))) return true;
        }
        return false;
    }

    private static boolean hasPromotionRankPawn(ChessPosition position, Side side) {
        int start = side == Side.WHITE ? 48 : 8;
        for (int square = start; square < start + 8; square++) {
            var pawn = position.pieceAt(square);
            if (pawn != null && pawn.kind() == Kind.PAWN && pawn.side() == side) return true;
        }
        return false;
    }

    private static boolean buildsQueenBattery(ChessPosition position, Move move) {
        if (position.pieceAt(move.from()).kind() != Kind.QUEEN || position.pieceAt(move.to()) != null) return false;
        int king = position.kingSquare(position.turn().other());
        int rank = move.to() / 8;
        if ((rank != 0 && rank != 7) || Math.abs(king / 8 - rank) != 1) return false;
        int entry = rank * 8 + king % 8;
        int towardKing = Integer.signum(entry - move.to());
        if (towardKing == 0) return false;
        var after = position.playGenerated(move);
        if (after.isCheck() || after.pieceAt(entry) != null || !after.reachesFrom(move.to(), entry)) return false;
        for (int square = move.to() - towardKing; square >= 0 && square < 64 && square / 8 == rank;
             square -= towardKing) {
            var support = after.pieceAt(square);
            if (support != null) return support.side() == position.turn() && support.kind() == Kind.ROOK;
        }
        return false;
    }

    private static Variation verifyQueenCheckRedirection(RootSearch root, List<Move> moves, Result best,
                                                           int depth, SearchBudget ordinary, int cache) {
        int pawn = POLICY.values[Kind.PAWN.ordinal()];
        var leaders = best.best();
        if (ordinary.remaining < 160_000 || cache == 0 || leaders.size() != 1) return null;
        var leader = leaders.get(0);
        if (leader.ending() != Ending.HORIZON || leader.score() < 0 || leader.score() > 2 * pawn) return null;

        var position = root.position();
        Move incumbent = leader.move();
        if (position.isCheck() || root.repetitionOffers().contains(incumbent)
                || position.pieceAt(incumbent.from()).kind() != Kind.QUEEN
                || position.pieceAt(incumbent.to()) != null) return null;
        Move check = redirectedQueenCheck(root, moves, incumbent);
        if (check == null) return null;

        int balance = material(position);
        int firstNodes = 15_000;
        var first = tacticalVerification(ordinary, firstNodes, cache, 0);
        try {
            var old = root.lineWindow(incumbent, depth, -LIMIT, LIMIT, first, balance);
            if (!old.exact() || old.ending() != Ending.HORIZON || old.score() >= 0
                    || leader.score() - old.score() < pawn) return null;
        } catch (BudgetExhausted exhausted) {
            return null;
        } finally {
            ordinary.remaining -= firstNodes - first.remaining;
        }

        int available = Math.min(150_000, ordinary.remaining);
        var proof = tacticalVerification(ordinary, available, cache, 2);
        proof.verifyQueenPressure = true;
        proof.verifyFrontierEvasions = true;
        try {
            var proposed = root.lineWindow(check, depth + 1, -LIMIT, LIMIT, proof, balance);
            if (!proposed.exact() || proposed.ending() != Ending.HORIZON || proposed.score() < 2 * pawn) return null;
            int ceiling = proposed.score() - pawn / 2;
            var old = root.lineWindow(incumbent, depth + 1, ceiling, ceiling + 1, proof, balance);
            if (old.ending() != Ending.HORIZON || old.score() > ceiling) return null;
            return proposed.moves().size() > depth + 1 ? nominalVariation(root, proposed, depth + 1, balance)
                    : new Variation(proposed.moves(), proposed.score(), proposed.balance() - balance, proposed.ending());
        } catch (BudgetExhausted exhausted) {
            return null;
        } finally {
            ordinary.remaining -= available - proof.remaining;
        }
    }

    private static Move redirectedQueenCheck(RootSearch root, List<Move> moves, Move pin) {
        var position = root.position();
        int king = position.kingSquare(position.turn().other());
        int distance = Math.abs(pin.to() / 8 - king / 8);
        if (pin.to() % 8 != king % 8 || distance != 2) return null;
        int knightSquare = (pin.to() + king) / 2;
        var knight = position.pieceAt(knightSquare);
        if (knight == null || knight.kind() != Kind.KNIGHT || knight.side() == position.turn()
                || position.playGenerated(pin).isCheck()) return null;

        Move found = null;
        for (Move move : moves) {
            if (move.from() != pin.from() || position.pieceAt(move.to()) != null
                    || root.repetitionOffers().contains(move)
                    || Math.max(Math.abs(move.to() % 8 - king % 8), Math.abs(move.to() / 8 - king / 8)) <= distance) continue;
            var checked = position.playGenerated(move);
            if (!checked.isCheckedFrom(move.to())) continue;
            var replies = checked.legalMoves();
            if (replies.size() > 4 || replies.stream().noneMatch(reply -> reply.from() == knightSquare
                    && checked.pieceAt(reply.to()) == null)) continue;
            if (found != null) return null;
            found = move;
        }
        return found;
    }

    private record PreparedQueenCheck(Move bishop, Move check, Move block) { }

    private static Variation verifyPreparedQueenCheck(RootSearch root, List<Move> moves, Variation incumbent,
                                                      Line atDepth, int depth, SearchBudget ordinary,
                                                      List<ChessPosition> history, int quietPlies) {
        int pawn = POLICY.values[Kind.PAWN.ordinal()];
        var position = root.position();
        if (ordinary.remaining < 135_000 || position.isCheck() || incumbent.ending() != Ending.HORIZON
                || atDepth == null || !atDepth.exact() || atDepth.ending() != Ending.HORIZON
                || atDepth.score() > -pawn || incumbent.score() - atDepth.score() < 2 * pawn) return null;

        var preparation = preparedQueenCheck(root, moves, incumbent.move());
        if (preparation == null) return null;
        var policy = HardMasterPolicy.next();
        var context = candidateContext(position, history, quietPlies);
        var checking = searchPreparation(policy, context.play(preparation.check()), depth - 1, 30_000, ordinary);
        if (!preparedLine(checking, depth - 1, preparation.block(), preparation.bishop()) || checking.score() > -pawn) return null;
        int quietNodes = Math.min(108_000, ordinary.remaining - 20_000);
        var quiet = searchPreparation(policy, context.play(preparation.bishop()), depth - 1, quietNodes, ordinary);
        if (!preparedLine(quiet, depth - 1, preparation.block(), preparation.check())
                || !quiet.score().equals(checking.score())) return null;

        int score = -quiet.score();
        int floor = pawn - score;
        var probe = preparationScout(policy);
        var original = searchCandidateLine(probe, policy, context.play(incumbent.move()), depth - 1,
                floor - 1, floor, ordinary.remaining, ordinary);
        if (original.bound() != HardCandidateSearch.Bound.LOWER || original.score() < floor) return null;
        return candidateVariation(position, preparation.bishop(), quiet.line(), depth, score);
    }

    private static PreparedQueenCheck preparedQueenCheck(RootSearch root, List<Move> moves, Move incumbent) {
        var position = root.position();
        PreparedQueenCheck found = null;
        for (Move check : forcingChecks(root, moves, incumbent)) {
            if (position.pieceAt(check.from()).kind() != Kind.QUEEN) continue;
            var checked = position.playGenerated(check);
            for (Move block : checked.legalMoves()) {
                if (checked.pieceAt(block.from()).kind() != Kind.KNIGHT
                        || checked.pieceAt(block.to()) != null) continue;
                for (Move move : moves) {
                    if (move.equals(incumbent) || root.repetitionOffers().contains(move)
                            || position.pieceAt(move.from()).kind() != Kind.BISHOP
                            || position.pieceAt(move.to()) != null || !position.attacksFrom(block.from(), move.from())) continue;
                    var prepared = position.playGenerated(move);
                    if (prepared.isCheck() || !prepared.attacksFrom(move.to(), block.to())) continue;
                    if (found != null) return null;
                    found = new PreparedQueenCheck(move, check, block);
                }
            }
        }
        return found;
    }

    private static HardCandidateSearch preparationScout(HardMasterPolicy policy) {
        int pawn = POLICY.values[Kind.PAWN.ordinal()];
        return new HardCandidateSearch(board -> policy.evaluate(board) + PawnRace.nearPromotionPressure(board, pawn),
                HardCandidateSearch.DrawPolicy.AUTOMATIC_ONLY, true, policy.rootPv(), policy.pvs(), policy.moveHints(),
                policy.cutoffOrdering(), 0, policy.quietTactics().mode());
    }

    private static HardCandidateSearch.Result searchPreparation(HardMasterPolicy policy,
                                                                  HardCandidateSearch.Context position, int depth,
                                                                  int cap, SearchBudget ordinary) {
        var limits = new HardCandidateSearch.Limits(depth, policy.limits().quiescencePlies(),
                Math.min(cap, ordinary.remaining), policy.limits().tableEntries());
        var result = preparationScout(policy).iterative(position, limits, () -> Thread.currentThread().isInterrupted());
        ordinary.remaining -= (int) result.nodes();
        checkInterrupted();
        return result;
    }

    private static boolean preparedLine(HardCandidateSearch.Result line, int depth, Move block, Move continuation) {
        return line.bound() == HardCandidateSearch.Bound.EXACT && line.completedDepth() == depth && line.line().size() >= depth
                && line.line().get(0).equals(block) && line.line().get(1).equals(continuation);
    }

    private static Variation confirmInterruptedCheck(RootSearch root, List<Move> moves, Variation incumbent,
                                                      Map<Move, Line> scores, int depth,
                                                      SearchBudget ordinary, int cacheLimit) {
        int pawn = POLICY.values[Kind.PAWN.ordinal()];
        var estimate = scores.get(incumbent.move());
        if (estimate == null || !estimate.exact() || estimate.ending() != Ending.HORIZON
                || estimate.score() > -pawn || incumbent.score() - estimate.score() < pawn
                || root.position().playGenerated(incumbent.move()).isCheck()) return null;

        int available = Math.min(60_000, ordinary.remaining);
        if (available < 12_000 || cacheLimit == 0) return null;
        var candidates = forcingChecks(root, moves, incumbent.move());
        if (candidates.isEmpty()) return null;

        int tacticalPlies = queenFollowsCheckingSacrifice(root.position(), candidates.get(0)) ? 3 : 2;
        var verification = frontierVerification(ordinary, available, cacheLimit, tacticalPlies);
        int balance = material(root.position());
        try {
            for (Move candidate : candidates.subList(0, Math.min(2, candidates.size()))) {
                int halfPawn = POLICY.values[Kind.PAWN.ordinal()] / 2;
                // A position that has swung from near equality warrants a full look at the contender.
                int alpha = incumbent.score() < 0 && incumbent.score() >= -halfPawn ? -LIMIT : -1;
                var recovered = compareRecovery(root, incumbent.move(), candidate, depth, balance, verification, true, alpha);
                if (recovered != null) return recovered;
            }
            return null;
        } catch (BudgetExhausted exhausted) {
            return null;
        } finally {
            ordinary.remaining -= available - verification.remaining;
        }
    }

    private static boolean queenFollowsCheckingSacrifice(ChessPosition position, Move check) {
        if (position.pieceAt(check.from()).kind() == Kind.QUEEN) return false;
        var target = position.pieceAt(check.to());
        if (target == null || target.kind() != Kind.PAWN) return false;
        var checked = position.playGenerated(check);
        for (Move evasion : checked.legalCapturesAndPromotions()) {
            if (evasion.to() != check.to() || checked.pieceAt(evasion.from()).kind() != Kind.PAWN) continue;
            var exchanged = checked.playGenerated(evasion);
            for (Move reply : exchanged.legalCapturesAndPromotions()) {
                if (reply.to() == evasion.to() && exchanged.pieceAt(reply.from()).kind() == Kind.QUEEN
                        && exchanged.playGenerated(reply).isCheck()) return true;
            }
        }
        return false;
    }

    private static List<Move> forcingChecks(RootSearch root, List<Move> moves, Move incumbent) {
        return moves.stream().filter(move -> !move.equals(incumbent) && !root.repetitionOffers().contains(move))
                .filter(move -> {
                    var position = root.position().playGenerated(move);
                    // The existing tactical frontier verifies checks with a single legal evasion.
                    return position.isCheck() && position.legalMoves().size() == 2;
                }).collect(Collectors.collectingAndThen(Collectors.toList(), Collections::unmodifiableList));
    }

    private static Variation verifyQuietKing(RootSearch root, Variation incumbent, Variation alternative,
                                             Map<Move, Line> scores, int depth, SearchBudget ordinary, int cacheLimit) {
        var position = root.position();
        var move = alternative.move();
        var old = scores.get(incumbent.move());
        var next = scores.get(move);
        int pawn = POLICY.values[Kind.PAWN.ordinal()];
        if (old == null || next == null || !old.exact() || !next.exact()
                || old.ending() != Ending.HORIZON || next.ending() != Ending.HORIZON
                || old.score() >= 0 || next.score() > 0 || next.score() <= old.score()
                || position.isCheck() || root.repetitionOffers().contains(move)
                || position.pieceAt(move.from()).kind() != Kind.KING || captureOrder(position, move) != 0) return null;

        var checked = position.playGenerated(incumbent.move());
        if (!checked.isCheck() || checked.legalMoves().size() <= 2) return null;
        int available = Math.min(60_000, ordinary.remaining);
        if (available < 30_000 || cacheLimit == 0) return null;

        var proof = frontierVerification(ordinary, available, cacheLimit, 2);
        int balance = material(position);
        try {
            var proposed = root.lineWindow(move, depth, -LIMIT, LIMIT, proof, balance);
            if (!proposed.exact() || proposed.ending() != Ending.HORIZON || proposed.score() < pawn / 2) return null;
            int ceiling = Math.min(pawn / 4, proposed.score() - 3 * pawn / 4);
            var original = root.lineWindow(incumbent.move(), depth, ceiling, ceiling + 1, proof, balance);
            if (original.ending() != Ending.HORIZON || original.score() > ceiling) return null;
            return proposed.moves().size() > depth ? nominalVariation(root, proposed, depth, balance)
                    : new Variation(proposed.moves(), proposed.score(), proposed.balance() - balance, proposed.ending());
        } catch (BudgetExhausted exhausted) {
            return null;
        } finally {
            ordinary.remaining -= available - proof.remaining;
        }
    }

    private static Variation verifyEvenLeader(RootSearch root, Move incumbent, Move contender, int depth,
                                              SearchBudget ordinary, int cacheLimit) {
        int available = Math.min(60_000, ordinary.remaining);
        if (available == 0 || cacheLimit == 0) return null;
        var verification = frontierVerification(ordinary, available, cacheLimit, 2);
        try {
            return compareRecovery(root, incumbent, contender, depth, material(root.position()), verification, true);
        } catch (BudgetExhausted exhausted) {
            return null;
        } finally {
            ordinary.remaining -= available - verification.remaining;
        }
    }

    private static Variation verifyLosingRoot(RootSearch root, List<Move> moves, Variation incumbent,
                                               Map<Move, Line> scores, Map<Move, Line> priorScores,
                                               SearchBudget ordinary, int cacheLimit) {
        int available = Math.min(60_000, ordinary.remaining);
        var old = scores.get(incumbent.move());
        if (available == 0 || cacheLimit == 0 || old == null || !old.exact()
                || old.ending() != Ending.HORIZON || old.score() >= 0) return null;

        var candidates = new ArrayList<Move>();
        candidates.add(incumbent.move());
        int floor = old.score() - POLICY.values[Kind.PAWN.ordinal()];
        for (Move move : moves) {
            var estimate = scores.get(move);
            if (!move.equals(incumbent.move()) && (estimate == null || estimate.score() >= floor)) candidates.add(move);
        }
        if (candidates.size() < 2) return null;

        var verification = frontierVerification(ordinary, available, cacheLimit, 2);
        int balance = material(root.position());
        int depth = MatchAiPolicy.BASE_PLIES + 4;
        try {
            var prior = priorScores.get(incumbent.move());
            var alternative = strongestExactAlternative(candidates, priorScores, incumbent.move());
            if (prior != null && prior.exact() && prior.score() >= 0 && alternative != null) {
                var previous = priorScores.get(alternative);
                var current = scores.get(alternative);
                if (previous.score() >= 0 && prior.score() - previous.score() <= POLICY.values[Kind.PAWN.ordinal()]
                        && current != null && current.ending() == Ending.HORIZON && current.score() > old.score()) {
                    var recovered = compareRecovery(root, incumbent.move(), alternative, depth, balance, verification, true);
                    if (recovered != null) return recovered;
                }
            }
            var scout = deepen(root, candidates, MatchAiPolicy.BASE_PLIES + 1, verification, 0, Map.of());
            var nominee = scout.ranked().get(0).move();
            if (nominee.equals(incumbent.move())) return null;
            var recovered = root.lineWindow(nominee, depth, -101, LIMIT, verification, balance);
            if (!recovered.exact() || recovered.ending() != Ending.HORIZON || recovered.score() < -100) return null;
            int ceiling = Math.min(-1, recovered.score() - 150);
            var original = root.lineWindow(incumbent.move(), depth, ceiling, ceiling + 1, verification, balance);
            if (original.ending() != Ending.HORIZON || original.score() > ceiling) return null;
            return recovered.moves().size() > depth ? nominalVariation(root, recovered, depth, balance)
                    : new Variation(recovered.moves(), recovered.score(), recovered.balance() - balance, recovered.ending());
        } catch (BudgetExhausted exhausted) {
            return null;
        } finally {
            ordinary.remaining -= available - verification.remaining;
        }
    }

    private static HardCandidateSearch.Context candidateContext(ChessPosition position, List<ChessPosition> history,
                                                                 int quietPlies) {
        var reversible = new ArrayList<ChessPosition.SearchKey>();
        for (int index = Math.max(0, history.size() - quietPlies); index < history.size(); index++) {
            reversible.add(history.get(index).searchKey());
        }
        reversible.add(position.searchKey());
        return new HardCandidateSearch.Context(position, quietPlies, reversible);
    }

    private static Variation verifyRookSacrifice(RootSearch root, List<Move> moves, Variation incumbent, int depth,
                                                  SearchBudget ordinary, List<ChessPosition> history, int quietPlies) {
        int halfPawn = POLICY.values[Kind.PAWN.ordinal()] / 2;
        var position = root.position();
        if (ordinary.remaining < 65_000 || position.isCheck() || incumbent.ending() != Ending.HORIZON
                || Math.abs(incumbent.score()) > halfPawn || position.playGenerated(incumbent.move()).isCheck()) return null;

        Move sacrifice = null;
        for (Move move : moves) {
            if (move.equals(incumbent.move()) || root.repetitionOffers().contains(move)
                    || position.pieceAt(move.from()).kind() != Kind.ROOK) continue;
            var checked = position.playGenerated(move);
            if (!checked.isCheck() || checked.legalMoves().size() > 2 || !queenFollowsCheckingSacrifice(position, move)) continue;
            if (sacrifice != null) return null;
            sacrifice = move;
        }
        if (sacrifice == null) return null;

        var policy = HardMasterPolicy.next();
        var context = candidateContext(position, history, quietPlies);
        var attack = context.play(sacrifice);
        var scout = new HardCandidateSearch(policy::evaluate, HardCandidateSearch.DrawPolicy.AUTOMATIC_ONLY,
                false, policy.rootPv(), policy.pvs(), policy.moveHints(), policy.cutoffOrdering(),
                0, policy.quietTactics().mode());
        var proposed = searchCandidateLine(scout, policy, attack, depth - 1, -LIMIT, LIMIT, 16_000, ordinary);
        if (proposed.bound() != HardCandidateSearch.Bound.EXACT || proposed.score() >= 0
                || proposed.score() <= -MATE + 64 || proposed.line().size() < depth - 1) return null;

        int score = -proposed.score();
        int floor = Math.max(1, halfPawn - score);
        var original = searchCandidateLine(scout, policy, context.play(incumbent.move()), depth - 1,
                floor - 1, floor, 30_000, ordinary);
        if (original.bound() != HardCandidateSearch.Bound.LOWER || original.score() < floor) return null;

        // The extra reply must preserve the attack before a short exact comparison can change the move.
        var deeper = searchCandidateLine(scout, policy, attack, depth, -LIMIT, LIMIT, 52_000, ordinary);
        if (deeper.bound() != HardCandidateSearch.Bound.EXACT || deeper.score() > -halfPawn) return null;

        return candidateVariation(position, sacrifice, proposed.line(), depth, score);
    }

    private static Move passerDeflection(RootSearch root, List<Move> moves) {
        var position = root.position();
        if (position.isCheck()) return null;
        Move deflection = null;
        for (Move move : moves) {
            if (root.repetitionOffers().contains(move) || !isMinor(position.pieceAt(move.from()).kind())
                    || MatchMaterial.victim(position, move) == null) continue;
            var after = position.playGenerated(move);
            for (Move reply : after.legalCapturesAndPromotions()) {
                if (reply.to() != move.to() || after.pieceAt(reply.from()).kind() != Kind.PAWN
                        || !PawnRace.opensPassedPawnFile(after.playGenerated(reply), reply.from(), position.turn())) continue;
                if (deflection != null && !deflection.equals(move)) return null;
                deflection = move;
            }
        }
        return deflection;
    }

    private static Variation verifyPasserDeflection(RootSearch root, List<Move> moves, Result best,
                                                     int depth, SearchBudget ordinary, int cacheLimit) {
        int pawn = POLICY.values[Kind.PAWN.ordinal()];
        var leader = best.ranked().get(0);
        if (ordinary.remaining < 110_000 || cacheLimit == 0
                || leader.ending() != Ending.HORIZON || leader.score() > -2 * pawn) return null;

        Move capture = passerDeflection(root, moves);
        if (capture == null || best.ranked().stream().anyMatch(line -> line.move().equals(capture))) return null;
        int balance = material(root.position());
        int pairNodes = 50_000;
        var proof = tacticalVerification(ordinary, pairNodes, cacheLimit, 2);
        proof.verifyFrontierEvasions = true;
        Line candidate;
        try {
            candidate = root.lineWindow(capture, depth, -LIMIT, LIMIT, proof, balance);
            if (!candidate.exact() || candidate.ending() != Ending.HORIZON || candidate.score() < 0
                    || !hasRootPromotion(candidate)) return null;
            int ceiling = Math.min(-1, candidate.score() - 3 * pawn / 4);
            for (var alternative : best.ranked()) {
                if (alternative.score() != leader.score()) break;
                var previous = root.lineWindow(alternative.move(), depth, ceiling, ceiling + 1, proof, balance);
                if (previous.ending() != Ending.HORIZON || previous.score() > ceiling) return null;
            }
        } catch (BudgetExhausted exhausted) {
            return null;
        } finally {
            ordinary.remaining -= pairNodes - proof.remaining;
        }

        // Move the horizon one ply deeper and shorten the tactical extension by one.
        // The extra full-width reply must preserve the promotion in the principal variation.
        int confirmNodes = 60_000;
        var confirmation = tacticalVerification(ordinary, confirmNodes, cacheLimit, 1);
        confirmation.verifyFrontierEvasions = true;
        try {
            var deeper = root.lineWindow(capture, depth + 1, -LIMIT, LIMIT, confirmation, balance);
            if (!deeper.exact() || deeper.ending() != Ending.HORIZON || deeper.score() < 0
                    || !hasRootPromotion(deeper)) return null;
            return nominalVariation(root, candidate, depth, balance);
        } catch (BudgetExhausted exhausted) {
            return null;
        } finally {
            ordinary.remaining -= confirmNodes - confirmation.remaining;
        }
    }

    private static boolean hasRootPromotion(Line line) {
        for (int index = 0; index < line.moves().size(); index += 2) {
            if (line.moves().get(index).promotion() != null) return true;
        }
        return false;
    }

    private static Variation verifyPasserRelease(RootSearch root, Variation incumbent, Line atDepth, Move capture,
                                                  int depth, SearchBudget ordinary, List<ChessPosition> history, int quietPlies) {
        int pawn = POLICY.values[Kind.PAWN.ordinal()];
        if (ordinary.remaining < 110_000 || capture == null || capture.equals(incumbent.move())
                || root.repetitionOffers().contains(capture) || atDepth == null || !atDepth.exact()
                || atDepth.ending() != Ending.HORIZON || atDepth.score() > -pawn
                || incumbent.ending() != Ending.HORIZON || incumbent.score() - atDepth.score() < 2 * pawn) return null;

        var position = root.position();
        var victim = MatchMaterial.victim(position, capture);
        if (position.isCheck() || victim == null || victim.kind() != Kind.PAWN
                || !isMinor(position.pieceAt(capture.from()).kind())) return null;
        var checked = position.playGenerated(capture);
        if (!checked.isCheck() || checked.legalMoves().size() > 2
                || !PawnRace.opensPassedPawnFile(checked, capture.to(), position.turn())) return null;

        var policy = HardMasterPolicy.next();
        var context = candidateContext(position, history, quietPlies);
        var scout = new HardCandidateSearch(board -> policy.evaluate(board) + PawnRace.nearPromotionPressure(board, pawn),
                HardCandidateSearch.DrawPolicy.AUTOMATIC_ONLY, false, policy.rootPv(), policy.pvs(), policy.moveHints(),
                policy.cutoffOrdering(), 0, policy.quietTactics().mode());
        var attack = context.play(capture);
        var proposed = searchCandidateLine(scout, policy, attack, depth - 1,
                -LIMIT, LIMIT, 55_000, ordinary);
        if (proposed.bound() != HardCandidateSearch.Bound.EXACT || proposed.score() > -2 * pawn
                || proposed.score() <= -MATE + 64 || proposed.line().size() < depth - 1) return null;

        int score = -proposed.score();
        int floor = pawn / 4 - score;
        var original = searchCandidateLine(scout, policy, context.play(incumbent.move()), depth - 1,
                floor - 1, floor, 42_000, ordinary);
        if (original.bound() != HardCandidateSearch.Bound.LOWER || original.score() < floor) return null;

        // The extra reply must preserve the passer's advantage before the completed pair can replace the move.
        var deeper = searchCandidateLine(scout, policy, attack, depth, -LIMIT, LIMIT, 82_000, ordinary);
        if (deeper.bound() != HardCandidateSearch.Bound.EXACT || deeper.score() > -2 * pawn) return null;
        return candidateVariation(position, capture, proposed.line(), depth, score);
    }

    private static Variation candidateVariation(ChessPosition position, Move move, List<Move> reply, int depth, int score) {
        var line = new ArrayList<Move>();
        line.add(move);
        line.addAll(reply.subList(0, depth - 1));
        var end = position;
        for (Move step : line) end = end.playGenerated(step);
        return new Variation(line, score, materialFor(end, position.turn()) - material(position), Ending.HORIZON);
    }

    private static HardCandidateSearch.Result searchCandidateLine(HardCandidateSearch scout, HardMasterPolicy policy,
                                                                  HardCandidateSearch.Context position, int depth,
                                                                  int alpha, int beta, int cap, SearchBudget ordinary) {
        long available = Math.min(cap, ordinary.remaining);
        var limits = new HardCandidateSearch.Limits(policy.limits().maxDepth(), policy.limits().quiescencePlies(),
                available, policy.limits().tableEntries());
        var result = scout.fixed(position, depth, limits, alpha, beta);
        ordinary.remaining -= (int) result.nodes();
        checkInterrupted();
        return result;
    }

    private static Variation confirmIndependentCandidate(RootSearch root, Variation incumbent, Line ordinaryScore,
                                                          SearchBudget ordinary, int cacheLimit,
                                                          List<ChessPosition> history, int quietPlies) {
        int pawn = POLICY.values[Kind.PAWN.ordinal()];
        if (cacheLimit == 0 || ordinary.remaining < 30_000 || ordinaryScore == null || !ordinaryScore.exact()
                || ordinaryScore.ending() != Ending.HORIZON || ordinaryScore.score() > -pawn) return null;

        var policy = HardMasterPolicy.next();
        int available = Math.min(60_000, ordinary.remaining / 2);
        var limits = new HardCandidateSearch.Limits(policy.limits().maxDepth(), policy.limits().quiescencePlies(),
                available, policy.limits().tableEntries());
        var context = candidateContext(root.position(), history, quietPlies);
        var scout = new HardCandidateSearch(policy::evaluate, HardCandidateSearch.DrawPolicy.AUTOMATIC_ONLY,
                false, policy.rootPv(), policy.pvs(), policy.moveHints(), policy.cutoffOrdering(), 0, policy.quietTactics().mode());
        var candidate = scout.iterative(context, limits, () -> Thread.currentThread().isInterrupted());
        ordinary.remaining -= (int) candidate.nodes();
        checkInterrupted();
        if (candidate.bound() != HardCandidateSearch.Bound.EXACT || candidate.completedDepth() < 3 || candidate.line().isEmpty()) return null;
        Move choice = candidate.line().get(0);
        if (choice.equals(incumbent.move()) || root.repetitionOffers().contains(choice)) return null;
        if (!root.position().isCheck()) {
            var response = root.position().playGenerated(choice);
            if (!response.isCheck() || response.legalMoves().size() > 2) return null;
        }

        available = Math.min(60_000, ordinary.remaining);
        var verification = frontierVerification(ordinary, available, cacheLimit, 2);
        int balance = material(root.position());
        int depth = MatchAiPolicy.BASE_PLIES + 3;
        try {
            var proposed = root.lineWindow(choice, depth, -LIMIT, LIMIT, verification, balance);
            if (!proposed.exact() || proposed.ending() != Ending.HORIZON) return null;
            int ceiling = Math.min(-1, proposed.score() - pawn);
            var original = root.lineWindow(incumbent.move(), depth, ceiling, ceiling + 1, verification, balance);
            if (original.score() > ceiling) return null;
            return proposed.moves().size() > depth ? nominalVariation(root, proposed, depth, balance)
                    : new Variation(proposed.moves(), proposed.score(), proposed.balance() - balance, proposed.ending());
        } catch (BudgetExhausted exhausted) {
            return null;
        } finally {
            ordinary.remaining -= available - verification.remaining;
        }
    }

    private static Variation confirmQuietRecovery(RootSearch root, List<Move> moves, Variation incumbent,
                                                  Map<Move, Line> scores, SearchBudget ordinary, int cacheLimit) {
        var old = scores.get(incumbent.move());
        int pawn = POLICY.values[Kind.PAWN.ordinal()];
        if (cacheLimit == 0 || ordinary.remaining < 25_000 || old == null || !old.exact()
                || old.ending() != Ending.HORIZON || old.score() > -2 * pawn
                || !root.position().playGenerated(incumbent.move()).isCheck()) return null;

        int highest = scores.values().stream().filter(Line::exact).mapToInt(Line::score).max().orElse(0);
        if (highest >= 0) return null;
        var candidates = new ArrayList<Move>();
        for (Move move : moves) {
            var estimate = scores.get(move);
            if (estimate == null || estimate.score() < highest - pawn || root.repetitionOffers().contains(move)
                    || root.position().playGenerated(move).isCheck()) continue;
            candidates.add(move);
        }
        if (candidates.isEmpty()) return null;

        int available = Math.min(60_000, ordinary.remaining);
        var verification = frontierVerification(ordinary, available, cacheLimit, 2);
        int balance = material(root.position());
        int depth = MatchAiPolicy.BASE_PLIES + 4;
        try {
            var scout = deepen(root, candidates, MatchAiPolicy.BASE_PLIES + 1, verification, pawn, Map.of());
            Move reserve = null;
            var ranked = scout.ranked();
            Move quietLeader = ranked.get(0).move();
            for (var option : ranked.subList(0, Math.min(4, ranked.size()))) {
                var test = root.lineWindow(option.move(), depth - 1, -1, 0, verification, balance);
                if (test.score() < 0) {
                    // A marginal fail-low can nominate the shallow leader. The deeper comparison supplies the proof.
                    if (option.move().equals(quietLeader) && test.ending() == Ending.HORIZON && test.score() >= -pawn / 2) {
                        reserve = quietLeader;
                    }
                    continue;
                }
                var verified = compareRecovery(root, incumbent.move(), option.move(), depth, balance, verification, true);
                if (verified != null) return verified;
            }
            return reserve == null ? null : compareRecovery(root, incumbent.move(), reserve, depth, balance, verification, true);
        } catch (BudgetExhausted exhausted) {
            return null;
        } finally {
            ordinary.remaining -= available - verification.remaining;
        }
    }

    private static boolean admitsDefensiveScout(ChessPosition position, Move incumbent) {
        return position.isCheck() ? position.pieceAt(incumbent.from()).kind() == Kind.KING
                : position.playGenerated(incumbent).isCheck();
    }

    private static Variation confirmForcingAlternative(RootSearch root, List<Move> moves, Variation incumbent,
                                                      Map<Move, Line> scores, SearchBudget ordinary, int cacheLimit) {
        int available = Math.min(60_000, ordinary.remaining);
        var old = scores.get(incumbent.move());
        if (available == 0 || cacheLimit == 0 || old == null || !old.exact()
                || old.ending() != Ending.HORIZON || old.score() >= 0) return null;

        int evenScore = scores.values().stream().filter(Line::exact).mapToInt(Line::score).max().orElse(0);
        if (evenScore >= 0) return null;
        int minimum = evenScore - POLICY.values[Kind.PAWN.ordinal()];
        var current = root.position().playGenerated(incumbent.move());
        int replyLimit = current.isCheck() ? Math.min(2, current.legalMoves().size() - 1) : 2;
        Move challenger = null;
        int strongest = minimum - 1;
        for (Move move : moves) {
            var estimate = scores.get(move);
            // A fail-low score can nominate a move. The new comparison establishes the exact score.
            if (move.equals(incumbent.move()) || estimate.ending() != Ending.HORIZON || estimate.score() <= strongest) continue;
            var next = root.position().playGenerated(move);
            if (!next.isCheck() || next.legalMoves().size() > replyLimit) continue;
            challenger = move;
            strongest = estimate.score();
        }
        if (challenger == null) return null;

        var verification = frontierVerification(ordinary, available, cacheLimit, 2);
        try {
            return compareRecovery(root, incumbent.move(), challenger, MatchAiPolicy.BASE_PLIES + 4,
                    material(root.position()), verification, true);
        } catch (BudgetExhausted exhausted) {
            return null;
        } finally {
            ordinary.remaining -= available - verification.remaining;
        }
    }

    private static Move strongestExactAlternative(List<Move> moves, Map<Move, Line> scores, Move incumbent) {
        Move best = null;
        int top = -LIMIT;
        for (Move move : moves) {
            var line = scores.get(move);
            if (!move.equals(incumbent) && line != null && line.exact() && line.ending() == Ending.HORIZON
                    && line.score() > top) {
                best = move;
                top = line.score();
            }
        }
        return best;
    }

    private static Variation verifyEvenComparison(RootSearch root, Variation incumbent, Move contender, int earlierDepth,
                                                   int depth, SearchBudget ordinary, int cacheLimit, int tacticalPlies,
                                                   boolean allowEarlierTie) {
        if (contender == null || contender.equals(incumbent.move()) || incumbent.ending() != Ending.HORIZON) return null;
        // A material-focused leaf search cannot settle the value of an existing forcing check.
        if (tacticalPlies > 0 && root.position().playGenerated(incumbent.move()).isCheck()) return null;
        int available = Math.min(60_000, ordinary.remaining);
        if (available == 0 || cacheLimit == 0) return null;

        var verification = frontierVerification(ordinary, available, cacheLimit, tacticalPlies);
        int balance = material(root.position());
        try {
            var shallowIncumbent = root.lineWindow(incumbent.move(), earlierDepth, -LIMIT, LIMIT, verification, balance);
            var shallowChallenger = root.lineWindow(contender, earlierDepth, -LIMIT, LIMIT, verification, balance);
            if (!shallowIncumbent.exact() || !shallowChallenger.exact()
                    || shallowIncumbent.ending() != Ending.HORIZON || shallowChallenger.ending() != Ending.HORIZON
                    || shallowChallenger.score() < shallowIncumbent.score()
                    || !allowEarlierTie && shallowChallenger.score() == shallowIncumbent.score()) return null;

            return compareRecovery(root, incumbent.move(), contender, depth, balance, verification,
                    depth == MatchAiPolicy.BASE_PLIES + 4 && tacticalPlies == 0);
        } catch (BudgetExhausted exhausted) {
            return null;
        } finally {
            ordinary.remaining -= available - verification.remaining;
        }
    }

    private static Variation compareRecovery(RootSearch root, Move incumbent, Move contender, int depth,
                                             int balance, SearchBudget verification, boolean challengerFirst) {
        return compareRecovery(root, incumbent, contender, depth, balance, verification, challengerFirst, -1);
    }

    private static Variation compareRecovery(RootSearch root, Move incumbent, Move contender, int depth,
                                             int balance, SearchBudget verification, boolean challengerFirst,
                                             int contenderAlpha) {
        Line viable = null;
        if (challengerFirst) {
            viable = root.lineWindow(contender, depth, contenderAlpha, LIMIT, verification, balance);
            if (!viable.exact() || viable.ending() != Ending.HORIZON || viable.score() < 0) return null;
        }
        Line recovered = viable;
        if (recovered == null) {
            var original = root.lineWindow(incumbent, depth, -LIMIT, LIMIT, verification, balance);
            if (!original.exact() || original.ending() != Ending.HORIZON || original.score() >= 0) return null;
            recovered = root.lineWindow(contender, depth, -LIMIT, LIMIT, verification, balance);
            if (!isEvenRecovery(original, recovered)) return null;
        } else {
            int ceiling = Math.min(-1, recovered.score() - POLICY.values[Kind.PAWN.ordinal()]);
            var original = root.lineWindow(incumbent, depth, ceiling, ceiling + 1, verification, balance);
            if (original.ending() != Ending.HORIZON || original.score() > ceiling) return null;
        }
        return recovered.moves().size() > depth
                ? nominalVariation(root, recovered, depth, balance)
                : new Variation(recovered.moves(), recovered.score(), recovered.balance() - balance, recovered.ending());
    }

    private static SearchBudget frontierVerification(SearchBudget ordinary, int available, int cacheLimit, int extension) {
        // The ordinary iteration has stopped. Reuse its capacity with fresh exact scores and bounds.
        ordinary.transpositions.clear();
        ordinary.bounds.clear();
        return tacticalVerification(ordinary, available, cacheLimit, extension);
    }

    private static SearchBudget tacticalVerification(SearchBudget ordinary, int available, int cacheLimit, int extension) {
        var verification = new SearchBudget(available, extension, Math.min(cacheLimit, available));
        verification.principalVariationSearch = true;
        verification.checkOrderBonus = ordinary.checkOrderBonus;
        verification.quietMoveOrdering = new QuietMoveOrdering();
        verification.reuseFrontierWork();
        return verification;
    }

    private static Variation confirmRookExchange(RootSearch root, List<Move> moves, Variation incumbent,
                                                 SearchBudget ordinary, int cacheLimit) {
        if (incumbent.ending() != Ending.HORIZON || root.position().isCheck()) return null;
        int available = Math.min(60_000, ordinary.remaining);
        if (available == 0 || cacheLimit == 0) return null;
        var candidates = threatenedRookExchanges(root, moves, incumbent);
        if (candidates.isEmpty()) return null;

        var verification = frontierVerification(ordinary, available, cacheLimit, 3);
        verification.verifyCheckingForks = true;
        int balance = material(root.position());
        try {
            int shallow = MatchAiPolicy.BASE_PLIES + 1;
            var stable = root.lineWindow(incumbent.move(), shallow, -LIMIT, LIMIT, verification, balance);
            if (!stable.exact() || stable.ending() != Ending.HORIZON) return null;
            Move challenger = null;
            int shallowScore = stable.score();
            for (Move move : candidates) {
                var line = root.lineWindow(move, shallow, -LIMIT, LIMIT, verification, balance);
                if (line.exact() && line.ending() == Ending.HORIZON && line.score() > shallowScore) {
                    challenger = move;
                    shallowScore = line.score();
                }
            }
            if (challenger == null) return null;

            int depth = shallow + 2;
            var proposed = root.lineWindow(challenger, depth, -LIMIT, LIMIT, verification, balance);
            int pawn = POLICY.values[Kind.PAWN.ordinal()];
            if (!proposed.exact() || proposed.ending() != Ending.HORIZON || proposed.score() < pawn) return null;
            // An upper bound is sufficient to show that the incumbent cannot match this exact score.
            int ceiling = proposed.score() - pawn;
            var original = root.lineWindow(incumbent.move(), depth, ceiling, ceiling + 1, verification, balance);
            return original.score() <= ceiling ? nominalVariation(root, proposed, depth, balance) : null;
        } catch (BudgetExhausted exhausted) {
            return null;
        } finally {
            ordinary.remaining -= available - verification.remaining;
        }
    }

    private static List<Move> threatenedRookExchanges(RootSearch root, List<Move> moves, Variation incumbent) {
        var frontier = root.position();
        for (Move move : incumbent.line()) frontier = frontier.playGenerated(move);
        var threatenedRooks = new HashSet<Integer>();
        for (Move capture : frontier.legalCapturesAndPromotions()) {
            int square = capture.to();
            var victim = frontier.pieceAt(square);
            if (victim != null && victim.kind() == Kind.ROOK && frontier.pieceAt(capture.from()).kind() == Kind.QUEEN
                    && incumbent.line().stream().noneMatch(move -> move.from() == square || move.to() == square)) {
                threatenedRooks.add(square);
            }
        }
        var position = root.position();
        return moves.stream().filter(move -> threatenedRooks.contains(move.from())
                && !root.repetitionOffers().contains(move) && isSupportedRookCapture(position, move)).collect(Collectors.toList());
    }

    private static boolean isSupportedRookCapture(ChessPosition position, Move move) {
        var victim = position.pieceAt(move.to());
        if (victim == null || victim.kind() != Kind.PAWN) return false;
        var offered = position.playGenerated(move);
        for (Move reply : offered.legalCapturesAndPromotions()) {
            if (reply.to() != move.to() || offered.pieceAt(reply.from()).kind() != Kind.QUEEN) continue;
            var taken = offered.playGenerated(reply);
            if (taken.legalCapturesAndPromotions().stream().anyMatch(recapture ->
                    recapture.to() == move.to() && taken.pieceAt(recapture.from()).kind() == Kind.ROOK)) return true;
        }
        return false;
    }

    private record FrontierCandidate(Move move, int extraPly) { }

    private static Variation confirmTacticalFrontier(RootSearch root, List<Move> moves, Variation incumbent,
                                                      SearchBudget ordinary, int cacheLimit) {
        if (incumbent.ending() != Ending.HORIZON || root.position().isCheck()
                || root.position().playGenerated(incumbent.move()).isCheck()) return null;
        int available = Math.min(60_000, ordinary.remaining);
        if (available == 0 || cacheLimit == 0) return null;
        int advancingPawn = pendingPromotionOrigin(root.position(), incumbent);
        var candidates = new ArrayList<FrontierCandidate>();
        for (Move move : moves) {
            if (root.repetitionOffers().contains(move)) continue;
            if (move.to() == advancingPawn) candidates.add(new FrontierCandidate(move, 0));
            else if (hasForcingEvasions(root.position(), move)) candidates.add(new FrontierCandidate(move, 1));
        }
        if (candidates.isEmpty()) return null;

        var verification = frontierVerification(ordinary, available, cacheLimit, 0);
        int balance = material(root.position());
        try {
            int shallow = MatchAiPolicy.BASE_PLIES + 1;
            var shallowIncumbent = root.lineWindow(incumbent.move(), shallow, -LIMIT, LIMIT, verification, balance);
            if (!shallowIncumbent.exact() || shallowIncumbent.ending() != Ending.HORIZON) return null;
            FrontierCandidate challenger = null;
            int shallowScore = shallowIncumbent.score();
            for (var candidate : candidates) {
                var line = root.lineWindow(candidate.move(), shallow + candidate.extraPly(), -LIMIT, LIMIT, verification, balance);
                if (line.exact() && line.ending() == Ending.HORIZON && line.score() > shallowScore) {
                    challenger = candidate;
                    shallowScore = line.score();
                }
            }
            if (challenger == null) return null;
            int depth = shallow + 2;
            var original = root.lineWindow(incumbent.move(), depth, -LIMIT, LIMIT, verification, balance);
            var proposed = root.lineWindow(challenger.move(), depth + challenger.extraPly(), -LIMIT, LIMIT, verification, balance);
            if (!original.exact() || !proposed.exact() || original.ending() != Ending.HORIZON || proposed.ending() != Ending.HORIZON
                    || (challenger.extraPly() == 0 && original.score() >= 0)
                    || proposed.score() < 0 || proposed.score() - original.score() < POLICY.values[Kind.PAWN.ordinal()]) return null;
            return nominalVariation(root, proposed, depth, balance);
        } catch (BudgetExhausted exhausted) {
            return null;
        } finally {
            ordinary.remaining -= available - verification.remaining;
        }
    }

    private static Variation nominalVariation(RootSearch root, Line line, int depth, int balance) {
        // Verification can score beyond the nominal horizon of the displayed PV.
        var pv = line.moves().subList(0, depth);
        var position = root.position();
        for (Move move : pv) position = position.playGenerated(move);
        return new Variation(pv, line.score(), materialFor(position, root.position().turn()) - balance, line.ending());
    }

    /** The first reply can leave an opponent pawn one legal move from promotion at the frontier. */
    private static int pendingPromotionOrigin(ChessPosition root, Variation incumbent) {
        var line = incumbent.line();
        if (line.size() < 2) return -1;
        var afterRoot = root.playGenerated(line.get(0));
        var advance = line.get(1);
        var pawn = afterRoot.pieceAt(advance.from());
        if (pawn.kind() != Kind.PAWN || advance.promotion() != null
                || advance.to() / 8 != (pawn.side() == Side.WHITE ? 6 : 1)) return -1;

        var frontier = afterRoot.playGenerated(advance);
        for (Move move : line.subList(2, line.size())) {
            if (move.from() == advance.to() || move.to() == advance.to()) return -1;
            frontier = frontier.playGenerated(move);
        }
        return frontier.legalCapturesAndPromotions().stream()
                .anyMatch(move -> move.from() == advance.to() && move.promotion() != null) ? advance.from() : -1;
    }

    private static boolean hasForcingEvasions(ChessPosition position, Move check) {
        var checked = position.playGenerated(check);
        if (!checked.isCheck()) return false;
        var replies = checked.legalMoves();
        if (replies.size() == 1) return true;
        if (replies.size() != 2 || !checked.isCheckedFrom(check.to())) return false;

        int king = checked.kingSquare(checked.turn());
        var first = replies.get(0);
        var second = replies.get(1);
        boolean firstMovesKing = first.from() == king;
        if (firstMovesKing == (second.from() == king)) return false;
        var block = firstMovesKing ? second : first;
        if (checked.pieceAt(block.to()) != null) return false;

        // A block that the checking piece can capture with check earns a search of both replies.
        var blocked = checked.playGenerated(block);
        return blocked.legalCapturesAndPromotions().stream().anyMatch(capture -> capture.from() == check.to()
                && capture.to() == block.to() && blocked.playGenerated(capture).isCheck());
    }

    private static SearchReport confirmPawnPlan(RootSearch root,SearchBudget budget,MatchAiPolicy.Search search,
                                                int completed,int cache,List<ChessPosition> history,int quietPlies) {
        var policy=PawnPushPolicy.CURRENT;
        if(!policy.enabled()||!PawnPushProof.eligible(root.position(),policy.maxPawns()))return null;
        int before=budget.remaining;
        var proof=new PawnPushProof(root.position().turn(),budget::visit,cache,history);
        if(budget.adaptive!=null)budget.adaptive.exchangeProof(true);
        try {
            var forced=proof.prove(root.position(),policy.maxPlies(),quietPlies);
            if(forced==null)return null;
            var end=root.position();for(var move:forced.line())end=end.play(move);
            var ending=end.isCheckmate()?Ending.CHECKMATE:Ending.HORIZON;
            int score=ending==Ending.CHECKMATE?MATE-forced.line().size():positionValue(end,root.position().turn());
            var line=new Variation(forced.line(),score,materialFor(end,root.position().turn())-material(root.position()),ending);
            var certificate=new PawnPushProof.Certificate(policy.maxPlies(),forced.line().size(),before-budget.remaining,
                    proof.defenderReplies(),cache,quietPlies,PawnPushProof.historyHash(history),forced.strategySha256());
            return new SearchReport(new Result(List.of(line)),completed,search.extraNodes()-budget.remaining,List.of(),Map.of(),Set.of(),Set.of(),certificate);
        } catch(BudgetExhausted exhausted) {
            return null; // No incomplete or restricted proof may replace the ordinary decision.
        } finally {if(budget.adaptive!=null)budget.adaptive.exchangeProof(false);}
    }

    private static int materialFor(ChessPosition position,Side side) {return position.turn()==side?material(position):-material(position);}

    private static Variation confirmPromotionExchange(RootSearch root, Move incumbent, Variation candidate,
                                                       int depth, SearchBudget budget) {
        var policy = PromotionExchangePolicy.CURRENT;
        if (depth < MatchAiPolicy.BASE_PLIES + 3 || depth % 2 != 0 || !policy.matches(root.position(), candidate)) return null;
        try {
            // A single odd-horizon material gain cannot override two completed even comparisons.
            if (confirmedPromotionAt(root, incumbent, candidate.move(), depth - 2, budget, policy) == null) return null;
            return confirmedPromotionAt(root, incumbent, candidate.move(), depth, budget, policy);
        } catch (BudgetExhausted exhausted) {
            return null;
        }
    }

    private static Variation confirmedPromotionAt(RootSearch root, Move incumbent, Move promotion,
                                                   int depth, SearchBudget budget, PromotionExchangePolicy policy) {
        int balance = material(root.position());
        var promoted = root.line(promotion, depth, LIMIT, budget, Objective.POSITION, balance);
        var original = root.line(incumbent, depth, LIMIT, budget, Objective.POSITION, balance);
        if (!promoted.exact() || !original.exact() || promoted.score() <= 0
                || promoted.score() <= original.score()) return null;
        var confirmed = new Variation(promoted.moves(), promoted.score(), promoted.balance() - balance, promoted.ending());
        return policy.matches(root.position(), confirmed) ? confirmed : null;
    }

    private static Move pawnExchangeCandidate(ChessPosition position, Result base) {
        var leader = base.ranked().get(0);
        var victim = position.pieceAt(leader.move().to());
        int pawn = POLICY.values[Kind.PAWN.ordinal()];
        return victim != null && victim.kind() == Kind.PAWN && leader.materialChange() >= 2 * pawn
                && leader.ending() == Ending.HORIZON && leader.move().promotion() == null ? leader.move() : null;
    }

    private static Variation verifyPawnExchange(RootSearch root, Move incumbent, Move capture, int depth, SearchBudget budget) {
        try {
            int balance = material(root.position());
            var stable = root.line(incumbent, depth, LIMIT, budget, Objective.POSITION, balance);
            var exchange = root.line(capture, depth, LIMIT, budget, Objective.POSITION, balance);
            int gain = exchange.balance() - balance;
            if (stable.ending() == Ending.HORIZON && exchange.ending() == Ending.HORIZON
                    && gain >= POLICY.values[Kind.PAWN.ordinal()] && exchange.score() > stable.score()) {
                return new Variation(exchange.moves(), exchange.score(), gain, exchange.ending());
            }
        } catch (BudgetExhausted exhausted) {
            // The incumbent stays if the comparison is incomplete.
        }
        return null;
    }

    private static boolean defersPawnCapture(ChessPosition position, Variation completed, Variation deeper, int depth) {
        Move capture = completed.move();
        var victim = position.pieceAt(capture.to());
        if (completed.ending() != Ending.HORIZON || completed.materialChange() < 0
                || victim == null || victim.kind() != Kind.PAWN || victim.side() == position.turn()
                || deeper.ending() != Ending.HORIZON || deeper.line().size() != depth || !deeper.line().get(depth - 1).equals(capture)
                || captureOrder(position, deeper.move()) != 0) return false;
        // Make sure the pawn remains the target throughout the continuation.
        for (Move move : deeper.line().subList(0, depth - 1)) {
            if (move.from() == capture.to() || move.to() == capture.to()) return false;
        }
        return true;
    }

    /** An odd-horizon piece-for-pawn capture is unresolved while a legal pawn recapture remains. */
    public static boolean unresolvedPawnRecapture(ChessPosition position, Variation previous, int completed) {
        if (completed < MatchAiPolicy.BASE_PLIES || completed % 2 == 0 || previous.ending() != Ending.HORIZON
                || previous.line().size() != completed || previous.materialChange() < 0) return false;
        var before = position;
        for (Move move : previous.line().subList(0, completed - 1)) before = before.playGenerated(move);
        Move last = previous.line().get(previous.line().size()-1);
        var piece = before.pieceAt(last.from());
        var victim = MatchMaterial.victim(before, last);
        if (piece.kind() == Kind.PAWN || piece.kind() == Kind.KING || last.promotion() != null
                || victim == null || victim.kind() != Kind.PAWN) return false;
        var after = before.playGenerated(last);
        return !after.isCheck() && after.legalCapturesAndPromotions().stream().anyMatch(reply -> reply.to() == last.to()
                && after.pieceAt(reply.from()).kind() == Kind.PAWN);
    }

    /** Only a completed common-horizon comparison may displace the normal stability guard. */
    private static boolean closedPawnRecapture(ChessPosition position, Variation previous, Result candidate, Line closed) {
        if (closed == null || !closed.exact() || closed.ending() != Ending.HORIZON
                || !unresolvedPawnRecapture(position, previous, previous.line().size())
                || closed.moves().size() != previous.line().size() + 1
                || !closed.moves().subList(0, previous.line().size()).equals(previous.line())
                || closed.balance() - material(position) >= 0 || closed.score() >= previous.score()
                || candidate.ranked().isEmpty() || candidate.ranked().get(0).score() <= closed.score()) return false;
        var before = position;
        for (Move move : previous.line()) before = before.playGenerated(move);
        Move reply = closed.moves().get(closed.moves().size()-1);
        if (reply.to() != previous.line().get(previous.line().size()-1).to() || before.pieceAt(reply.from()).kind() != Kind.PAWN
                || !before.legalCapturesAndPromotions().contains(reply)) return false;
        var after = before.playGenerated(reply);
        return !after.isCheck() && after.legalCapturesAndPromotions().stream().noneMatch(move -> move.to() == reply.to()
                && MatchMaterial.victim(after, move) != null);
    }

    static boolean stableHardLeader(Move previousLeader, Result deeper) {
        return previousLeader != null && !deeper.ranked().isEmpty()
                && previousLeader.equals(deeper.ranked().get(0).move());
    }

    public static boolean unresolvedQueenRecapture(ChessPosition position, Variation line, int completed) {
        if (completed < 5 || completed % 2 == 0 || line.ending() != Ending.HORIZON || line.line().size() != completed) return false;
        var before = position;
        for (Move move : line.line().subList(0, completed - 1)) before = before.playGenerated(move);
        var path = line.line();
        Move capture = path.get(path.size() - 1);
        if (before.pieceAt(capture.from()).kind() != Kind.QUEEN || MatchMaterial.victim(before, capture) == null) return false;
        var after = before.playGenerated(capture);
        return after.legalCapturesAndPromotions().stream().anyMatch(reply -> reply.to() == capture.to());
    }

    /** A losing odd-horizon choice may yield to a recovery confirmed at both even horizons. */
    private static boolean recoversEvenHorizonLoss(RootSearch root, Move previous, Result candidate, int depth, SearchBudget budget) {
        var leader = candidate.ranked().get(0);
        if (leader.score() < 0 || leader.ending() != Ending.HORIZON
                || candidate.ranked().stream().anyMatch(line -> line.move().equals(previous))) return false;
        try {
            int balance = material(root.position());
            var incumbent = root.lineWindow(previous, depth, -LIMIT, LIMIT, budget, balance);
            var challenger = root.lineWindow(leader.move(), depth, -LIMIT, LIMIT, budget, balance);
            return challenger.score() == leader.score() && isEvenRecovery(incumbent, challenger)
                    && corroboratedEvenLeader(root, previous, candidate, depth, budget);
        } catch (BudgetExhausted exhausted) {
            return false;
        }
    }

    private static boolean isEvenRecovery(Line incumbent, Line challenger) {
        int pawn = POLICY.values[Kind.PAWN.ordinal()];
        return incumbent.exact() && challenger.exact() && incumbent.ending() == Ending.HORIZON
                && challenger.ending() == Ending.HORIZON && incumbent.score() < 0 && challenger.score() >= 0
                && challenger.score() - incumbent.score() >= pawn;
    }

    private static boolean minorThreatensMajorAfterQuietPawn(ChessPosition position, Move incumbent, Move contender) {
        if (contender == null || position.pieceAt(incumbent.from()).kind() != Kind.PAWN
                || MatchMaterial.victim(position, incumbent) != null || !isMinor(position.pieceAt(contender.from()).kind())) {
            return false;
        }
        var after = position.playGenerated(contender);
        for (int square = 0; square < 64; square++) {
            var target = after.pieceAt(square);
            if (target != null && target.side() == after.turn() && (target.kind() == Kind.QUEEN || target.kind() == Kind.ROOK)
                    && after.attacksFrom(contender.to(), square)) return true;
        }
        return false;
    }

    private static Variation confirmQueenDeflection(RootSearch root, Move incumbent, Result candidate, int depth,
                                                     SearchBudget ordinary, int cacheLimit) {
        var leader = candidate.ranked().get(0);
        if (leader.score() >= 0 || leader.ending() != Ending.HORIZON
                || !exposesQueenAfterEveryKingEvasion(root.position(), leader.move())
                || !corroboratedEvenLeader(root, incumbent, candidate, depth, ordinary)) return null;

        int available = Math.min(60_000, ordinary.remaining);
        if (available == 0 || cacheLimit == 0) return null;
        var verification = frontierVerification(ordinary, available, cacheLimit, 1);
        int balance = material(root.position());
        try {
            var original = root.lineWindow(incumbent, depth, -LIMIT, LIMIT, verification, balance);
            var proposed = root.lineWindow(leader.move(), depth, -LIMIT, LIMIT, verification, balance);
            if (!original.exact() || !proposed.exact() || original.ending() != Ending.HORIZON
                    || proposed.ending() != Ending.HORIZON || original.score() >= 0 || proposed.score() < 0
                    || proposed.score() - original.score() < POLICY.values[Kind.PAWN.ordinal()]) return null;
            return nominalVariation(root, proposed, depth, balance);
        } catch (BudgetExhausted exhausted) {
            return null;
        } finally {
            ordinary.remaining -= available - verification.remaining;
        }
    }

    private static boolean exposesQueenAfterEveryKingEvasion(ChessPosition position, Move check) {
        var checked = position.playGenerated(check);
        if (!checked.isCheck()) return false;
        int king = checked.kingSquare(checked.turn());
        var replies = checked.legalMoves();
        if (replies.isEmpty()) return false;
        for (Move reply : replies) {
            if (reply.from() != king) return false;
            var evaded = checked.playGenerated(reply);
            boolean queenCapture = evaded.legalCapturesAndPromotions().stream().anyMatch(capture -> {
                var target = evaded.pieceAt(capture.to());
                var attacker = evaded.pieceAt(capture.from()).kind();
                return target != null && target.kind() == Kind.QUEEN && (attacker == Kind.BISHOP || attacker == Kind.KNIGHT);
            });
            if (!queenCapture) return false;
        }
        return true;
    }

    private static boolean corroboratedEvenLeader(RootSearch root, Move previous, Result candidate,
                                                   int depth, SearchBudget budget) {
        // With a zero root gap, every tied root is retained. Absence proves strict inferiority at completed H6.
        if (candidate.ranked().stream().anyMatch(line -> line.move().equals(previous))) return false;
        try {
            int balance = material(root.position());
            var incumbent = root.line(previous, depth - 2, LIMIT, budget, Objective.POSITION, balance);
            var challenger = root.line(candidate.ranked().get(0).move(), depth - 2, LIMIT, budget, Objective.POSITION, balance);
            // The H4 ordering used shallow credits; only fresh uncredited exact scores corroborate H6.
            return incumbent.exact() && challenger.exact() && incumbent.ending() == Ending.HORIZON
                    && challenger.ending() == Ending.HORIZON && challenger.score() > incumbent.score();
        } catch (BudgetExhausted exhausted) {
            return false;
        }
    }

    static void orderCheckingRootMovesFirst(ChessPosition position, List<Move> moves) {
        var checks = new HashMap<Move, Boolean>();
        for (Move move : moves) checks.put(move, position.playGenerated(move).isCheck());
        moves.sort(Comparator.comparingInt((Move move) -> checks.get(move) ? 1 : 0).reversed());
    }

    private static SearchReport rookEndgameSearch(RootSearch root, MatchAiPolicy.Search policy, int gap, Result base,
                                                 List<ChessPosition> repetitionHistory, MatchAiPolicy.RookEndgame endgamePolicy,
                                                 HardAdaptivePolicy adaptive) {
        int completed = MatchAiPolicy.BASE_PLIES;
        Result best = base;
        if (policy.maxPlies() == completed || best.ranked().isEmpty()) return new SearchReport(best, completed, 0);
        var moves = best.ranked().stream().map(Variation::move).collect(Collectors.toCollection(ArrayList::new));
        var budget = new RookSearchBudget(policy.extraNodes(), repetitionHistory, root.position());
        budget.adaptive = adaptive == null ? null : adaptive.budget(root.position());
        Move flank = null;
        Move knight = null;
        if (budget.flankRace && !root.position().isCheck()) {
            var legal = root.position().legalMoves();
            knight = PawnRace.counterplayWithKnightBlockade(root.position(), legal);
            flank = PawnRace.flankCounterplay(root.position(), legal);
        }
        int pawn = POLICY.values[Kind.PAWN.ordinal()];
        for (int depth = completed + 1; depth <= policy.maxPlies() + endgamePolicy.extensionPlies(); depth++) {
            try {
                if (knight != null && depth == MatchAiPolicy.BASE_PLIES + 2) {
                    // A defended blockade can keep both promotions out of the race beyond the search horizon.
                    var incumbent = best.ranked().get(0);
                    var plan = verifyFlankCounterplay(root, incumbent, knight, flank, depth, 3 * pawn / 4, budget, true);
                    if (plan != null) return new SearchReport(new Result(List.of(plan)), depth, policy.extraNodes() - budget.remaining);
                }
                if (flank != null && depth == MatchAiPolicy.BASE_PLIES + 3) {
                    var plan = verifyFlankCounterplay(root, best.ranked().get(0), flank, null, depth, pawn / 2, budget, true);
                    if (plan != null) return new SearchReport(new Result(List.of(plan)), depth, policy.extraNodes() - budget.remaining);
                }
                if (adaptive != null && depth == MatchAiPolicy.BASE_PLIES + 3 && budget.remaining >= 60_000) {
                    var incumbent = best.ranked().get(0);
                    var position = root.position();
                    var legal = position.legalMoves();
                    var preserved = PawnRace.saveAttackedFlankPawn(position, legal, incumbent.move());
                    boolean bishopMove = position.pieceAt(incumbent.move().from()).kind() == Kind.BISHOP;
                    var activity = preserved == null && bishopMove
                            ? RookBishopActivity.candidate(position, legal, incumbent.move()) : null;
                    if (activity != null) {
                        var plan = verifyRookBishopActivity(root, incumbent, activity, depth, budget);
                        if (plan != null) return new SearchReport(new Result(List.of(plan)), depth, policy.extraNodes() - budget.remaining);
                    }
                    if (preserved != null) {
                        var plan = verifyFlankCounterplay(root, incumbent, preserved, null, depth, -pawn / 3, budget, false);
                        if (plan != null) return new SearchReport(new Result(List.of(plan)), depth, policy.extraNodes() - budget.remaining);
                    }
                }
                var previousScores = new HashMap<Move, Integer>();
                best.ranked().forEach(line -> previousScores.put(line.move(), line.score()));
                best = deepenRookEndgame(root, moves, depth, budget, endgamePolicy.candidateGapCp(), previousScores);
                completed = depth;
                if (budget.adaptive != null) budget.adaptive.completed(completed);
                var nextMoves = best.ranked().stream().map(Variation::move).collect(Collectors.toCollection(ArrayList::new));
                boolean closeCandidates = best.ranked().size() > 1
                        && best.ranked().get(0).ending() == Ending.HORIZON
                        && best.ranked().get(1).ending() == Ending.HORIZON
                        && best.ranked().get(0).score() - best.ranked().get(1).score() <= gap;
                if (closeCandidates) {
                    nextMoves.sort(Comparator.comparingInt((Move move) -> ChessMatch.activity(root.position(), move)).reversed()
                            .thenComparing(Move::uci));
                } else {
                    Move leader = best.ranked().get(0).move();
                    nextMoves.remove(leader);
                    nextMoves.add(0, leader);
                }
                if (depth < policy.maxPlies() + endgamePolicy.extensionPlies()
                        && best.ranked().get(0).ending() == Ending.HORIZON
                        && best.ranked().get(0).score() < POLICY.values[Kind.PAWN.ordinal()]) {
                    for (Move move : moves) {
                        if (!nextMoves.contains(move) && rookForcingMove(root.position(), move)) nextMoves.add(move);
                    }
                }
                moves.clear();
                moves.addAll(nextMoves);
            } catch (BudgetExhausted exhausted) {
                break;
            }
        }
        if (completed == policy.maxPlies() + endgamePolicy.extensionPlies()
                && best.ranked().get(0).signedMatePlies() <= 0) {
            var mate = readmitRookVerification(root, base, best, completed, budget);
            if (mate != null) {
                best = new Result(List.of(mate.line()));
                completed = mate.depth();
            } else if (adaptive != null) {
                var passer = verifyRookPasser(root, base, best.ranked().get(0), completed + 1,
                        budget, repetitionHistory);
                if (passer != null) {
                    best = new Result(List.of(passer.line()));
                    completed = passer.depth();
                }
            }
        }
        if (adaptive != null && budget.remaining >= 60_000 && completed >= MatchAiPolicy.BASE_PLIES + 3) {
            var incumbent = best.ranked().get(0);
            var position = root.position();
            if (position.pieceAt(incumbent.move().from()).kind() == Kind.ROOK) {
                var activity = RookBishopActivity.candidate(position, position.legalMoves(), incumbent.move());
                int depth = MatchAiPolicy.BASE_PLIES + 3;
                var verified = verifyRookBishopActivity(root, incumbent, activity, depth, budget);
                if (verified != null) return new SearchReport(new Result(List.of(verified)), depth, policy.extraNodes() - budget.remaining);
                var exchange = DefendedRookExchange.candidate(position, position.legalMoves(), incumbent.move());
                if (exchange != null) {
                    int exchangeDepth = depth + 1;
                    var simplified = verifyRookActivity(root, incumbent, exchange.advance(), exchangeDepth, budget, exchange);
                    if (simplified != null) return new SearchReport(new Result(List.of(simplified)), exchangeDepth, policy.extraNodes() - budget.remaining);
                }
            }
        }
        return new SearchReport(best, completed, policy.extraNodes() - budget.remaining);
    }

    private static Variation verifyRookBishopActivity(RootSearch root, Variation incumbent, Move challenger,
                                                       int depth, RookSearchBudget ordinary) {
        return verifyRookActivity(root, incumbent, challenger, depth, ordinary, null);
    }

    private static Variation verifyRookActivity(RootSearch root, Variation incumbent, Move challenger, int depth,
                                                RookSearchBudget ordinary, DefendedRookExchange.Offer exchange) {
        int available = 60_000;
        if (challenger == null || ordinary.remaining < available || incumbent.ending() != Ending.HORIZON
                || root.repetitionOffers().contains(challenger)) return null;
        var ordering = new SearchBudget(available, 0);
        ordering.checkOrderBonus = MatchAiPolicy.CURRENT.hardOrdering.checkBonus();
        int cache = MatchAiPolicy.CURRENT.hardTranspositions.entryLimit(available);
        var proof = tacticalVerification(ordering, available, cache, 3);
        proof.repetitions = ordinary.repetitions;
        int balance = material(root.position());
        try {
            var alternative = root.lineWindow(challenger, depth, -LIMIT, LIMIT, proof, balance);
            var original = root.lineWindow(incumbent.move(), depth, -LIMIT, LIMIT, proof, balance);
            if (alternative.exact() && original.exact() && alternative.ending() == Ending.HORIZON
                    && original.ending() == Ending.HORIZON
                    && (exchange == null ? alternative.score() > original.score() : verifiesExchange(alternative, original, exchange))) {
                return nominalVariation(root, alternative, depth, balance);
            }
            return null;
        } catch (BudgetExhausted exhausted) {
            return null;
        } finally {
            ordinary.remaining -= available - proof.remaining;
        }
    }

    private static boolean verifiesExchange(Line alternative, Line incumbent, DefendedRookExchange.Offer offer) {
        int pawn = POLICY.values[Kind.PAWN.ordinal()];
        // The small score allowance is reserved for a line that actually reaches the bishop blockade.
        return alternative.score() >= 3 * pawn / 4 && alternative.score() >= incumbent.score() - pawn / 3
                && offer.reachesBlockade(alternative.moves());
    }

    private static Variation verifyFlankCounterplay(RootSearch root, Variation incumbent, Move candidate, Move alternative, int depth,
                                                      int margin, RookSearchBudget budget, boolean allowPawnExchange) {
        var comparison = alternative != null && !candidate.equals(alternative) ? alternative : incumbent.move();
        if (comparison.equals(candidate) || incumbent.ending() != Ending.HORIZON
                || root.repetitionOffers().contains(candidate)) return null;
        int available = allowPawnExchange ? 50_000 : 60_000;
        if (budget.remaining < available) return null;
        var ordering = new SearchBudget(available, 0);
        ordering.checkOrderBonus = MatchAiPolicy.CURRENT.hardOrdering.checkBonus();
        var proof = tacticalVerification(ordering, available, MatchAiPolicy.CURRENT.hardTranspositions.entryLimit(available), 3);
        proof.repetitions = budget.repetitions;
        int balance = material(root.position());
        int pawn = POLICY.values[Kind.PAWN.ordinal()];
        try {
            var plan = root.lineWindow(candidate, depth, -LIMIT, LIMIT, proof, balance);
            if (!plan.exact() || plan.ending() != Ending.HORIZON || plan.score() < pawn) return null;
            // The lever offers a pawn while the competing capture can take one immediately.
            boolean pawnExchange = allowPawnExchange && PawnRace.opensOutsideFile(root.position(), candidate)
                    && root.position().pieceAt(comparison.to()) != null
                    && root.position().pieceAt(comparison.to()).kind() == Kind.PAWN;
            int ceiling = plan.score() + (pawnExchange ? 2 * pawn : margin);
            var previous = root.lineWindow(comparison, depth, ceiling, ceiling + 1, proof, balance);
            if (previous.ending() != Ending.HORIZON || previous.score() > ceiling) return null;
            return plan.moves().size() > depth ? nominalVariation(root, plan, depth, balance)
                    : new Variation(plan.moves(), plan.score(), plan.balance() - balance, plan.ending());
        } catch (BudgetExhausted exhausted) {
            return null;
        } finally {
            budget.remaining -= available - proof.remaining;
        }
    }

    private static RookVerification verifyRookPasser(RootSearch root, Result initial, Variation incumbent, int depth,
                                               RookSearchBudget ordinary, List<ChessPosition> history) {
        int pawn = POLICY.values[Kind.PAWN.ordinal()];
        int available = Math.min(60_000, ordinary.remaining);
        var position = root.position();
        if (available < 30_000 || incumbent.ending() != Ending.HORIZON || incumbent.score() > pawn / 2
                || position.isCheck()) return null;
        long blockers = blockedPasserRooks(position);
        if (blockers == 0) return null;

        var narrowChecks = new ArrayList<Move>();
        var pressureChecks = new ArrayList<Move>();
        for (var line : initial.ranked()) {
            var move = line.move();
            if (move.equals(incumbent.move()) || root.repetitionOffers().contains(move)
                    || position.pieceAt(move.from()).kind() != Kind.ROOK) continue;
            var next = position.playGenerated(move);
            if (!next.isCheck()) continue;
            int square = move.to();
            boolean besideBlocker = square % 8 > 0 && (blockers & 1L << (square - 1)) != 0
                    || square % 8 < 7 && (blockers & 1L << (square + 1)) != 0;
            if (besideBlocker) pressureChecks.add(move);
            else if (next.legalMoves().size() <= 3) narrowChecks.add(move);
        }
        boolean pressuresBlocker = !pressureChecks.isEmpty();
        var candidates = pressuresBlocker ? pressureChecks : narrowChecks;
        if (candidates.size() != 1 || !pressuresBlocker && incumbent.score() > 0) return null;
        var check = candidates.get(0);
        int horizon = pressuresBlocker ? depth - 1 : depth;
        int tacticalPlies = pressuresBlocker ? 1 : 2;
        int minimumScore = pressuresBlocker ? pawn / 2 : pawn;

        int cacheLimit = MatchAiPolicy.CURRENT.hardTranspositions.entryLimit(available);
        var proof = new SearchBudget(available, tacticalPlies, cacheLimit);
        proof.principalVariationSearch = true;
        proof.checkOrderBonus = MatchAiPolicy.CURRENT.hardOrdering.checkBonus();
        proof.quietMoveOrdering = new QuietMoveOrdering();
        proof.reuseFrontierWork();
        proof.repetitions = new RookSearchBudget.RookRepetitionContext(history, position);
        int balance = material(position);
        try {
            var proposed = root.lineWindow(check, horizon, -LIMIT, LIMIT, proof, balance);
            if (!proposed.exact() || proposed.ending() != Ending.HORIZON || proposed.score() < minimumScore) return null;
            int ceiling = Math.min(pawn / 2, proposed.score() - pawn);
            var old = root.lineWindow(incumbent.move(), horizon, ceiling, ceiling + 1, proof, balance);
            if (old.ending() != Ending.HORIZON || old.score() > ceiling) return null;
            var line = proposed.moves().size() > horizon ? nominalVariation(root, proposed, horizon, balance)
                    : new Variation(proposed.moves(), proposed.score(), proposed.balance() - balance, proposed.ending());
            return new RookVerification(line, horizon);
        } catch (BudgetExhausted exhausted) {
            return null;
        } finally {
            ordinary.remaining -= available - proof.remaining;
        }
    }

    private static long blockedPasserRooks(ChessPosition position) {
        long blockers = 0;
        Side side = position.turn();
        int promotionRank = side == Side.WHITE ? 7 : 0;
        int direction = side == Side.WHITE ? 1 : -1;
        for (int distance = 1; distance <= 2; distance++) {
            int rank = promotionRank - direction * distance;
            for (int file = 0; file < 8; file++) {
                var piece = position.pieceAt(8 * rank + file);
                if (piece == null || piece.side() != side || piece.kind() != Kind.PAWN) continue;
                var blocker = position.pieceAt(8 * (rank + direction) + file);
                if (blocker == null || blocker.side() == side || blocker.kind() != Kind.ROOK) continue;
                boolean passed = true;
                for (int ahead = rank + direction; ahead >= 0 && ahead < 8 && passed; ahead += direction) {
                    for (int adjacent = Math.max(0, file - 1); adjacent <= Math.min(7, file + 1); adjacent++) {
                        var other = position.pieceAt(8 * ahead + adjacent);
                        if (other != null && other.side() != side && other.kind() == Kind.PAWN) passed = false;
                    }
                }
                if (passed) blockers |= 1L << (8 * (rank + direction) + file);
            }
        }
        return blockers;
    }

    private static boolean rookForcingMove(ChessPosition position, Move move) {
        var after = position.playGenerated(move);
        if (after.isCheck() && after.legalMoves().size() <= 3) return true;
        int promotionRank = position.turn() == Side.WHITE ? 7 : 0;
        return position.pieceAt(move.from()).kind() == Kind.PAWN && Math.abs(move.to() / 8 - promotionRank) <= 1;
    }

    private record RookVerification(Variation line, int depth) { }

    private static RookVerification readmitRookVerification(RootSearch root, Result initial, Result completed,
                                             int depth, RookSearchBudget budget) {
        var retained = completed.ranked().stream().map(Variation::move).collect(Collectors.toSet());
        var candidates = initial.ranked().stream().map(Variation::move).filter(move -> !retained.contains(move))
                .collect(Collectors.toCollection(ArrayList::new));
        orderCheckingRootMovesFirst(root.position(), candidates);
        int balance = material(root.position());
        for (int proofDepth = MatchAiPolicy.BASE_PLIES + 2; proofDepth <= depth; proofDepth += 2) {
            int threshold = MATE - proofDepth;
            for (Move candidate : candidates) {
                try {
                    // A narrow mate threshold only nominates a root; its bound is never published as an exact score.
                    var probe = root.lineRook(candidate, proofDepth, threshold - 1, LIMIT, budget, balance);
                    if (probe.score() < threshold || probe.ending() != Ending.CHECKMATE) continue;
                    var exact = root.lineRook(candidate, proofDepth, -LIMIT, LIMIT, budget, balance);
                    if (exact.score() >= threshold && exact.ending() == Ending.CHECKMATE)
                        return new RookVerification(new Variation(exact.moves(), exact.score(), exact.balance() - balance, exact.ending()), proofDepth);
                } catch (BudgetExhausted exhausted) {
                    return null;
                }
            }
        }
        return null;
    }

    private static boolean rookEndgame(ChessPosition position) {
        int whiteRooks = 0;
        int blackRooks = 0;
        int minors = 0;
        for (int square = 0; square < 64; square++) {
            var piece = position.pieceAt(square);
            if (piece == null) continue;
            switch (piece.kind()) {
                case PAWN, KING -> { }
                case ROOK -> { if (piece.side() == ChessPosition.Side.WHITE) whiteRooks++; else blackRooks++; }
                case KNIGHT, BISHOP -> { if (++minors > 1) return false; }
                case QUEEN -> { return false; }
            }
        }
        return whiteRooks > 0 && blackRooks > 0;
    }

    private static Result deepenRookEndgame(RootSearch root, List<Move> moves, int plies, RookSearchBudget budget,
                                            int gap, Map<Move, Integer> previousScores) {
        var best = new ArrayList<Variation>();
        int top = -LIMIT;
        int startingBalance = material(root.position());
        for (int index = 0; index < moves.size(); index++) {
            Move move = moves.get(index);
            int cutoff = top - gap;
            int previous = previousScores.getOrDefault(move, -LIMIT);
            int alpha = index == 0 ? -LIMIT : cutoff;
            int beta = index == 0 ? LIMIT : top + 1;
            if (index == 0 && previous > -LIMIT) {
                int window = POLICY.values[Kind.PAWN.ordinal()] * 2;
                alpha = Math.max(-LIMIT, previous - window);
                beta = Math.min(LIMIT, previous + window);
            }
            var line = root.lineRook(move, plies, alpha, beta, budget, startingBalance);
            int score = line.score();
            if (index == 0 && previous > -LIMIT && (score <= alpha || score >= beta)) {
                line = root.lineRook(move, plies, -LIMIT, LIMIT, budget, startingBalance);
                score = line.score();
            } else if (index > 0 && score >= top + 1) {
                line = root.lineRook(move, plies, top, LIMIT, budget, startingBalance);
                score = line.score();
            }
            if (score < cutoff) continue;
            top = Math.max(top, score);
            best.add(new Variation(line.moves(), score, line.balance() - startingBalance, line.ending()));
        }
        int floor = top - gap;
        best.removeIf(line -> line.score() < floor);
        best.sort(RANK);
        return new Result(best);
    }

    private static Map<Move, Integer> boundedShallowScores(ChessPosition position, Result shallow) {
        int pawn = POLICY.values[Kind.PAWN.ordinal()];
        var scores = new HashMap<Move, Integer>();
        for (var line : shallow.ranked()) {
            if (line.ending() != Ending.HORIZON) continue;
            int gain = line.materialChange();
            // A quiet move gets less credit for a large gain several moves later than a forcing capture.
            int credit = Math.min(gain, pawn);
            if (gain > pawn && captureOrder(position, line.move()) == 0) credit = Math.max(0, 2 * pawn - gain);
            int adjusted = line.score() - gain + credit;
            scores.put(line.move(), Math.max(-2 * pawn, Math.min(2 * pawn, adjusted)));
        }
        return scores;
    }

    private static Result deepen(RootSearch root, List<Move> moves, int plies, SearchBudget budget, int gap,
                                 Map<Move, Integer> shallowScores) {
        return deepen(root, moves, plies, budget, gap, shallowScores, null);
    }

    private static Result deepen(RootSearch root, List<Move> moves, int plies, SearchBudget budget, int gap,
                                 Map<Move, Integer> shallowScores, Map<Move, Line> evidence) {
        var best = new ArrayList<Variation>();
        int top = -LIMIT;
        int startingBalance = material(root.position());
        for (Move move : moves) {
            int cutoff = top - gap;
            int offset = root.repetitionOffers().contains(move) ? 0 : shallowScores.getOrDefault(move, 0);
            // Allow for the bonus before pruning and keep the boundary inclusive. Endings use the unadjusted score.
            int beta = Math.min(LIMIT, 1 - cutoff + Math.max(0, offset));
            Line line;
            budget.verifyCheckingQueen = budget.principalVariationSearch && checkingPawnOffer(root.position(), move);
            try {
                if (best.isEmpty() && budget.rootPrediction != null) {
                    int window = QueenReplyPolicy.CURRENT.aspirationWindowCp();
                    int alpha = Math.max(-LIMIT, budget.rootPrediction - window);
                    int upper = Math.min(LIMIT, budget.rootPrediction + window);
                    line = root.lineWindow(move, plies, alpha, upper, budget, startingBalance);
                    if (!line.exact() || line.score() <= alpha || line.score() >= upper) {
                        line = root.line(move, plies, beta, budget, Objective.POSITION, startingBalance);
                    }
                } else {
                    line = root.line(move, plies, beta, budget, Objective.POSITION, startingBalance);
                }
            } finally {
                budget.verifyCheckingQueen = false;
            }
            if (evidence != null) evidence.put(move, line);
            if (best.isEmpty() && budget.interruptedCheckScore != null && line.exact() && line.ending() == Ending.HORIZON) {
                int pawn = POLICY.values[Kind.PAWN.ordinal()];
                if (line.score() <= -pawn && budget.interruptedCheckScore - line.score() >= pawn) {
                    budget.reserve = Math.min(55_000, budget.remaining / 2);
                }
                budget.interruptedCheckScore = null;
            }
            int score = line.ending() == Ending.HORIZON ? line.score() + offset : line.score();
            if (score < cutoff) continue;
            top = Math.max(top, score);
            best.add(new Variation(line.moves(), score, line.balance() - startingBalance, line.ending()));
        }
        int floor = top - gap;
        best.removeIf(line -> line.score() < floor);
        best.sort(RANK);
        return new Result(best);
    }

    private static Result analyze(ChessPosition position, int plies, List<Move> moves, Objective objective) {
        return analyze(new RootSearch(position, Set.of()), plies, moves, objective);
    }

    private static Result analyze(RootSearch root, int plies, List<Move> moves, Objective objective) {
        int startingBalance = material(root.position());
        var ranked = new ArrayList<Variation>(moves.size());
        for (Move move : moves) {
            checkInterrupted();
            // A fresh window gives every root move an exact score at this horizon, including ties.
            var reply = root.line(move, plies, LIMIT, null, objective, startingBalance);
            ranked.add(new Variation(reply.moves(), reply.score(), reply.balance() - startingBalance, reply.ending()));
        }
        ranked.sort(RANK);
        return new Result(ranked);
    }

    private record RootSearch(ChessPosition position, Set<Move> repetitionOffers) {
        Line lineWindow(Move move, int plies, int alpha, int beta, SearchBudget budget, int startingBalance) {
            if (repetitionOffers.contains(move)) return new Line(0, startingBalance, List.of(move), Ending.HORIZON);
            return search(position.playGenerated(move), plies - 1, 1, -beta, -alpha, budget, Objective.POSITION).prepend(move);
        }

        Line line(Move move, int plies, int beta, SearchBudget budget, Objective objective, int startingBalance) {
            // Discount the projected score when a repeat invites a draw. The game still decides its own result.
            if (repetitionOffers.contains(move)) return new Line(0, startingBalance, List.of(move), Ending.HORIZON);
            return search(position.playGenerated(move), plies - 1, 1, -LIMIT, beta, budget, objective).prepend(move);
        }

        Line lineRook(Move move, int plies, int alpha, int beta, RookSearchBudget budget, int startingBalance) {
            if (repetitionOffers.contains(move)) return new Line(0, startingBalance, List.of(move), Ending.HORIZON);
            var child = position.playGenerated(move);
            budget.repetitions.push(child);
            try {
                return searchRook(child, plies - 1, 1, -beta, -alpha, budget).prepend(move);
            } finally {
                budget.repetitions.pop(child);
            }
        }
    }

    private static Line search(ChessPosition position, int left, int distance, int alpha, int beta, SearchBudget budget, Objective objective) {
        if (budget == null || budget.repetitions == null) {
            return searchPosition(position, left, distance, alpha, beta, budget, objective);
        }
        var repetitions = budget.repetitions;
        repetitions.push(position);
        try {
            if (repetitions.count(position) >= 3) {
                budget.visit();
                return new Line(0, material(position), List.of(), Ending.HORIZON);
            }
            return searchPosition(position, left, distance, alpha, beta, budget, objective);
        } finally {
            repetitions.pop(position);
        }
    }

    private static Line searchPosition(ChessPosition position, int left, int distance, int alpha, int beta,
                                       SearchBudget budget, Objective objective) {
        if (budget != null) budget.visit();
        var key = budget == null ? null : budget.key(position, left, distance, objective, -1);
        if (key != null) {
            var cached = budget.transpositions.get(key);
            var bound = budget.reuseFrontierWork ? budget.bounds.get(key) : null;
            boolean boundedCutoff = bound != null && bound.cuts(alpha, beta);
            if (budget.adaptive != null) budget.adaptive.lookup(cached != null || boundedCutoff);
            if (cached != null) return cached;
            if (boundedCutoff) return bound.line().withExact(false);
        }
        if (left == 0) {
            Line result = budget != null && budget.verifyCheckingQueen && kingCanCaptureCheckingQueen(position)
                    ? confirmCheckingQueenLeaf(position, distance, alpha, beta, budget)
                    : budget == null || budget.tacticalExtension == 0
                            ? frontierLeaf(position, distance, position.hasLegalMove(), objective, budget)
                    : settle(position, budget.tacticalExtension, distance, alpha, beta, budget);
            if (key != null && result.exact()) budget.remember(key, result);
            return result;
        }
        var moves = position.legalMoves();
        if (moves.isEmpty()) {
            Line result = leaf(position, distance, false, objective);
            if (key != null) budget.remember(key, result);
            return result;
        }
        Map<Move, Boolean> checks = Map.of();
        if (objective == Objective.POSITION) {
            moves = new ArrayList<>(moves);
            if (budget != null && budget.checkOrderBonus > 0) {
                var priorReply = budget.preferredReply(position, left, distance);
                var order = new HashMap<Move, Integer>();
                var detected = new HashMap<Move, Boolean>();
                for (Move move : moves) {
                    boolean givesCheck = position.playGenerated(move).isCheck();
                    detected.put(move, givesCheck);
                    int score = moveOrder(position, move) + (move.equals(priorReply) ? 1_000_000 : 0)
                            + (givesCheck ? budget.checkOrderBonus : 0)
                            + (givesCheck ? 0 : budget.quietMoveOrdering.bonus(position, move, false));
                    order.put(move, score);
                }
                moves.sort(Comparator.comparingInt(order::get).reversed());
                checks = detected;
            } else {
                moves.sort(Comparator.comparingInt((Move move) -> moveOrder(position, move)).reversed());
            }
        }

        int initialAlpha = alpha;
        Line best = null;
        boolean cutoff = false;
        int childDepth = left - 1;
        // Compare both root choices with the same extension when a check has only one answer.
        if (budget != null && budget.extendOnlyEvasion && distance + left < MatchAiPolicy.MAX_PLIES + 2
                && moves.size() == 1 && position.isCheck()) childDepth = left;
        for (Move move : moves) {
            var next = position.playGenerated(move);
            // A legal recapture can change the value of an exchange at the nominal horizon.
            int recaptureSquare = childDepth == 0 && budget != null && budget.verifyFilePinRecapture
                    ? frontierRecaptureSquare(position, move, next, left + distance, budget.verifyAdvancedPawnExchange) : -1;
            Line child;
            // A secondary move first proves whether it can improve alpha. An in-window
            // improvement is searched again at full width before it supplies the PV.
            if (budget != null && budget.principalVariationSearch && best != null && beta - alpha > 1) {
                child = searchChild(next, childDepth, distance + 1, -alpha - 1, -alpha, budget, objective, recaptureSquare);
                int probe = -child.score();
                if (probe > alpha && probe < beta) {
                    child = searchChild(next, childDepth, distance + 1, -beta, -alpha, budget, objective, recaptureSquare);
                }
            } else {
                child = searchChild(next, childDepth, distance + 1, -beta, -alpha, budget, objective, recaptureSquare);
            }
            int score = -child.score();
            if (best == null || score > best.score()) best = child.prepend(move);
            alpha = Math.max(alpha, score);
            if (alpha >= beta) {
                if (budget != null && budget.checkOrderBonus > 0 && !checks.getOrDefault(move, false)
                        && captureOrder(position, move) == 0) {
                    budget.quietMoveOrdering.recordCutoff(position, move, left, false);
                }
                cutoff = true;
                break;
            }
        }
        // Bounds from discarded children do not invalidate an improving value inside this node's window.
        Line result = best.withExact(!cutoff && best.score() > initialAlpha);
        if (budget != null && budget.principalVariationSearch && left >= 2 && !result.moves().isEmpty()) {
            budget.prefer(position.searchKey(), result.moves().get(0));
        }
        if (key != null) {
            if (result.exact()) budget.remember(key, result);
            else if (budget.reuseFrontierWork) budget.rememberBound(key, result, initialAlpha, beta);
        }
        return result;
    }

    private static Line searchChild(ChessPosition position, int left, int distance, int alpha, int beta,
                                    SearchBudget budget, Objective objective, int recaptureSquare) {
        if (recaptureSquare < 0) return search(position, left, distance, alpha, beta, budget, objective);

        // A cached recapture still spends its visit. The capture square distinguishes it from the ordinary leaf.
        budget.visit();
        var key = budget.key(position, 0, distance, objective, recaptureSquare);
        var cached = key == null ? null : budget.transpositions.get(key);
        if (cached != null) return cached;

        var result = settle(position, 0, distance, -LIMIT, LIMIT, budget, recaptureSquare, 1);
        if (!result.moves().isEmpty()) {
            // The extra reply affects the score while the returned PV keeps its nominal horizon.
            int ordinaryLimit = MATE - 65;
            int score = Math.max(-ordinaryLimit, Math.min(ordinaryLimit, result.score()));
            result = new Line(score, material(position), List.of(), Ending.HORIZON, result.exact());
        }
        if (key != null && result.exact()) budget.remember(key, result);
        return result;
    }

    private static int frontierRecaptureSquare(ChessPosition before, Move capture, ChessPosition after,
                                               int horizon, boolean verifyAdvancedPawnExchange) {
        int pinnedExchange = filePinRecaptureSquare(before, capture, after);
        if (pinnedExchange >= 0 || !verifyAdvancedPawnExchange || horizon != 5) return pinnedExchange;
        return advancedPawnExchangeRecaptureSquare(before, capture, after);
    }

    public static int advancedPawnExchangeRecaptureSquare(ChessPosition before, Move capture, ChessPosition after) {
        var victim = before.pieceAt(capture.to());
        if (victim == null || after.isCheck()) return -1;

        var attacker = before.pieceAt(capture.from()).kind();
        boolean promotionSquare = victim.kind() == Kind.PAWN && attacker != Kind.PAWN
                && capture.to() / 8 == (victim.side() == Side.WHITE ? 6 : 1);
        boolean minorExchange = isMinor(victim.kind()) && isMinor(attacker);
        if (!promotionSquare && !minorExchange) return -1;

        for (Move reply : after.legalCapturesAndPromotions()) {
            if (reply.to() != capture.to()) continue;
            Kind kind = after.pieceAt(reply.from()).kind();
            if ((promotionSquare && (kind == Kind.QUEEN || kind == Kind.ROOK))
                    || (minorExchange && kind == Kind.PAWN)) return capture.to();
        }
        return -1;
    }

    public static boolean hasContestedAdvancedPawn(ChessPosition board, List<Move> roots) {
        Side opponent = board.turn().other();
        int sixthRank = opponent == Side.WHITE ? 5 : 2;
        long pawnCaptures = 0;
        long queenCaptures = 0;
        for (Move root : roots) {
            if (root.to() / 8 != sixthRank) continue;
            var target = board.pieceAt(root.to());
            if (target == null || target.side() != opponent || target.kind() != Kind.PAWN) continue;
            var attacker = board.pieceAt(root.from()).kind();
            if (attacker == Kind.PAWN) pawnCaptures |= 1L << root.to();
            if (attacker == Kind.QUEEN) queenCaptures |= 1L << root.to();
        }
        return (pawnCaptures & queenCaptures) != 0;
    }

    private static boolean isMinor(Kind kind) {
        return kind == Kind.KNIGHT || kind == Kind.BISHOP;
    }

    public static int filePinRecaptureSquare(ChessPosition before, Move capture, ChessPosition after) {
        return before.pieceAt(capture.to()) != null && !after.isCheck()
                && hasFilePinnedKnight(after, before.turn()) ? capture.to() : -1;
    }

    private static SearchReport verifyPinnedKnightKingEscape(RootSearch root, List<Move> moves, SearchReport ordinary,
                                                               MatchAiPolicy.Search policy, List<ChessPosition> history) {
        var position = root.position();
        int remaining = policy.extraNodes() - ordinary.extraNodes();
        if (remaining < 30_000 || position.isCheck() || ordinary.pawnProof() != null || ordinary.result().best().size() != 1) return ordinary;
        var leader = ordinary.result().best().get(0);
        if (leader.ending() != Ending.HORIZON || position.pieceAt(leader.move().from()).kind() != Kind.PAWN
                || position.pieceAt(leader.move().to()) != null) return ordinary;
        var exit = kingEscapeBesideSupportingRook(position, moves);
        if (exit == null || root.repetitionOffers().contains(exit)) return ordinary;

        return verifyEscape(root, ordinary, exit, history, MatchAiPolicy.BASE_PLIES + 2, 3, Math.min(48_000, remaining));
    }

    private static SearchReport verifyKnightRetreatAheadOfQueenExchange(RootSearch root, List<Move> moves, SearchReport ordinary,
                                                                      MatchAiPolicy.Search policy, List<ChessPosition> history) {
        var position = root.position();
        int remaining = policy.extraNodes() - ordinary.extraNodes();
        if (remaining < 30_000 || position.isCheck() || ordinary.pawnProof() != null || ordinary.result().best().size() != 1) return ordinary;
        var leader = ordinary.result().best().get(0);
        if (leader.ending() != Ending.HORIZON) return ordinary;
        var retreat = guardedRetreatForPinnedKnight(position, moves, leader.move());
        if (retreat == null || root.repetitionOffers().contains(retreat)) return ordinary;

        return verifyEscape(root, ordinary, retreat, history, MatchAiPolicy.BASE_PLIES + 3, 2, Math.min(40_000, remaining));
    }

    private static Move guardedRetreatForPinnedKnight(ChessPosition position, List<Move> moves, Move capture) {
        var piece = position.pieceAt(capture.from());
        var victim = position.pieceAt(capture.to());
        if (piece.kind() != Kind.KNIGHT || victim == null || victim.kind() != Kind.PAWN) return null;
        Side side = piece.side();
        int backRank = side == Side.WHITE ? 0 : 7;
        int forward = side == Side.WHITE ? 8 : -8;
        int queen = capture.from() - forward;
        if (queen < 0 || queen >= 64 || queen / 8 != backRank) return null;
        int pinner = capture.from() + forward;
        var ownQueen = position.pieceAt(queen);
        var enemyQueen = position.pieceAt(pinner);
        if (ownQueen == null || ownQueen.kind() != Kind.QUEEN || ownQueen.side() != side
                || enemyQueen == null || enemyQueen.kind() != Kind.QUEEN || enemyQueen.side() == side
                || !position.playGenerated(capture).attacksFrom(pinner, capture.to())) return null;

        // A rook can complete the queen exchange while the retreat keeps the knight defended.
        boolean recapture = false;
        for (int file = 0; file < 8; file++) {
            int square = backRank * 8 + file;
            var rook = position.pieceAt(square);
            if (rook != null && rook.kind() == Kind.ROOK && rook.side() == side && position.attacksFrom(square, queen)) {
                recapture = true;
                break;
            }
        }
        if (!recapture) return null;

        Move retreat = null;
        for (Move move : moves) {
            if (move.from() != capture.from() || move.to() / 8 != backRank || position.pieceAt(move.to()) != null) continue;
            var after = position.playGenerated(move);
            if (!after.attacksFrom(queen, move.to()) || after.attacksFrom(pinner, move.to())) continue;
            if (retreat != null) return null;
            retreat = move;
        }
        return retreat;
    }

    private static SearchReport verifyEscape(RootSearch root, SearchReport ordinary, Move exit, List<ChessPosition> history,
                                              int depth, int extension, int available) {
        var position = root.position();
        var leader = ordinary.result().best().get(0);
        var ordering = new SearchBudget(available, 0);
        ordering.checkOrderBonus = MatchAiPolicy.CURRENT.hardOrdering.checkBonus();
        var proof = tacticalVerification(ordering, available, MatchAiPolicy.CURRENT.hardTranspositions.entryLimit(available), extension);
        proof.repetitions = new RookSearchBudget.RookRepetitionContext(history, position);
        int balance = material(position);
        int pawn = POLICY.values[Kind.PAWN.ordinal()];
        try {
            var unpinned = root.lineWindow(exit, depth, -LIMIT, LIMIT, proof, balance);
            if (unpinned.exact() && unpinned.ending() == Ending.HORIZON && unpinned.score() >= pawn) {
                int ceiling = unpinned.score() - pawn / 2;
                var previous = root.lineWindow(leader.move(), depth, ceiling, ceiling + 1, proof, balance);
                if (previous.ending() == Ending.HORIZON && previous.score() <= ceiling) {
                    var move = unpinned.moves().size() > depth ? nominalVariation(root, unpinned, depth, balance)
                            : new Variation(unpinned.moves(), unpinned.score(), unpinned.balance() - balance, unpinned.ending());
                    return new SearchReport(new Result(List.of(move)), depth,
                            ordinary.extraNodes() + available - proof.remaining);
                }
            }
        } catch (BudgetExhausted exhausted) {
            // An unfinished comparison keeps the last completed decision.
        }
        return new SearchReport(ordinary.result(), ordinary.depth(), ordinary.extraNodes() + available - proof.remaining,
                ordinary.horizonLeaders(), ordinary.scoreCredits(), ordinary.excludedRoots(), ordinary.nonEquivalentRoots(), ordinary.pawnProof());
    }

    private static Move kingEscapeBesideSupportingRook(ChessPosition position, List<Move> moves) {
        Side side = position.turn();
        int king = position.kingSquare(side);
        if (king / 8 != (side == Side.WHITE ? 0 : 7)) return null;
        int forward = side == Side.WHITE ? 8 : -8;
        int knight = filePinnedKnight(position, side);
        if (knight != king + forward) return null;

        Move exit = null;
        for (Move move : moves) {
            if (move.from() != king || move.to() / 8 != king / 8 || position.pieceAt(move.to()) != null) continue;
            int rookSquare = move.to() + forward;
            var rook = position.pieceAt(rookSquare);
            if (rook == null || rook.side() != side || rook.kind() != Kind.ROOK
                    || !position.attacksFrom(rookSquare, knight) || !backsOpposedPawn(position, rookSquare, side, forward)) continue;
            if (exit != null) return null;
            exit = move;
        }
        return exit;
    }

    private static boolean backsOpposedPawn(ChessPosition position, int rookSquare, Side side, int forward) {
        var backed = position.pieceAt(rookSquare + forward);
        if (backed == null || backed.side() != side || backed.kind() != Kind.PAWN) return false;
        var block = position.pieceAt(rookSquare + 2 * forward);
        return block != null && block.side() != side && block.kind() == Kind.PAWN;
    }

    private static Variation verifyPinnedKnightRookShelter(RootSearch root, List<Move> moves, Variation leader,
                                                            int depth, SearchBudget ordinary, int cache,
                                                            List<ChessPosition> history) {
        var position = root.position();
        var incumbent = leader.move();
        int available = Math.min(80_000, ordinary.remaining - ordinary.reserve);
        if (available < 45_000 || leader.ending() != Ending.HORIZON || position.isCheck()
                || position.pieceAt(incumbent.from()).kind() != Kind.PAWN || position.pieceAt(incumbent.to()) != null) return null;
        var candidate = rookShelterForPinnedKnight(position, moves);
        if (candidate == null || root.repetitionOffers().contains(candidate)) return null;

        var proof = tacticalVerification(ordinary, available, cache, 2);
        proof.repetitions = new RookSearchBudget.RookRepetitionContext(history, position);
        int balance = material(position);
        int pawn = POLICY.values[Kind.PAWN.ordinal()];
        try {
            var protectedLine = root.lineWindow(candidate, depth, -LIMIT, LIMIT, proof, balance);
            if (!protectedLine.exact() || protectedLine.ending() != Ending.HORIZON || protectedLine.score() < 0) return null;
            int ceiling = Math.min(-pawn / 4, protectedLine.score() - pawn / 2);
            var previous = root.lineWindow(incumbent, depth, ceiling, ceiling + 1, proof, balance);
            if (previous.ending() != Ending.HORIZON || previous.score() > ceiling) return null;
            return protectedLine.moves().size() > depth ? nominalVariation(root, protectedLine, depth, balance)
                    : new Variation(protectedLine.moves(), protectedLine.score(), protectedLine.balance() - balance, protectedLine.ending());
        } catch (BudgetExhausted exhausted) {
            return null;
        } finally {
            ordinary.remaining -= available - proof.remaining;
        }
    }

    private static Move rookShelterForPinnedKnight(ChessPosition position, List<Move> moves) {
        Side side = position.turn();
        int knight = filePinnedKnight(position, side);
        if (knight < 0) return null;
        int king = position.kingSquare(side);
        if (king / 8 != (side == Side.WHITE ? 0 : 7)) return null;
        int forward = side == Side.WHITE ? 8 : -8;
        Move shelter = null;
        for (Move move : moves) {
            var rook = position.pieceAt(move.from());
            if (rook.kind() != Kind.ROOK || move.from() / 8 != king / 8 || Math.abs(move.from() - king) != 1
                    || move.to() - move.from() != forward || position.pieceAt(move.to()) != null) continue;
            if (!backsOpposedPawn(position, move.to(), side, forward)) continue;
            if (!position.playGenerated(move).attacksFrom(move.to(), knight)) continue;
            if (shelter != null) return null;
            shelter = move;
        }
        return shelter;
    }

    private static boolean hasFilePinnedKnight(ChessPosition position, Side side) {
        return filePinnedKnight(position, side) >= 0;
    }

    private static int filePinnedKnight(ChessPosition position, Side side) {
        int king = position.kingSquare(side);
        for (int step = -8; step <= 8; step += 16) {
            var shield = nextFilePiece(position, king, step);
            if (shield < 0) continue;
            var knight = position.pieceAt(shield);
            if (knight.side() != side || knight.kind() != Kind.KNIGHT) continue;

            var behind = nextFilePiece(position, shield, step);
            if (behind < 0) continue;
            var slider = position.pieceAt(behind);
            if (slider.side() != side && (slider.kind() == Kind.ROOK || slider.kind() == Kind.QUEEN)) return shield;
        }
        return -1;
    }

    private static int nextFilePiece(ChessPosition position, int square, int step) {
        for (int next = square + step; next >= 0 && next < 64; next += step) {
            if (position.pieceAt(next) != null) return next;
        }
        return -1;
    }

    private static Line searchRook(ChessPosition position, int left, int distance, int alpha, int beta, RookSearchBudget budget) {
        budget.visit();
        var positionKey = position.searchKey();
        if (budget.repetitions.count(position) >= 3) {
            return new Line(0, material(position), Collections.emptyList(), Ending.HORIZON);
        }
        var key = new RookTranspositionKey(positionKey, left, budget.repetitions.path());
        var cached = budget.transpositions.get(key);
        if (budget.adaptive != null) budget.adaptive.lookup(cached != null);
        if (cached != null) return cached;
        if (left == 0) {
            Line result = leaf(position, distance, position.hasLegalMove(), Objective.POSITION);
            if (budget.flankRace && result.ending() == Ending.HORIZON) {
                int pressure = PawnRace.racingPressure(position, POLICY.values[Kind.PAWN.ordinal()]);
                result = new Line(result.score() + pressure, result.balance(), result.moves(), result.ending());
            }
            budget.remember(key, result);
            return result;
        }
        var moves = position.legalMoves();
        if (moves.isEmpty()) return leaf(position, distance, false, Objective.POSITION);
        moves = new ArrayList<>(moves);
        Move preferred = budget.preferredMoves.get(positionKey);
        moves.sort((first, second) -> {
            boolean preferredFirst = first.equals(preferred);
            boolean preferredSecond = second.equals(preferred);
            if (preferredFirst != preferredSecond) return preferredFirst ? -1 : 1;
            int firstOrder = moveOrder(position, first) + budget.orderingBonus(position, first, left);
            int secondOrder = moveOrder(position, second) + budget.orderingBonus(position, second, left);
            return Integer.compare(secondOrder, firstOrder);
        });
        int initialAlpha = alpha;
        Line best = null;
        boolean cutoff = false;
        for (Move move : moves) {
            var next = position.playGenerated(move);
            budget.repetitions.push(next);
            Line child;
            try {
                child = searchRook(next, left - 1, distance + 1, -beta, -alpha, budget);
            } finally {
                budget.repetitions.pop(next);
            }
            int score = -child.score();
            if (best == null || score > best.score()) best = child.prepend(move);
            alpha = Math.max(alpha, score);
            if (alpha >= beta) {
                cutoff = true;
                budget.recordCutoff(position, move, left);
                break;
            }
        }
        if (best != null && !best.moves().isEmpty()) {
            budget.preferredMoves.put(positionKey, best.moves().get(0));
            if (!cutoff && best.ending() == Ending.HORIZON && best.score() > initialAlpha && best.score() < beta) {
                budget.remember(key, best);
            }
        }
        return best;
    }

    private static boolean checkingPawnOffer(ChessPosition position, Move move) {
        var victim = MatchMaterial.victim(position, move);
        return victim != null && victim.kind() == Kind.PAWN && position.pieceAt(move.from()).kind() != Kind.PAWN
                && position.playGenerated(move).isCheck();
    }

    public static boolean kingCanCaptureCheckingQueen(ChessPosition position) {
        if (!position.isCheck()) return false;
        int king = position.kingSquare(position.turn());
        for (var move : position.legalMovesFrom(king)) {
            var victim = position.pieceAt(move.to());
            if (victim != null && victim.kind() == Kind.QUEEN) return true;
        }
        return false;
    }

    private static Line confirmCheckingQueenLeaf(ChessPosition position, int distance, int alpha, int beta, SearchBudget budget) {
        var reply = settle(position, 1, distance, alpha, beta, budget, -1, 0);
        // The extra evasion changes the leaf estimate. The ordinary PV still ends at its nominal depth.
        int ordinaryLimit = MATE - 65;
        int score = Math.max(-ordinaryLimit, Math.min(ordinaryLimit, reply.score()));
        return new Line(score, material(position), List.of(), Ending.HORIZON, reply.exact());
    }

    /** Continue tactical exchanges at the search boundary before scoring material. */
    private static Line settle(ChessPosition position, int left, int distance, int alpha, int beta, SearchBudget budget) {
        return settle(position, left, distance, alpha, beta, budget, -1,
                budget.recaptureExtension > 0 ? budget.recaptureExtension : -1);
    }

    private static Line settle(ChessPosition position, int left, int distance, int alpha, int beta, SearchBudget budget,
                               int lastCapture, int recapturesLeft) {
        if (left == 0 && recapturesLeft < 0) {
            // A queen capture is not a completed exchange while the opponent can legally recapture it.
            // Resolve this once within the existing verification budget, rather than rejecting the queen offer.
            recapturesLeft = budget.queenPieceRecaptureExtension > 0 && nonPawnCanRecaptureQueen(position, lastCapture)
                    ? budget.queenPieceRecaptureExtension
                    : budget.queenRecaptureExtension > 0 && pawnCanRecaptureQueen(position, lastCapture)
                            ? budget.queenRecaptureExtension : 0;
            if (recapturesLeft > 0) budget.queenRecaptures++;
        }
        boolean recapturing = left == 0 && lastCapture >= 0 && recapturesLeft > 0;
        if (left == 0 && !recapturing) {
            if (budget.verifyFrontierEvasions) return settleForcedCheck(position, distance, alpha, beta, budget, 2);
            return frontierLeaf(position, distance, position.hasLegalMove(), Objective.POSITION, budget);
        }
        int initialAlpha = alpha;
        boolean inCheck = position.isCheck();
        var moves = new ArrayList<Move>();
        Line best = null;
        if (inCheck) {
            moves.addAll(position.legalMoves());
            if (moves.isEmpty()) return leaf(position, distance, false, Objective.POSITION);
        } else {
            if (!position.hasLegalMove()) return leaf(position, distance, false, Objective.POSITION);
            best = frontierLeaf(position, distance, true, Objective.POSITION, budget);
            if (best.score() >= beta) return best.withExact(false);
            alpha = Math.max(alpha, best.score());
            moves.addAll(position.legalCapturesAndPromotions());
            if (recapturing) moves.removeIf(move -> move.to() != lastCapture || MatchMaterial.victim(position, move) == null);
            if (budget.verifyCheckingForks && left == budget.tacticalExtension) {
                for (Move move : position.legalMoves()) {
                    if (position.pieceAt(move.from()).kind() == Kind.QUEEN
                            && position.pieceAt(move.to()) == null && isCheckingFork(position.playGenerated(move), move.to())) {
                        moves.add(move);
                    }
                }
            }
        }
        moves.sort(Comparator.comparingInt((Move move) -> captureOrder(position, move)).reversed());
        boolean cutoff = false;
        for (Move move : moves) {
            budget.visit();
            var victim = MatchMaterial.victim(position, move);
            int target = recapturing || victim != null ? move.to() : -1;
            var next = position.playGenerated(move);
            var repetitions = budget.repetitions;
            if (repetitions != null) repetitions.push(next);
            Line child;
            try {
                child = repetitions != null && repetitions.count(next) >= 3
                        ? new Line(0, material(next), List.of(), Ending.HORIZON).prepend(move)
                        : settle(next, recapturing ? 0 : left - 1, distance + 1, -beta, -alpha, budget,
                                target, recapturing ? recapturesLeft - 1 : recapturesLeft).prepend(move);
            } finally {
                if (repetitions != null) repetitions.pop(next);
            }
            if (best == null || child.score() > best.score()) best = child;
            alpha = Math.max(alpha, child.score());
            if (alpha >= beta) {
                cutoff = true;
                break;
            }
        }
        return best.withExact(!cutoff && best.score() > initialAlpha);
    }

    private static Line settleForcedCheck(ChessPosition position, int distance, int alpha, int beta,
                                          SearchBudget budget, int remaining) {
        if (remaining == 0 || !position.isCheck()) {
            return frontierLeaf(position, distance, position.hasLegalMove(), Objective.POSITION, budget);
        }
        var evasions = new ArrayList<>(position.legalMoves());
        if (evasions.isEmpty()) return leaf(position, distance, false, Objective.POSITION);
        evasions.sort(Comparator.comparingInt((Move move) -> captureOrder(position, move)).reversed());
        int initialAlpha = alpha;
        Line best = null;
        for (Move evasion : evasions) {
            budget.visit();
            var next = position.playGenerated(evasion);
            var repetitions = budget.repetitions;
            if (repetitions != null) repetitions.push(next);
            Line child;
            try {
                child = repetitions != null && repetitions.count(next) >= 3
                        ? new Line(0, material(next), List.of(), Ending.HORIZON).prepend(evasion)
                        : settleForcedCheck(next, distance + 1, -beta, -alpha, budget, remaining - 1).prepend(evasion);
            } finally {
                if (repetitions != null) repetitions.pop(next);
            }
            if (best == null || child.score() > best.score()) best = child;
            alpha = Math.max(alpha, child.score());
            if (alpha >= beta) return best.withExact(false);
        }
        return best.withExact(best.score() > initialAlpha);
    }

    private static boolean isCheckingFork(ChessPosition afterQueenMove, int queen) {
        if (!afterQueenMove.isCheckedFrom(queen)) return false;
        for (int square = 0; square < 64; square++) {
            var target = afterQueenMove.pieceAt(square);
            if (target != null && target.side() == afterQueenMove.turn()
                    && (target.kind() == Kind.QUEEN || target.kind() == Kind.ROOK)
                    && afterQueenMove.attacksFrom(queen, square)) return true;
        }
        return false;
    }

    private static boolean pawnCanRecaptureQueen(ChessPosition position, int square) {
        if (square < 0) return false;
        var victim = position.pieceAt(square);
        return victim != null && victim.kind() == Kind.QUEEN && victim.side() != position.turn()
                && position.legalCapturesAndPromotions().stream().anyMatch(move -> move.to() == square
                        && position.pieceAt(move.from()).kind() == Kind.PAWN);
    }

    private static boolean nonPawnCanRecaptureQueen(ChessPosition position, int square) {
        if (square < 0) return false;
        var victim = position.pieceAt(square);
        return victim != null && victim.kind() == Kind.QUEEN && victim.side() != position.turn()
                && position.legalCapturesAndPromotions().stream().anyMatch(move -> move.to() == square
                        && position.pieceAt(move.from()).kind() != Kind.PAWN);
    }

    public static int captureOrder(ChessPosition position, Move move) {
        var victim = position.pieceAt(move.to());
        var attacker = position.pieceAt(move.from());
        int capture = victim == null ? (attacker.kind() == Kind.PAWN && move.from() % 8 != move.to() % 8 ? 100 : 0)
                : POLICY.values[victim.kind().ordinal()];
        return (capture == 0 ? 0 : 1_000 + 10 * capture - POLICY.values[attacker.kind().ordinal()])
                + (move.promotion() == null ? 0 : 10_000 + POLICY.values[move.promotion().ordinal()]);
    }

    private static int moveOrder(ChessPosition position, Move move) {
        return captureOrder(position, move) + ChessMatch.activity(position, move);
    }

    private record SearchTranspositionKey(ChessPosition.SearchKey position, int left, int distance, Objective objective,
                                         int tacticalExtension, int recaptureExtension, int queenRecaptureExtension,
                                         int queenPieceRecaptureExtension, boolean verifyCheckingQueen, int recaptureSquare, RookSearchPath path) { }

    private record RookSearchPath(RookSearchPath previous, ChessPosition.SearchKey position) { }

    private record RookTranspositionKey(ChessPosition.SearchKey position, int plies, RookSearchPath path) { }

    private static final class RookSearchBudget {
        private final int allocated;
        private HardAdaptivePolicy.Budget adaptive;
        private int remaining;
        private final int transpositionLimit;
        private final Map<RookTranspositionKey, Line> transpositions = new HashMap<>();
        private final Map<ChessPosition.SearchKey, Move> preferredMoves = new HashMap<>();
        private final Move[][] killers = new Move[16][2];
        private final int[][] history = new int[2][64 * 64];
        private final RookRepetitionContext repetitions;
        private final boolean flankRace;

        RookSearchBudget(int remaining, List<ChessPosition> history, ChessPosition root) {
            this.allocated = remaining;
            this.remaining = remaining;
            transpositionLimit = Math.min(50_000, Math.max(1, remaining / 2));
            repetitions = new RookRepetitionContext(history, root);
            flankRace = PawnRace.opposedFlanks(root);
        }

        private static final class RookRepetitionContext {
            private final Map<ChessPosition.SearchKey, Integer> counts = new HashMap<>();
            private RookSearchPath path;

            RookRepetitionContext(List<ChessPosition> history, ChessPosition root) {
                history.forEach(position -> counts.merge(position.searchKey(), 1, Integer::sum));
                counts.merge(root.searchKey(), 1, Integer::sum);
            }

            int count(ChessPosition position) { return counts.getOrDefault(position.searchKey(), 0); }

            void push(ChessPosition position) {
                var key = position.searchKey();
                path = new RookSearchPath(path, key);
                counts.merge(key, 1, Integer::sum);
            }

            void pop(ChessPosition position) {
                var key = position.searchKey();
                if (path == null || !path.position().equals(key)) throw new IllegalStateException("Unbalanced rook search path");
                path = path.previous();
                int count = counts.get(key);
                if (count == 1) counts.remove(key); else counts.put(key, count - 1);
            }

            RookSearchPath path() { return path; }
        }

        int orderingBonus(ChessPosition position, Move move, int plies) {
            int depth = Math.min(plies, killers.length - 1);
            if (captureOrder(position, move) == 0) {
                if (move.equals(killers[depth][0])) return 100_000;
                if (move.equals(killers[depth][1])) return 90_000;
            }
            return history[position.turn().ordinal()][move.from() * 64 + move.to()];
        }

        void recordCutoff(ChessPosition position, Move move, int plies) {
            if (captureOrder(position, move) != 0) return;
            int depth = Math.min(plies, killers.length - 1);
            if (!move.equals(killers[depth][0])) {
                killers[depth][1] = killers[depth][0];
                killers[depth][0] = move;
            }
            int index = move.from() * 64 + move.to();
            int side = position.turn().ordinal();
            history[side][index] = Math.min(1_000_000, history[side][index] + plies * plies * 32);
        }

        void remember(RookTranspositionKey key, Line line) {
            if (line.ending() == Ending.HORIZON
                    && (transpositions.containsKey(key) || transpositions.size() < transpositionLimit)) {
                transpositions.putIfAbsent(key, line);
            }
        }

        void visit() {
            checkInterrupted();
            if (adaptive != null && !adaptive.allow(allocated - remaining)) throw new BudgetExhausted();
            if (remaining == 0) throw new BudgetExhausted();
            remaining--;
        }
    }

    static final class QuietMoveOrdering {
        private static final int MAX_ORDER_BONUS = 6_000;
        private static final int MAX_HISTORY = 1_000_000;
        private final int[][] history = new int[2][64 * 64];

        int bonus(ChessPosition position, Move move, boolean givesCheck) {
            if (givesCheck || captureOrder(position, move) != 0) return 0;
            return Math.min(MAX_ORDER_BONUS, history[position.turn().ordinal()][move.from() * 64 + move.to()]);
        }

        void recordCutoff(ChessPosition position, Move move, int plies, boolean givesCheck) {
            if (givesCheck || captureOrder(position, move) != 0) return;
            int index = move.from() * 64 + move.to();
            int side = position.turn().ordinal();
            history[side][index] = Math.min(MAX_HISTORY, history[side][index] + plies * plies * 32);
        }
    }

    private record SearchBound(Line line, boolean lower) {
        boolean cuts(int alpha, int beta) { return lower ? line.score() >= beta : line.score() <= alpha; }
    }

    private static final class SearchBudget {
        private Integer rootPrediction;
        private Integer interruptedCheckScore;
        private boolean principalVariationSearch;
        private boolean verifyCheckingQueen;
        private boolean verifyFilePinRecapture;
        private boolean verifyAdvancedPawnExchange;
        private boolean verifyCheckingForks;
        private boolean verifyFrontierEvasions;
        private boolean verifyQueenPressure;
        private boolean orderNativeReplies;
        private boolean reuseFrontierWork;
        private boolean extendOnlyEvasion;
        private RookSearchBudget.RookRepetitionContext repetitions;
        private final int allocated;
        private HardAdaptivePolicy.Budget adaptive;
        private int adaptiveOffset;
        private int remaining;
        private int reserve;
        private final int tacticalExtension;
        private int recaptureExtension;
        private int queenRecaptureExtension;
        private int queenPieceRecaptureExtension;
        private int queenRecaptures;
        private final int transpositionLimit;
        private int checkOrderBonus;
        private final Map<SearchTranspositionKey, Line> transpositions;
        private final Map<SearchTranspositionKey, SearchBound> bounds;
        private final Map<ChessPosition.SearchKey, Move> preferred;
        private QuietMoveOrdering quietMoveOrdering;

        SearchBudget(int remaining, int tacticalExtension) {
            this(remaining, tacticalExtension, 0);
        }

        SearchBudget(int remaining, int tacticalExtension, int transpositionLimit) {
            this.allocated = remaining;
            this.remaining = remaining;
            this.tacticalExtension = tacticalExtension;
            this.transpositionLimit = transpositionLimit;
            this.transpositions = transpositionLimit > 0 ? new HashMap<>() : Map.of();
            this.bounds = transpositionLimit > 0 ? new HashMap<>() : Map.of();
            this.preferred = transpositionLimit > 0 ? new HashMap<>() : Map.of();
        }

        SearchTranspositionKey key(ChessPosition position, int left, int distance, Objective objective, int recaptureSquare) {
            if (transpositionLimit == 0) return null;
            return new SearchTranspositionKey(position.searchKey(), left, distance, objective, tacticalExtension,
                    recaptureExtension, queenRecaptureExtension, queenPieceRecaptureExtension, verifyCheckingQueen,
                    recaptureSquare, repetitions == null ? null : repetitions.path());
        }

        void remember(SearchTranspositionKey key, Line line) {
            bounds.remove(key);
            if (transpositions.containsKey(key) || transpositions.size() + bounds.size() < transpositionLimit) transpositions.putIfAbsent(key, line);
        }

        void rememberBound(SearchTranspositionKey key, Line line, int alpha, int beta) {
            if (transpositions.containsKey(key) || line.score() > alpha && line.score() < beta) return;
            boolean lower = line.score() >= beta;
            var previous = bounds.get(key);
            if (previous != null && previous.lower() == lower
                    && (lower ? previous.line().score() >= line.score() : previous.line().score() <= line.score())) return;
            if (previous != null || transpositions.size() + bounds.size() < transpositionLimit) {
                bounds.put(key, new SearchBound(line.withExact(false), lower));
            }
        }

        void reuseFrontierWork() {
            // Distance + remaining depth identifies the old horizon; its exact entries cannot hit the next one.
            transpositions.clear();bounds.clear();reuseFrontierWork = true;
        }

        Move preferredReply(ChessPosition position, int left, int distance) {
            // Use prior replies at the first two levels of the five-ply search when the root has a file pin.
            boolean nativeReply = orderNativeReplies && distance <= 2 && left + distance == MatchAiPolicy.BASE_PLIES + 2;
            return reuseFrontierWork || nativeReply ? preferred.get(position.searchKey()) : null;
        }

        void prefer(ChessPosition.SearchKey key, Move move) {
            // Ordering observations are bounded separately and never supply a score or a cutoff.
            if (preferred.containsKey(key) || preferred.size() < Math.min(4096, transpositionLimit)) {
                preferred.put(key, move);
            }
        }

        void visit() {
            checkInterrupted();
            if (adaptive != null && !adaptive.allow(adaptiveOffset + allocated - remaining, reserve)) throw new BudgetExhausted();
            if (remaining == reserve) throw new BudgetExhausted();
            remaining--;
        }
    }

    private static final class BudgetExhausted extends RuntimeException { }

    private static void checkInterrupted() {
        if (Thread.currentThread().isInterrupted()) throw new CancellationException();
    }

    private static Line frontierLeaf(ChessPosition position, int distance, boolean hasMove, Objective objective,
                                     SearchBudget budget) {
        var result = leaf(position, distance, hasMove, objective);
        if (budget == null || !budget.verifyQueenPressure || objective != Objective.POSITION || result.ending() != Ending.HORIZON) {
            return result;
        }
        int score = result.score() + 2 * QueenCounterplay.bonus(position);
        return new Line(score, result.balance(), result.moves(), result.ending(), result.exact());
    }

    private static Line leaf(ChessPosition position, int distance, boolean hasMove, Objective objective) {
        int balance = material(position);
        if (hasMove) {
            int score = objective == Objective.POSITION ? balance + MatchPositionEvaluation.bonus(position) : balance;
            return new Line(score, balance, Collections.emptyList(), Ending.HORIZON);
        }
        boolean mate = position.isCheck();
        return new Line(mate ? distance - MATE : 0, balance, Collections.emptyList(),
                mate ? Ending.CHECKMATE : Ending.STALEMATE);
    }

    private static int material(ChessPosition position) {
        int score = 0;
        for (int square = 0; square < 64; square++) {
            var piece = position.pieceAt(square);
            if (piece != null) score += (piece.side() == position.turn() ? 1 : -1) * POLICY.values[piece.kind().ordinal()];
        }
        return score;
    }

    private record Line(int score, int balance, List<Move> moves, Ending ending, boolean exact) {
        private Line(int score, int balance, List<Move> moves, Ending ending) { this(score, balance, moves, ending, true); }
        Line withExact(boolean value) { return new Line(score, balance, moves, ending, value); }
        Line prepend(Move move) {
            var variation = new ArrayList<Move>(moves.size() + 1);
            variation.add(move);
            variation.addAll(moves);
            return new Line(-score, -balance, variation, ending, exact);
        }
    }

    private record Policy(int maxPlies, int questReplyPlies, int[] values) {
        static Policy load() {
            var root = ChessYaml.resource("tactical-analysis.yaml");
            int max = ChessYaml.number(root, "max-plies");
            int quest = ChessYaml.number(root, "quest-reply-plies");
            if (ChessYaml.number(root, "schema") != 1 || max < 1 || max > 3 || quest < 1 || quest > max) {
                throw new IllegalArgumentException("Invalid tactical analysis depth");
            }
            var values = new int[Kind.values().length];
            var weights = ChessYaml.map(root, "material");
            for (Kind kind : Kind.values()) {
                int value = ChessYaml.number(weights, kind.name());
                if (kind == Kind.KING ? value != 0 : value < 1 || value > 1000) {
                    throw new IllegalArgumentException("Invalid material weight for " + kind);
                }
                values[kind.ordinal()] = value;
            }
            return new Policy(max, quest, values);
        }
    }
}
