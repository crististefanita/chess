package ro.atf.chess.calibration;

import ro.atf.chess.calibration.observations.AiProfileEvidence;
import ro.atf.chess.engine.hard.puzzle.HardQuestAudit;
import ro.atf.chess.engine.stockfish.ExternalEngineAnalysis;
import ro.atf.chess.match.ChessMatch;
import ro.atf.chess.match.MatchSetup;
import ro.atf.chess.position.ChessPosition;
import com.fasterxml.jackson.databind.JsonNode;
import java.nio.file.Files;
import java.nio.file.Path;

/** Replays recorded decisions against the engine contracts, for both full and diagnostic calibration. */
public final class CalibrationGameReplay {
    private CalibrationGameReplay() { }

    public static JsonNode verify(Path directory,String run)throws Exception {
        var json=FourProfileMeasurement.JSON;var result=json.readTree(Files.readString(directory.resolve("result.json")));
        require(run.equals(result.path("runId").asText()),"Foreign calibration result");
        byte[] bytes=Files.readAllBytes(directory.resolve("steps.jsonl"));
        require(FourProfileMeasurement.sha(bytes).equals(result.path("stepsSha256").asText()),"Changed decision ledger");
        ChessMatch game=null;
        for(String line:new String(bytes,java.nio.charset.StandardCharsets.UTF_8).lines().toList()) {
            var row=json.readTree(line);
            require(run.equals(row.path("runId").asText())&&row.path("gameId").equals(result.path("id")),"Foreign decision phase");
            if(game==null)game=ChessMatch.restore(row.path("before").asText());
            require(game.checkpoint().equals(row.path("before").asText())&&game.ply()==row.path("ply").asInt(-1),"Substituted history");
            var move=ChessPosition.Move.fromUci(row.path("move").asText());require(game.position().legalMoves().contains(move),"Illegal recorded move");
            require(game.result()==ChessMatch.Result.IN_PROGRESS,"Move beyond result");
            String actor=row.path("actor").asText();var evidence=row.path("evidence");
            var subject=ChessPosition.Side.valueOf(result.path("side").asText());
            require(row.path("side").asText().equals(game.position().turn().name()),"Changed turn");
            if(game.position().turn()==subject) {
                require(actor.equals(result.path("profile").asText()),"Foreign subject actor");
                if(!actor.equals("STOCKFISH_LITE")) {
                    var observed=HardQuestAudit.read(evidence);
                    AiProfileEvidence.validateNative(game,MatchSetup.Level.valueOf(actor),observed);
                    require(observed.decision().move().equals(move),"Move differs from original Native search");
                } else if(evidence.isObject()) {
                    require("shared-hard-book".equals(evidence.path("source").asText())&&move.equals(game.stockfishBookMove()),"Invented opening-book decision");
                } else {
                    boolean found=false;
                    for(var value:evidence)if(value.path("phase").asText().equals("opponent-decision")) {
                        if(value.has("opponent")) {
                            var observed=value.path("opponent");
                            var decision=ExternalEngineAnalysis.opponent(game,observed.path("decision").toString());
                            String raw=observed.path("transcript").asText();
                            require(decision.bestmove().equals(move.uci())&&raw.contains("< bestmove "+move.uci()),"Changed unscored opponent decision");
                            require(decision.provider().buildSha256().equals(FourProfileMeasurement.LITE_SHA)
                                    &&raw.contains("> position startpos moves "+FourProfileMeasurement.uci(game.moveHistory()))
                                    &&raw.contains("> setoption name MultiPV value 1")&&raw.contains("> go nodes 200000"),"Changed Lite provider, history or playing policy");
                            found=true;continue;
                        }
                        var search=value.path("search");
                        require(search.path("bestmove").asText().equals(move.uci())&&search.path("transcript").asText().contains("bestmove "+move.uci()),"Changed Lite root or UCI");
                        var batch=search.path("batch");
                        require(batch.path("context").path("checkpoint").asText().equals(game.checkpoint()),"Foreign Lite history");
                        for(var variation:batch.path("lines")) {
                            var board=game.position();for(var raw:variation.path("pv"))board=board.play(json.treeToValue(raw,ChessPosition.Move.class));
                        }
                        found=true;
                    }
                    require(found,"Missing original Lite decision");
                }
            } else {
                require(actor.equals("ANCHOR")&&evidence.isArray(),"Foreign anchor actor");
                String raw=evidence.toString();
                require(raw.contains("> position startpos moves "+FourProfileMeasurement.uci(game.moveHistory()))
                        &&raw.contains("> go nodes "+result.path("anchorNodes").asInt(6000))&&raw.contains("< bestmove "+move.uci()),"Changed original anchor command or choice");
            }
            game=game.play(move);
        }
        require(game!=null&&game.checkpoint().equals(result.path("checkpoint").asText())&&game.result().name().equals(result.path("result").asText()),"Invented final result");
        require(FourProfileMeasurement.score(game.result(),ChessPosition.Side.valueOf(result.path("side").asText()))==result.path("scoreTwice").asInt(-2),"Invented score");
        ((com.fasterxml.jackson.databind.node.ObjectNode)result).put("replayVerified",true);return result;
    }

    private static void require(boolean value, String message) {
        if (!value) throw new IllegalArgumentException(message);
    }
}
