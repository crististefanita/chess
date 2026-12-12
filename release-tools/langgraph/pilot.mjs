import { execFileSync } from 'node:child_process';
import { randomUUID } from 'node:crypto';
import { link, lstat, readFile, realpath, unlink, writeFile } from 'node:fs/promises';
import { basename, dirname, isAbsolute, join, relative, resolve } from 'node:path';
import { pathToFileURL } from 'node:url';
import { Annotation, END, START, StateGraph } from '@langchain/langgraph';
import { parse } from 'yaml';

const identityFields = ['commit', 'reviewBase', 'runId', 'buildSha256', 'planSha256'];
const sha256 = /^[a-f0-9]{64}$/;
const sameSequence = (a, b) => a.length === b.length && a.every((item, index) => item === b[index]);

const State = Annotation.Root({
    reviewed: Annotation(),
    previous: Annotation(),
    selection: Annotation(),
    result: Annotation(),
});

function compareSelection({ reviewed }) {
    return { selection: sameSequence(reviewed.diffChecks, reviewed.planChecks) ? 'MATCH' : 'DIFFERENT' };
}

function verifyResume({ reviewed, previous }) {
    if (!previous) return {};
    if (previous.schema !== 1 || previous.mode !== 'ADVISORY_ONLY' || previous.selection !== 'MATCH'
            || previous.identity == null || previous.pins == null || Array.isArray(previous.pins)
            || typeof previous.pins !== 'object' || previous.evidenceScope !== reviewed.evidenceScope) {
        throw new Error('Invalid LangGraph checkpoint');
    }
    for (const field of identityFields) {
        if (previous.identity[field] !== reviewed.identity[field]) {
            throw new Error('Checkpoint identity changed: ' + field);
        }
    }
    if (Object.entries(previous.pins).some(([suite, hash]) => !reviewed.planChecks.includes(suite) || !sha256.test(hash))) {
        throw new Error('Invalid receipt pins in LangGraph checkpoint');
    }
    return {};
}

function reconcileReceipts({ reviewed, previous, selection }) {
    const { receipts, ...scope } = reviewed;
    const pins = { ...previous?.pins };
    const evidence = {};
    let status = 'DIFFERENT';
    if (selection === 'MATCH') {
        for (const suite of scope.planChecks) {
            const receipt = receipts[suite];
            const admitted = pins[suite];
            if (receipt?.error || (admitted && receipt?.sha256 !== admitted)) {
                evidence[suite] = { status: 'INVALID', reason: receipt?.error ?? 'Previously admitted receipt is missing or changed' };
            } else if (receipt) {
                pins[suite] = receipt.sha256;
                evidence[suite] = { status: admitted ? 'REVALIDATED' : 'OBSERVED', ...receipt };
            } else {
                evidence[suite] = { status: 'MISSING' };
            }
        }
        const states = Object.values(evidence).map(receipt => receipt.status);
        if (scope.unexpected.length || states.includes('INVALID')) status = 'RECEIPTS_INVALID';
        else if (scope.needsReview.length) status = 'NEEDS_REVIEW';
        else if (scope.evidenceScope === 'CI_SOURCE' && !scope.planChecks.length) status = 'NO_JVM_CHECKS';
        else if (states.includes('MISSING')) status = 'PENDING';
        else status = 'RECEIPTS_MATCHED';
    }
    return { result: { schema: 1, mode: 'ADVISORY_ONLY', ...scope, selection, status, evidence, pins } };
}

const graph = new StateGraph(State)
    .addNode('verifyResume', verifyResume)
    .addNode('compareSelection', compareSelection)
    .addNode('reconcileReceipts', reconcileReceipts)
    .addEdge(START, 'verifyResume')
    .addEdge('verifyResume', 'compareSelection')
    .addEdge('compareSelection', 'reconcileReceipts')
    .addEdge('reconcileReceipts', END)
    .compile();

export async function inspectPilot(reviewed, previous = null) {
    return (await graph.invoke({ reviewed, previous })).result;
}

async function externalFile(checkout, file) {
    const parent = await realpath(dirname(resolve(file)));
    const fromSource = relative(checkout, parent);
    if (fromSource === '' || (!isAbsolute(fromSource) && fromSource.split(/[\\/]/)[0] !== '..')) {
        throw new Error('LangGraph checkpoints must be outside the reviewed checkout');
    }
    return join(parent, basename(file));
}

async function readCheckpoint(file) {
    const attributes = await lstat(file);
    if (!attributes.isFile() || attributes.size > 8 * 1024 * 1024) throw new Error('Invalid checkpoint file');
    const previous = JSON.parse(await readFile(file, 'utf8'));
    if (!previous || typeof previous !== 'object') throw new Error('Invalid LangGraph checkpoint');
    return previous;
}

async function saveCheckpoint(file, result) {
    const temporary = file + '.' + randomUUID() + '.pending';
    await writeFile(temporary, JSON.stringify(result, null, 2) + '\n', { flag: 'wx' });
    try {
        await link(temporary, file);
    } finally {
        await unlink(temporary);
    }
}

export async function runPilot({ mode, checkout, checkpoint, previous, review }) {
    const source = await realpath(checkout);
    const destination = await externalFile(source, checkpoint);
    const prior = mode === 'resume' ? await readCheckpoint(await externalFile(source, previous)) : null;
    const result = await inspectPilot(await review(), prior);
    await saveCheckpoint(destination, result);
    return result;
}

function readReviewed(classpath, command, inputs) {
    const raw = execFileSync('java', ['-cp', classpath, 'ro.atf.chess.release.rag.ReleaseRag', command, ...inputs],
        { encoding: 'utf8', timeout: 240_000, maxBuffer: 8 * 1024 * 1024 });
    return parse(raw, { maxAliasCount: 16 });
}

async function main(args) {
    const [mode, classpath, checkout, build, base, run, plan, receipts, checkpoint, previous] = args;
    if ((mode === 'start' && args.length !== 9) || (mode === 'resume' && args.length !== 10)
            || (mode !== 'start' && mode !== 'resume')) {
        throw new Error('Usage: node pilot.mjs <start|resume> <classpath> <checkout> <build> <base> <run> <plan> <receipts> <new-checkpoint> [previous-checkpoint]');
    }
    const result = await runPilot({ mode, checkout, checkpoint, previous,
        review: () => readReviewed(classpath, '--pilot', [checkout, build, base, run, plan, receipts]) });
    print(result);
}

async function ci(args) {
    const [mode, classpath, checkout, plan, receipts, checkpoint, previous] = args;
    if ((mode === 'ci-start' && args.length !== 6) || (mode === 'ci-resume' && args.length !== 7)) {
        throw new Error('Usage: node pilot.mjs <ci-start|ci-resume> <classpath> <checkout> <plan> <receipts> <new-checkpoint> [previous-checkpoint]');
    }
    const result = await runPilot({ mode: mode.slice(3), checkout, checkpoint, previous,
        review: () => readReviewed(classpath, '--ci-review', [checkout, plan, receipts]) });
    print(result);
}

function print(result) {
    process.stdout.write(JSON.stringify(result, null, 2) + '\n');
    if (['DIFFERENT', 'NEEDS_REVIEW', 'RECEIPTS_INVALID'].includes(result.status)) process.exitCode = 2;
}

if (process.argv[1] && pathToFileURL(process.argv[1]).href === import.meta.url) {
    const args = process.argv.slice(2);
    const command = args[0]?.startsWith('ci-') ? ci : main;
    command(args).catch(error => {
        process.stderr.write('LangGraph pilot: ' + error.message + '\n');
        process.exitCode = 1;
    });
}
