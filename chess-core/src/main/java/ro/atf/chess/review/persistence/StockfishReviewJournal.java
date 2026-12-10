package ro.atf.chess.review.persistence;

import ro.atf.chess.engine.stockfish.ExternalEngineAnalysis;
import ro.atf.chess.match.ChessMatch;
import ro.atf.chess.resources.PortableSha256;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;

/** Complete, provider-bound Stockfish comparisons. Never contains native analysis or partial UCI rounds. */
public final class StockfishReviewJournal {
    private static final int VERSION = 1, MAX_BYTES = 4_000_000, MAX_PLIES = 4096;
    private final ChessMatch source;
    private final ExternalEngineAnalysis.Provider provider;
    private final List<ExternalEngineAnalysis.ReviewedTurn> turns = new ArrayList<>();
    private String restoration = "EMPTY";

    private StockfishReviewJournal(ChessMatch source, ExternalEngineAnalysis.Provider provider) {
        this.source = source; this.provider = provider;
    }

    public int completed() { return turns.size(); }
    public String restoration() { return restoration; }
    public List<ExternalEngineAnalysis.ReviewedTurn> turns() { return List.copyOf(turns); }

    public void append(ExternalEngineAnalysis.ReviewedTurn turn) {
        int ply = turns.size() + 1;
        if (turn.ply() != ply || ply > source.ply() || ply > MAX_PLIES)
            throw new IllegalArgumentException("Noncontiguous Stockfish review work");
        var free = ExternalEngineAnalysis.rebind(source, ply - 1, turn.free());
        var played = ExternalEngineAnalysis.rebind(source, ply - 1, turn.played());
        if (!provider.equals(free.provider()) || !provider.equals(played.provider())
                || free.depth() != played.depth() || !source.moveAt(ply).equals(played.best().root()))
            throw new IllegalArgumentException("Unmatched Stockfish review observations");
        turns.add(new ExternalEngineAnalysis.ReviewedTurn(ply, free, played));
    }

    public String encode() {
        try {
            var bytes = new ByteArrayOutputStream();
            try (var out = new DataOutputStream(bytes)) {
                out.writeInt(VERSION); write(out, provider.json()); write(out, source.checkpoint()); out.writeInt(completed());
                for (var turn : turns) { write(out, turn.free().json()); write(out, turn.played().json()); }
            }
            byte[] body = bytes.toByteArray();
            if (body.length > MAX_BYTES) throw new IllegalArgumentException("Stockfish review work is too large");
            return Base64.getEncoder().encodeToString(body) + "." + Base64.getEncoder().encodeToString(PortableSha256.digest(body));
        } catch (IOException failure) { throw new IllegalArgumentException("Cannot save Stockfish review work", failure); }
    }

    public static StockfishReviewJournal restore(ChessMatch target, ExternalEngineAnalysis.Provider provider, String encoded) {
        var fresh = new StockfishReviewJournal(target, provider);
        if (encoded == null) return fresh;
        try {
            if (encoded.length() > MAX_BYTES * 2) throw new IllegalArgumentException("Oversized Stockfish journal");
            String[] parts = encoded.split("\\.", -1);
            if (parts.length != 2) throw new IllegalArgumentException("Invalid Stockfish journal envelope");
            byte[] body = Base64.getDecoder().decode(parts[0]);
            if (body.length > MAX_BYTES || !Arrays.equals(PortableSha256.digest(body), Base64.getDecoder().decode(parts[1])))
                throw new IllegalArgumentException("Modified Stockfish journal");
            try (var in = new DataInputStream(new ByteArrayInputStream(body))) {
                if (in.readInt() != VERSION || !provider.json().equals(read(in))) throw new IllegalArgumentException("Foreign Stockfish journal");
                var source = ChessMatch.restore(read(in));
                int count = in.readInt();
                if (count < 0 || count > source.ply() || count > MAX_PLIES) throw new IllegalArgumentException("Invalid Stockfish turn count");
                var verified = new StockfishReviewJournal(source, provider);
                for (int ply = 1; ply <= count; ply++) verified.append(new ExternalEngineAnalysis.ReviewedTurn(ply,
                        ExternalEngineAnalysis.batch(source, ply - 1, read(in)), ExternalEngineAnalysis.batch(source, ply - 1, read(in))));
                if (in.read() != -1) throw new IllegalArgumentException("Unexpected Stockfish journal bytes");
                if (!source.continueFrom(0).checkpoint().equals(target.continueFrom(0).checkpoint()))
                    throw new IllegalArgumentException("Different Stockfish review source");
                for (var turn : verified.turns) {
                    if (turn.ply() > target.ply() || !source.moveAt(turn.ply()).equals(target.moveAt(turn.ply()))) break;
                    fresh.append(turn);
                }
                fresh.restoration = fresh.completed() == count ? "REUSED" : "TRIMMED";
            }
        } catch (IOException | IllegalArgumentException | IllegalStateException invalid) {
            fresh.turns.clear(); fresh.restoration = "REJECTED";
        }
        return fresh;
    }

    private static void write(DataOutputStream out, String value) throws IOException {
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8); out.writeInt(bytes.length); out.write(bytes);
    }
    private static String read(DataInputStream in) throws IOException {
        int size = in.readInt();
        if (size < 1 || size > MAX_BYTES || size > in.available()) throw new IllegalArgumentException("Invalid Stockfish journal field");
        byte[] bytes = new byte[size]; in.readFully(bytes); return new String(bytes, StandardCharsets.UTF_8);
    }
}
