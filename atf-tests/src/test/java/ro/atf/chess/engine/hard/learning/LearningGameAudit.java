package ro.atf.chess.engine.hard.learning;

import ro.atf.chess.analysis.MatchEvaluation;
import ro.atf.chess.engine.analysis.CoachingProof;
import ro.atf.chess.engine.analysis.MatchAiPolicy;
import ro.atf.chess.engine.analysis.TacticalAnalysis;
import ro.atf.chess.engine.coaching.evidence.HardHintAuditedGame;
import ro.atf.chess.engine.coaching.evidence.HintAuditSession;
import ro.atf.chess.engine.hard.league.HardLeagueAudit;
import ro.atf.chess.engine.hard.puzzle.HardQuestAudit;
import ro.atf.chess.engine.stockfish.StudyFen;
import ro.atf.chess.match.ChessMatch;
import ro.atf.chess.match.MatchOpponentName;
import ro.atf.chess.match.MatchSetup;
import ro.atf.chess.position.ChessPosition;
import ro.atf.chess.review.GameReview;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.module.SimpleModule;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Function;

/** New observations only: both searches precede every committed White or Black move. */
public final class LearningGameAudit {
    public static final int MAX_HINT_NODES=200_000;
    static final String GENESIS="0".repeat(64);
    public enum Actor { HARD, STOCKFISH, THEORY }
    public record Identity(String run,String revision,String runtimeDigest,String configurationDigest) {
        public Identity {require(run.matches("[a-z0-9-]+")&&revision.matches("[a-f0-9]{40}")&&runtimeDigest.matches("[a-f0-9]{64}")&&configurationDigest.matches("[a-f0-9]{64}"),"Exact producer identity required");}
    }
    public record Frame(Identity identity,String caseId,String initialFen,int ply,List<ChessPosition.Move> history,
                 MatchSetup setup,String checkpoint,String fen,String side,String nativeLevel,int requestedHintNodes,
                 ChessMatch.BotAnalysis hard,TacticalAnalysis.HintSearch hint,int separateEstimateLimit,MatchEvaluation estimate) {
        public Frame {history=List.copyOf(history);}
    }
    public record Body(Frame before,Actor actor,ChessPosition.Move played,String choiceEvidence,String previousDigest) { }
    public record Envelope(Body body,String digest) { }
    private static final ObjectMapper JSON=mapper();
    private final Identity identity;
    private final String caseId,initialFen;
    private final Consumer<Envelope> journal;
    private final Function<ChessMatch,ChessMatch.BotAnalysis> hard;
    private final BiFunction<ChessPosition,Integer,TacticalAnalysis.HintSearch> hints;
    private ChessMatch game;
    private Frame pending;
    private String previous=GENESIS;

