import assert from 'node:assert/strict';
import { createHash } from 'node:crypto';
import { readFile } from 'node:fs/promises';
import { join } from 'node:path';
import { pathToFileURL } from 'node:url';
import { isMainThread, parentPort, Worker, workerData } from 'node:worker_threads';
import { runtimeDirectory } from '../../tools/package-web.mjs';
import { NodeStockfishWorker } from '../support/node-stockfish-worker.mjs';

class NodeEngineWorker extends EventTarget {
    constructor(url) {
        super();
        this.worker = new Worker(new URL(import.meta.url), { workerData: url.href });
        this.worker.on('message', data => this.dispatchEvent(new MessageEvent('message', { data })));
        this.worker.on('messageerror', error => this.dispatchEvent(Object.assign(new Event('messageerror'), { error })));
        this.worker.on('error', error => this.dispatchEvent(Object.assign(new Event('error'), { error })));
    }
    postMessage(data) { this.worker.postMessage(data); }
    terminate() { void this.worker.terminate(); }
}

async function review(createWorker, checkpoint, rated) {
    const worker = createWorker();
    try {
        return await new Promise((resolve, reject) => {
            worker.addEventListener('error', event => reject(event.error));
            worker.addEventListener('messageerror', event => reject(event.error));
            worker.addEventListener('message', ({ data }) => {
                if (data.id !== 'reference') return;
                if (data.error) reject(new Error(data.error));
                else if (data.archive) resolve(data.archive);
            });
            worker.postMessage({ id: 'reference', type: 'review-analyze', checkpoint, rated });
        });
    } finally {
        worker.terminate();
    }
}

if (isMainThread) {
    const [site, ...inputs] = process.argv.slice(2);
    assert.ok(site && inputs.length > 0 && inputs.length % 2 === 0, 'Supply the site and checkpoint/rating pairs');
    const runtime = await runtimeDirectory(site);
    const load = name => import(pathToFileURL(join(runtime, name)));
    const { StockfishClient, STOCKFISH_PROVIDER } = await load('stockfish-client.mjs');
    const { createEngineWorker, disposeStockfishBroker } = await load('stockfish-broker.mjs');
    for (const [file, expected] of [
        ['stockfish-19-lite-single.js', STOCKFISH_PROVIDER.scriptSha256],
        ['stockfish-19-lite-single.wasm', STOCKFISH_PROVIDER.buildSha256],
    ]) {
        assert.match(expected, /^[a-f0-9]{64}$/, `Pinned fingerprint for ${file}`);
        const bytes = await readFile(join(runtime, 'stockfish', file));
        assert.equal(createHash('sha256').update(bytes).digest('hex'), expected, file);
    }

    // Start cold, then keep the broker across reports just as the browser does between these calculations.
    const client = new StockfishClient({ WorkerCtor: NodeStockfishWorker });
    const createWorker = () => createEngineWorker({ WorkerCtor: NodeEngineWorker, client });
    const reports = [];
    try {
        for (let i = 0; i < inputs.length; i += 2) {
            const [checkpoint, rating] = inputs.slice(i, i + 2);
            assert.ok(checkpoint && ['true', 'false'].includes(rating));
            const archive = await review(createWorker, checkpoint, rating === 'true');
            assert.equal(archive.checkpoint, checkpoint);
            assert.ok(typeof archive.review === 'string' && archive.review.length > 0);
            reports.push({ checkpoint, review: archive.review });
        }
        process.stdout.write(JSON.stringify(reports) + '\n');
    } finally {
        disposeStockfishBroker();
    }
} else {
    // Adapt the message boundary only. The packaged worker handles the real request.
    globalThis.self = globalThis;
    self.postMessage = data => parentPort.postMessage(data);
    await import(workerData);
    parentPort.on('message', data => self.onmessage({ data }));
}
