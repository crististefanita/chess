package ro.atf.chess;

import ro.atf.chess.analysis.MatchEvaluation;
import ro.atf.chess.match.ChessMatch;
import ro.atf.chess.position.ChessPosition;
import ro.atf.chess.board.BoardSquare;
import ro.atf.chess.match.presentation.MatchCaptures;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;
import ro.atf.chess.position.ChessPosition.Move;
import ro.atf.chess.position.ChessPosition.Side;
import ro.atf.chess.opening.study.OpeningCatalog.Text;

/** Values shared by the board views exposed across the worker boundary. */
public final class WebBoardState {
    private WebBoardState() { }

    public static String placement(ChessPosition position) {
        var result = new StringBuilder();
        for (int rank = 7; rank >= 0; rank--) {
            if (rank < 7) result.append('/');
            int empty = 0;
            for (int file = 0; file < 8; file++) {
                var piece = position.pieceAt(BoardSquare.of(file, rank));
                if (piece == null) {
                    empty++;
                    continue;
                }
                if (empty > 0) result.append(empty);
                empty = 0;
                char symbol = "pnbrqk".charAt(piece.kind().ordinal());
                result.append(piece.side() == Side.WHITE ? Character.toUpperCase(symbol) : symbol);
            }
            if (empty > 0) result.append(empty);
        }
        return result.toString();
    }

    public static String move(Move move) { return move == null ? "null" : quote(move.uci()); }

    public static String frame(ChessPosition position, Move last) {
        String squares = placement(position).replace("/", "");
        for (int count = 1; count <= 8; count++) squares = squares.replace(String.valueOf(count), " ".repeat(count));
        return "\"board\":" + quote(squares) + ",\"sideToMove\":" + quote(position.turn().name()) + ",\"lastMove\":" + move(last);
    }

    public static String marks(Move suggested) {
        return suggested == null ? "[]" : "[" + quote(BoardSquare.name(suggested.from())) + "," + quote(BoardSquare.name(suggested.to())) + "]";
    }

    public static String captures(MatchCaptures rows) {
        return "{\"top\":" + capture(rows.top()) + ",\"bottom\":" + capture(rows.bottom()) + "}";
    }

    private static String capture(MatchCaptures.Player player) {
        var material = player.material();
        var pieces = new StringBuilder("[");
        for (var piece : material.captured()) {
            if (pieces.length() > 1) pieces.append(',');
            pieces.append("{\"kind\":").append(quote(piece.kind().name()))
                    .append(",\"count\":").append(piece.count()).append('}');
        }
        return "{\"side\":" + quote(player.side().name()) + ",\"pieces\":" + pieces.append(']')
                + ",\"advantage\":" + material.advantage() + "}";
    }

    public static String text(Text label) {
        return label == null ? "null" : "{\"en\":" + quote(label.en()) + ",\"ro\":" + quote(label.ro()) + "}";
    }

    public static <T> String json(List<T> values, Function<T, String> encode) {
        return values.stream().map(encode).collect(Collectors.joining(",", "[", "]"));
    }

    public static String evaluation(MatchEvaluation evaluation) {
        return evaluation == null ? "null" : "{\"ending\":" + quote(evaluation.ending().name())
                + ",\"whiteShare\":" + evaluation.whiteShare() + ",\"centipawns\":" + evaluation.whiteCentipawns()
                + ",\"mate\":" + evaluation.whiteMateMoves() + "}";
    }

    public static String terminalEvaluation(ChessMatch.Result result) {
        return "{\"ending\":\"FINISHED\",\"whiteShare\":" + MatchEvaluation.terminalWhiteShare(result) + "}";
    }

    public static String quote(String token) {
        if (token == null) return "null";
        var json = new StringBuilder().append('"');
        for (int index = 0; index < token.length(); index++) {
            char value = token.charAt(index);
            if (value == '"' || value == '\\') json.append('\\');
            if (value < ' ') {
                json.append("\\u00").append(Character.forDigit(value >> 4, 16)).append(Character.forDigit(value & 15, 16));
            } else {
                json.append(value);
            }
        }
        return json.append('"').toString();
    }
}
