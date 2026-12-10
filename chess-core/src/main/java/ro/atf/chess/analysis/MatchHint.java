package ro.atf.chess.analysis;

import ro.atf.chess.engine.analysis.CoachingProof;
import ro.atf.chess.engine.analysis.HintComparison;
import ro.atf.chess.engine.analysis.HintPreview;
import ro.atf.chess.engine.analysis.TacticalAnalysis;
import ro.atf.chess.engine.stockfish.ExternalEngineAnalysis;
import ro.atf.chess.opening.book.OpeningTheory;
import ro.atf.chess.position.ChessPosition;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import ro.atf.chess.position.ChessPosition.Move;
import ro.atf.chess.opening.study.OpeningCatalog.Step;
import ro.atf.chess.opening.study.OpeningCatalog.Text;

/** A reveal cursor for the best continuations of one analyzed position. */
public final class MatchHint {
    public record Reference(String engine, int depth, int whiteCentipawns, int deltaWhiteCentipawns) { }
    public record Theory(String eco, Text family, Text name, List<Step> steps) {
        public Theory {
            steps = List.copyOf(steps);
            if (steps.isEmpty()) throw new IllegalArgumentException("Opening path has no moves");
        }

        public Move move() { return steps.get(0).move(); }
        public Text idea() { return steps.get(0).idea(); }
    }

    public record TheoryPlayback(List<Theory> paths, int selected) {
        public TheoryPlayback { paths = List.copyOf(paths); }
    }

    /** A stable preview of the current recommendation. Scores are comparable only at the supplied depth. */
    public record Playback(List<TacticalAnalysis.Variation> lines, int depth, ChessPosition.Move selected,
                           List<TacticalAnalysis.Variation> scoredLines) {
        public Playback {
            lines = Collections.unmodifiableList(new ArrayList<>(lines));
            scoredLines = Collections.unmodifiableList(new ArrayList<>(scoredLines));
        }

        public TacticalAnalysis.Variation scoreLine(int index) { return scoredLines.get(index); }

        public Optional<HintComparison> comparison(ChessPosition position, int activeIndex) {
            if (depth == 0 || lines.size() < 2) return Optional.empty();
            return Optional.of(HintComparison.of(position, scoreLine(0), scoreLine(activeIndex == 0 ? 1 : activeIndex), depth));
        }
    }

    private final List<TacticalAnalysis.Variation> lines;
    private final ChessPosition position;
    private final TacticalAnalysis.SearchReport comparison;
    private final List<Theory> theory;
    private final CoachingProof.Work proof;
    private final Reference reference;
    private ExternalEngineAnalysis.Batch external;
    private int index = -1;

    public MatchHint(List<TacticalAnalysis.Variation> lines) {
        this(null, lines, null);
    }

    public MatchHint(ChessPosition position, List<TacticalAnalysis.Variation> lines, TacticalAnalysis.SearchReport comparison) {
        this(position, lines, comparison, List.of());
    }

    private MatchHint(ChessPosition position, List<TacticalAnalysis.Variation> lines, TacticalAnalysis.SearchReport comparison, List<Theory> theory) {
        this(position,lines,comparison,theory,null);
    }

    private MatchHint(ChessPosition position,List<TacticalAnalysis.Variation> lines,TacticalAnalysis.SearchReport comparison,List<Theory> theory,CoachingProof.Work proof) {
        this(position, lines, comparison, theory, proof, null);
    }

    private MatchHint(ChessPosition position, List<TacticalAnalysis.Variation> lines, TacticalAnalysis.SearchReport comparison,
                      List<Theory> theory, CoachingProof.Work proof, Reference reference) {
        this.position = position;
        this.lines = Collections.unmodifiableList(new ArrayList<>(lines));
        this.comparison = comparison;
        this.theory = theory;
        this.proof = proof;
        this.reference = reference;
    }

    public static MatchHint reference(ChessPosition position, List<TacticalAnalysis.Variation> lines, Reference reference) {
        return new MatchHint(position, lines, null, List.of(), null, reference);
    }

    public Optional<Reference> reference() { return Optional.ofNullable(reference); }

    public static MatchHint analyze(ChessPosition position) {
        var search = TacticalAnalysis.verifiedHints(position);
        return new MatchHint(position,search.lines(),search.comparison(),List.of(),search.proof());
    }

    /** Publishes only the legal, exact external PVs and their original engine score. */
    public static MatchHint external(ChessPosition position, ExternalEngineAnalysis.Batch observed) {
        if (!position.sameForRepetition(ChessPosition.fromFen(observed.context().rootFen())))
            throw new IllegalArgumentException("External hint belongs to another board");
        var best = observed.best();
        var offered = observed.lines().stream().filter(line -> line.rank() == 1
                || best.mate() != null && best.mate().equals(line.mate())
                || best.cp() != null && line.cp() != null && Math.abs(best.cp() - line.cp()) <= 60
                    && Math.abs(best.expectedPoints() - line.expectedPoints()) <= 50).limit(3).collect(java.util.stream.Collectors.toList());
        var hint = new MatchHint(position, offered.stream().map(ExternalEngineAnalysis.Line::variation).collect(java.util.stream.Collectors.toList()), null);
        hint.external = observed;
        return hint;
    }

