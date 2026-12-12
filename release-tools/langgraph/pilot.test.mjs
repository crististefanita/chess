import { existsSync } from 'node:fs';
import { mkdir, mkdtemp, readFile, rm } from 'node:fs/promises';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { pathToFileURL } from 'node:url';
import { inspectPilot, runPilot } from './pilot.mjs';

const { assert, test } = await import(process.env.CHESS_ASSERTIONS_MODULE
    ? pathToFileURL(process.env.CHESS_ASSERTIONS_MODULE).href : '../../web/tests/support/atf-node.mjs');

const docs = 'ro.atf.chess.governance.documentation.DocumentationGovernanceTest';
const extent = 'ro.atf.chess.governance.audit.ExtentGovernanceTest';
const hash = 'f'.repeat(64);
const verified = { sha256: hash, cases: 2 };

function reviewed(changes = {}) {
    return {
        identity: {
            commit: 'a'.repeat(40), reviewBase: 'b'.repeat(40), runId: 'c'.repeat(32),
            buildSha256: 'd'.repeat(64), planSha256: 'e'.repeat(64),
        },
        paths: ['docs/release/README.md'],
        diffChecks: [docs, extent],
        planChecks: [docs, extent],
        separateChecks: ['ChessJvmSuite'],
        requiredUi: [],
        needsReview: [],
        receipts: {},
        unexpected: [],
        ...changes,
    };
}

test('A shortened or reordered plan differs from the exact diff and cannot admit evidence', async () => {
    for (const planChecks of [[docs], [extent, docs]]) {
        const result = await inspectPilot(reviewed({ planChecks, receipts: { [docs]: verified } }));
        assert.equal(result.status, 'DIFFERENT');
        assert.equal(result.mode, 'ADVISORY_ONLY');
        assert.deepEqual(result.evidence, {});
        assert.deepEqual(result.pins, {});
    }
});

test('Separate and compact scopes remain visible while unmapped paths need review', async () => {
    const requiredUi = ['analysis-compact', 'replay-compact', 'web-compact'];
    const result = await inspectPilot(reviewed({ requiredUi, needsReview: ['other.md'],
        receipts: { [docs]: verified, [extent]: verified } }));
    assert.equal(result.status, 'NEEDS_REVIEW');
    assert.deepEqual(result.requiredUi, requiredUi);
    assert.deepEqual(result.separateChecks, ['ChessJvmSuite']);
});

test('Resume revalidates original XML and admits a newly available suite from the same run', async () => {
    const first = await inspectPilot(reviewed({ receipts: { [docs]: verified } }));
    assert.equal(first.status, 'PENDING');
    assert.equal(first.evidence[extent].status, 'MISSING');
    const resumed = await inspectPilot(reviewed({ receipts: { [docs]: verified, [extent]: verified } }), first);
    assert.equal(resumed.status, 'RECEIPTS_MATCHED');
    assert.equal(resumed.mode, 'ADVISORY_ONLY');
    assert.equal(resumed.evidence[docs].status, 'REVALIDATED');
    assert.equal(resumed.evidence[extent].status, 'OBSERVED');
});

test('Resume rejects each changed binding even when the suite list is the same', async () => {
    const first = await inspectPilot(reviewed());
    for (const field of Object.keys(first.identity)) {
        const current = reviewed({ identity: { ...first.identity, [field]: 'changed' } });
        await assert.rejects(inspectPilot(current, first), new RegExp('Checkpoint identity changed: ' + field));
    }
});

test('Source-only reviews distinguish an empty selector from verified JVM evidence', async () => {
    const source = reviewed({ evidenceScope: 'CI_SOURCE', diffChecks: [], planChecks: [] });
    const first = await inspectPilot(source);
    assert.equal(first.status, 'NO_JVM_CHECKS');
    assert.deepEqual(first.pins, {});
    assert.equal((await inspectPilot({ ...source, needsReview: ['other.md'] }, first)).status, 'NEEDS_REVIEW');
    await assert.rejects(inspectPilot(reviewed(), first), /Invalid LangGraph checkpoint/);
});

test('Foreign, missing or replaced evidence cannot erase an original pin', async () => {
    const first = await inspectPilot(reviewed({ receipts: { [docs]: verified } }));
    for (const receipts of [{}, { [docs]: { ...verified, sha256: '0'.repeat(64) } },
        { [docs]: { error: 'foreign execution' } }]) {
        const resumed = await inspectPilot(reviewed({ receipts }), first);
        assert.equal(resumed.status, 'RECEIPTS_INVALID');
        assert.equal(resumed.evidence[docs].status, 'INVALID');
        assert.equal(resumed.pins[docs], hash);
    }
    const unexpected = await inspectPilot(reviewed({ unexpected: ['TEST-foreign.xml'] }));
    assert.equal(unexpected.status, 'RECEIPTS_INVALID');
});

test('A failed review creates no checkpoint and distinct observations keep their original bytes', async t => {
    const root = await mkdtemp(join(tmpdir(), 'chess-langgraph-'));
    t.after(() => rm(root, { force: true, recursive: true }));
    const checkout = join(root, 'checkout');
    await mkdir(checkout);
    const checkpoint = join(root, 'initial.json');
    await assert.rejects(runPilot({ mode: 'start', checkout, checkpoint, review() { throw new Error('interrupted'); } }), /interrupted/);
    assert.equal(existsSync(checkpoint), false);
    await assert.rejects(runPilot({ mode: 'start', checkout, checkpoint: join(checkout, 'internal.json'), review: reviewed }), /outside/);
    await runPilot({ mode: 'start', checkout, checkpoint, review: reviewed });
    const first = await readFile(checkpoint, 'utf8');
    await assert.rejects(runPilot({ mode: 'resume', checkout, previous: checkpoint, checkpoint, review: reviewed }), /EEXIST/);
    const next = join(root, 'resumed.json');
    await runPilot({ mode: 'resume', checkout, previous: checkpoint, checkpoint: next, review: reviewed });
    assert.equal(await readFile(checkpoint, 'utf8'), first);
    assert.equal(await readFile(next, 'utf8'), first);
});
