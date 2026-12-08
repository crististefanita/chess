import assert from 'node:assert/strict';
import { join } from 'node:path';
import { pathToFileURL } from 'node:url';
import { NodeStockfishWorker } from '../../support/node-stockfish-worker.mjs';

const [runtime, checkpoint] = process.argv.slice(2);
assert.ok(runtime && checkpoint, 'Supply the immutable runtime and match checkpoint');
const load = name => import(pathToFileURL(join(runtime, name)));
const engine = await load('chess-engine.mjs');
const { StockfishClient } = await load('stockfish-client.mjs');
const { createStockfishAnalysis } = await load('stockfish-analysis.mjs');
const client = new StockfishClient({ WorkerCtor: NodeStockfishWorker });
const batches = [];
const plies = [2, 1];
try {
    const analysis = createStockfishAnalysis({ engine: {
        prepareExternalMatchAnalysis: engine.prepareExternalMatchAnalysis,
        applyExternalMatchAnalysis(revision, contextKey, observations) {
            const view = engine.applyExternalMatchAnalysis(revision, contextKey, observations);
            batches.push({ ply: plies[revision - 1], batch: JSON.parse(observations) });
            return view;
        },
    }, analyze: request => client.analyze(request) });
    for (const [index, ply] of plies.entries()) {
        const view = await analysis.match({ checkpoint, ply, expectedRevision: index + 1 });
        assert.equal(view.outcome, 'APPLIED');
        assert.equal(view.analysis.ply, ply);
    }
    assert.deepEqual(batches.map(row => row.ply), plies);
    process.stdout.write(JSON.stringify(batches) + '\n');
} finally {
    client.dispose();
}