    LearningGameAudit(Identity identity,String caseId,String initialFen,ChessMatch game,Consumer<Envelope> journal) {
        this(identity,caseId,initialFen,game,journal,g->g.analyzeBot(MatchSetup.Level.HARD),TacticalAnalysis::verifiedHints);
    }
    public LearningGameAudit(Identity identity,String caseId,String initialFen,ChessMatch game,Consumer<Envelope> journal,
                      Function<ChessMatch,ChessMatch.BotAnalysis> hard,BiFunction<ChessPosition,Integer,TacticalAnalysis.HintSearch> hints) {
        this.identity=Objects.requireNonNull(identity);this.caseId=caseId;this.initialFen=initialFen;this.game=Objects.requireNonNull(game);
        this.journal=Objects.requireNonNull(journal);this.hard=Objects.requireNonNull(hard);this.hints=Objects.requireNonNull(hints);
        require(caseId.matches("[a-z0-9-]+")&&game.ply()==0&&game.result()==ChessMatch.Result.IN_PROGRESS,"A new complete study origin is required; no retrospective prefix upgrade");
        requireZeroClock(initialFen);
        require(game.setup().level()==MatchSetup.Level.HARD,"The learning session uses Hard");
        require(game.position().searchKey().equals(ChessPosition.fromFen(initialFen).searchKey()),"Foreign initial board");
        require(MatchAiPolicy.CURRENT.hint.search().extraNodes()==MAX_HINT_NODES,"Learning must request the maximum public hint allowance");
    }
    public ChessMatch match(){return game;}
    public Frame observe() {
        if(pending==null) {
            require(game.result()==ChessMatch.Result.IN_PROGRESS,"The game has ended");
            var nativeSearch=Objects.requireNonNull(hard.apply(game));
            var hint=Objects.requireNonNull(hints.apply(game.position(),MAX_HINT_NODES));
            if(hint.proof()!=null&&!hint.proof().complete())throw new CoachingProof.Incomplete(hint.proof());
            var history=history(game);String fen=StudyFen.replay(initialFen,history);
            pending=new Frame(identity,caseId,initialFen,game.ply(),history,game.setup(),game.checkpoint(),fen,game.position().turn().name(),"HARD",MAX_HINT_NODES,
                    nativeSearch,hint,MatchAiPolicy.CURRENT.evaluation.nodes(),hint.proof()==null?MatchEvaluation.forPosition(game.position(),hint.lines().getFirst()):MatchEvaluation.from(game.position().turn(),hint.lines().getFirst()));
            validateFrame(pending,game);
        }return pending;
    }
    public Envelope play(ChessPosition.Move move,Actor actor,String choiceEvidence) {
        require(pending!=null,"Observe Hard and the maximum hint before every actual move, including the opponent");
        require(game.position().legalMoves().contains(move),"Illegal played move");
        require(actor!=Actor.HARD||pending.hard().decision().move().equals(move),"The actual Hard move cannot borrow another decision");
        require(actor!=Actor.STOCKFISH||choiceEvidence!=null&&choiceEvidence.matches("[a-f0-9]{64}"),"A Stockfish move needs its actual free oracle receipt");
        var body=new Body(pending,Objects.requireNonNull(actor),move,choiceEvidence,previous);var receipt=new Envelope(body,digest(body));
        journal.accept(receipt); // The durable writer must finish before the match advances.
        game=game.play(move);previous=receipt.digest();pending=null;return receipt;
    }
    public static ChessMatch validate(List<Envelope> receipts,Identity expected,String caseId,String initialFen) {
        require(!receipts.isEmpty(),"An empty game is not learning evidence");
        requireZeroClock(initialFen);var setup=receipts.getFirst().body().before().setup();require(setup.level()==MatchSetup.Level.HARD,"A foreign playing level cannot replace Hard");
        var board=ChessPosition.fromFen(initialFen);var game=ChessMatch.fromPosition(board,setup);
        String previous=GENESIS;
        for(var receipt:receipts) {
            var body=receipt.body();var frame=body.before();
            require(body.actor()!=null,"Missing actual move actor");
            require(frame.identity().equals(expected)&&frame.caseId().equals(caseId)&&frame.initialFen().equals(initialFen),"Foreign producer, game or origin");
            require(receipt.digest().equals(digest(body))&&body.previousDigest().equals(previous),"Changed, missing or reordered pre-move receipt");
            validateFrame(frame,game);
            require(body.actor()!=Actor.HARD||body.played().equals(frame.hard().decision().move()),"Substituted actual native move");
            require(body.actor()!=Actor.STOCKFISH||body.choiceEvidence()!=null&&body.choiceEvidence().matches("[a-f0-9]{64}"),"Missing actual opponent source");
            game=game.play(body.played());previous=receipt.digest();
        }return game;
    }
    public static void validateFrame(Frame frame,ChessMatch game) {
        require(frame.ply()==game.ply()&&frame.history().equals(history(game))&&frame.setup().equals(game.setup())&&frame.checkpoint().equals(game.checkpoint()),"Foreign full actual prefix or after-move frame");
        require(frame.side().equals(game.position().turn().name())&&frame.fen().equals(StudyFen.replay(frame.initialFen(),frame.history())),"Foreign side, FEN, clock or en passant");
        require(frame.nativeLevel().equals("HARD")&&frame.requestedHintNodes()==MAX_HINT_NODES,"Missing Hard or maximum requested hint");
        require(frame.hard()!=null&&frame.hint()!=null&&frame.estimate()!=null,"Incomplete native/hint frame");
        require(frame.hard().search().scoreCredits().isEmpty(),"Native search cannot inherit hint credits");HardQuestAudit.validate(game,frame.hard());
        var hint=frame.hint();var comparison=hint.comparison();
        HardHintAuditedGame.validateHint(game.position(),new HintAuditSession.Search(hint.lines(),comparison==null?List.of():comparison.result().ranked(),
                hint.extraNodes(),hint.selectedDepth(),hint.seedDepth(),comparison==null?0:comparison.depth(),hint.proof()));
        require(frame.separateEstimateLimit()==MatchAiPolicy.CURRENT.evaluation.nodes(),"The separate estimate cannot be hidden in the hint budget");
    }
    public static List<ChessPosition.Move> history(ChessMatch match) {var result=new ArrayList<ChessPosition.Move>();for(int ply=1;ply<=match.ply();ply++)result.add(match.moveAt(ply));return List.copyOf(result);}
    public static String digest(Body body) {return HardLeagueAudit.digest(HardLeagueAudit.canonical(JSON.valueToTree(body)).getBytes(java.nio.charset.StandardCharsets.UTF_8));}
    public static ObjectMapper mapper() {
        var module=new SimpleModule();
        module.addDeserializer(MatchSetup.class,new com.fasterxml.jackson.databind.JsonDeserializer<>() {
            @Override public MatchSetup deserialize(com.fasterxml.jackson.core.JsonParser input,com.fasterxml.jackson.databind.DeserializationContext context)throws java.io.IOException {
                com.fasterxml.jackson.databind.JsonNode value=input.readValueAsTree();
                var fields=new java.util.HashSet<String>();value.fieldNames().forEachRemaining(fields::add);
                if(!fields.containsAll(java.util.Set.of("humanSide","level","analysisEnabled"))
                        ||!java.util.Set.of("humanSide","level","analysisEnabled","opponentName","opponentEngine").containsAll(fields)
                        ||!value.path("analysisEnabled").isBoolean()
                        ||value.has("opponentName")&&!value.path("opponentName").isTextual()
                        ||value.has("opponentEngine")&&!value.path("opponentEngine").isTextual())
                    throw com.fasterxml.jackson.databind.JsonMappingException.from(input,"Invalid versioned match setup");
                try {
                    var side=ChessPosition.Side.valueOf(value.path("humanSide").asText());
                    var level=MatchSetup.Level.valueOf(value.path("level").asText());
                    return new MatchSetup(side,level,value.path("analysisEnabled").booleanValue(),
                            value.has("opponentName")?value.path("opponentName").textValue():MatchOpponentName.forLevel(level),
                            value.has("opponentEngine")?MatchSetup.OpponentEngine.valueOf(value.path("opponentEngine").textValue()):MatchSetup.OpponentEngine.NATIVE);
                } catch(IllegalArgumentException invalid) {throw com.fasterxml.jackson.databind.JsonMappingException.from(input,"Invalid versioned match setup",invalid);}
            }
        });
        module.addSerializer(MatchSetup.class,new com.fasterxml.jackson.databind.JsonSerializer<>() {
            @Override public void serialize(MatchSetup value,com.fasterxml.jackson.core.JsonGenerator output,com.fasterxml.jackson.databind.SerializerProvider provider)throws java.io.IOException {
                // Historical frame checkpoints already encode their implicit Native/default-name setup.
                Object owner=output.currentValue();String checkpoint=owner instanceof Frame frame?frame.checkpoint():"";
                while(checkpoint.startsWith("5|")||checkpoint.startsWith("4|")){var parts=checkpoint.split("\\|",3);checkpoint=parts.length==3?parts[2]:"";}
                boolean implicitNative=owner instanceof Frame&&!checkpoint.startsWith("7|")&&value.opponentEngine()==MatchSetup.OpponentEngine.NATIVE;
                boolean implicitName=implicitNative&&!checkpoint.startsWith("6|")&&value.opponentName().equals(MatchOpponentName.forLevel(value.level()));
                output.writeStartObject();output.writeStringField("humanSide",value.humanSide().name());output.writeStringField("level",value.level().name());
                output.writeBooleanField("analysisEnabled",value.analysisEnabled());
                if(!implicitName)output.writeStringField("opponentName",value.opponentName());
                if(!implicitNative)output.writeStringField("opponentEngine",value.opponentEngine().name());
                output.writeEndObject();
            }
        });
        module.addKeySerializer(ChessPosition.Move.class,new com.fasterxml.jackson.databind.JsonSerializer<>() {
            @Override public void serialize(ChessPosition.Move value,com.fasterxml.jackson.core.JsonGenerator output,com.fasterxml.jackson.databind.SerializerProvider provider)throws java.io.IOException{output.writeFieldName(value.uci());}
        });
        module.addKeyDeserializer(ChessPosition.Move.class,new com.fasterxml.jackson.databind.KeyDeserializer(){@Override public Object deserializeKey(String key,com.fasterxml.jackson.databind.DeserializationContext context){return ChessPosition.Move.fromUci(key);}});
        return new ObjectMapper().registerModule(module)
                .addMixIn(ChessMatch.BotDecision.class,OptionalBotMetadata.class)
                .addMixIn(TacticalAnalysis.HintSearch.class,OptionalProof.class)
                .addMixIn(GameReview.Turn.class,OptionalProof.class)
                .addMixIn(HintAuditSession.Search.class,OptionalProof.class)
                .addMixIn(HintAuditSession.Decision.class,OptionalProof.class)
                .addMixIn(CoachingProof.Work.class,OptionalCounterplay.class);
    }
    /** New optional Native metadata must not change the digest of an older serialized decision. */
    private abstract static class OptionalBotMetadata {
        @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
        abstract ChessMatch.NodeAccounting accounting();
        @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
        abstract String engine();
        @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
        abstract String stop();
        @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
        abstract String certificate();
    }
    private abstract static class OptionalProof {
        @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
        abstract CoachingProof.Work proof();
    }
    private abstract static class OptionalCounterplay {
        @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
        abstract CoachingProof.Counterplay counterplay();
    }
    private static void requireZeroClock(String fen) {var fields=fen.trim().split("\\s+");require(fields.length==6&&fields[4].equals("0"),"Use an explicit zero-clock study origin until composed FEN-clock restoration is qualified");}
    private static void require(boolean condition,String message){if(!condition)throw new IllegalArgumentException(message);}
}