    public Optional<ExternalEngineAnalysis.Batch> external() { return Optional.ofNullable(external); }

    public Optional<CoachingProof.Work> proof(){return Optional.ofNullable(proof);}

    public static MatchHint study(ChessPosition position) {
        var choices = OpeningTheory.CURRENT.choices(position);
        return choices.isEmpty() ? analyze(position) : new MatchHint(position, List.of(), null, choices);
    }

    public List<TacticalAnalysis.Variation> lines() { return lines; }
    public int count() { return theory.isEmpty() ? lines.size() : theory.size(); }
    public int number() { return index + 1; }
    public TacticalAnalysis.Variation first() { return lines.get(0); }
    public TacticalAnalysis.Variation revealed() { return index < 0 || lines.isEmpty() ? null : lines.get(index); }

    public Theory revealedTheory() { return index < 0 || theory.isEmpty() ? null : theory.get(index); }

    public Optional<TheoryPlayback> theoryPlayback(ChessPosition position) {
        return revealedTheory() == null || !matches(position) ? Optional.empty() : Optional.of(new TheoryPlayback(theory, index));
    }

    public Move revealedMove() {
        var opening = revealedTheory();
        if (opening != null) return opening.move();
        var line = revealed();
        return line == null ? null : line.move();
    }

    public MatchEvaluation evaluation(ChessPosition position) {
        if (reference != null) return matches(position)
                ? new MatchEvaluation(TacticalAnalysis.Ending.HORIZON, reference.whiteCentipawns(), 0) : null;
        if (count() == 0) return null;
        if (external != null) return matches(position) ? external.best().evaluation(position.turn()) : null;
        if(!theory.isEmpty())return MatchEvaluation.forTheory(position);
        return proof==null?MatchEvaluation.forPosition(position,first()):MatchEvaluation.from(position.turn(),first());
    }

    public Optional<HintPreview> preview(ChessPosition position) {
        var line = revealed();
        return line == null || !matches(position) ? Optional.empty() : HintPreview.open(position, line);
    }

    public Optional<Playback> playback(ChessPosition position) {
        var selected = revealed();
        if (selected == null || !matches(position) || HintPreview.open(position, selected).isEmpty()) return Optional.empty();
        if (reference != null) return Optional.of(new Playback(lines, reference.depth(), selected.move(), lines));
        if (external != null) return Optional.of(new Playback(lines, 0, selected.move(), lines));
        if (comparison == null) return Optional.of(singleLine(selected));

        var playable = new ArrayList<TacticalAnalysis.Variation>();
        var scored = new ArrayList<TacticalAnalysis.Variation>();
        for (var line : lines) {
            if (playable.size() == 3) break;
            var verified = comparedLine(line.move());
            if (verified == null || HintPreview.open(position, verified).isEmpty()) continue;
            boolean extendsVerifiedLine = line.line().size() >= verified.line().size()
                    && line.line().subList(0, verified.line().size()).equals(verified.line());
            playable.add(extendsVerifiedLine && HintPreview.open(position, line).isPresent() ? line : verified);
            scored.add(verified);
        }
        if (playable.size() < 2 || playable.stream().noneMatch(line -> line.move().equals(selected.move()))) {
            return Optional.of(singleLine(selected));
        }
        return Optional.of(new Playback(playable, comparison.depth(), selected.move(), scored));
    }

    public Optional<HintComparison> compare(ChessPosition position) {
        var current = revealed();
        if (current == null || comparison == null || !matches(position)) return Optional.empty();
        var ranked = comparison.result().ranked();
        if (ranked.size() < 2) return Optional.empty();
        var first = comparedLine(first().move());
        var other = index == 0 ? ranked.get(1) : comparedLine(current.move());
        return first == null || other == null ? Optional.empty() : Optional.of(HintComparison.of(position, first, other, comparison.depth()));
    }

    private TacticalAnalysis.Variation comparedLine(ChessPosition.Move move) {
        return comparison.result().ranked().stream().filter(line -> line.move().equals(move)).findFirst().orElse(null);
    }

    private static Playback singleLine(TacticalAnalysis.Variation line) {
        return new Playback(List.of(line), 0, line.move(), List.of(line));
    }

    public ChessPosition.Move moveForTap(ChessPosition position, int selected, int square) {
        var move = revealedMove();
        if (selected >= 0 || move == null || move.to() != square || !matches(position)) return null;
        return position.legalMovesFrom(move.from()).contains(move) ? move : null;
    }

    public void hide() { index = -1; }

    public void revealNext() {
        int size = count();
        if (size > 0) index = (index + 1) % size;
    }

    private boolean matches(ChessPosition board) { return position == null || position == board; }
}
