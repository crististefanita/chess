import { assert, test } from '../../support/atf-node.mjs';
import { analysisHintDescription, analysisScore, analysisStudySession, createAnalysisStudy } from '../../../src/main/web/study-analysis.mjs';
import { matchAnalysisNavigation, routeForHash, studyHashes, watchRouteHistory, writeModeHash } from '../../../src/main/web/study-navigation.mjs';

const flush = () => new Promise(resolve => setImmediate(resolve));
const frame = (revision, ply, extra = {}) => ({
    revision, ply, total: ply, result: 'IN_PROGRESS', analysis: true, evaluation: null, saved: 'line:' + ply, ...extra,
});

test('Mounted analysis restores its bookmark and requests one evaluation for each position', async () => {
    const observed = [];
    const renders = [];
    const local = new Map([['chesslab.analysis-study.v1', 'earlier-study']]);
    const storage = () => ({ getItem: key => local.get(key), setItem: (key, value) => local.set(key, value) });
    const session = analysisStudySession({
        storage,
        failed: () => assert.fail('The analysis request should succeed'),
        render: value => renders.push(value),
        call: async (action, input) => {
            observed.push([action, input]);
            if (action === 'resume' || action === 'flip') return frame(2, 1);
            if (action === 'tap') return frame(3, 2);
            return frame(input.index, input.index - 1, { evaluation: { centipawns: 20 } });
        },
    });
    await session.open();
    await flush();
    await session.request('flip');
    await session.request('tap', { value: 'e5' });
    await flush();
    assert.deepEqual(observed, [['resume', { saved: 'earlier-study' }], ['evaluate', { index: 2 }],
        ['flip', {}], ['tap', { value: 'e5' }], ['evaluate', { index: 3 }]]);
    assert.deepEqual(renders.map(state => state.ply), [1, 1, 1, 2, 2]);
    assert.equal(local.get('chesslab.analysis-study.v1'), 'line:2');
});

test('Late evaluation after a seek or route exit cannot replace the chosen board', async () => {
    const renders = [];
    const pending = [];
    const session = analysisStudySession({
        storage: () => undefined,
        failed: () => assert.fail('A reply without an active route should not surface an error'),
        render: value => renders.push(value.ply),
        call: async (action, input) => {
            if (action === 'open') return frame(1, input.index);
            if (action === 'seek') return frame(2, input.index, { analysis: false });
            return new Promise(resolve => pending.push(resolve));
        },
    });
    await session.open({ checkpoint: 'fixture', ply: 1, blackBelow: true });
    await session.request('seek', { index: 0 });
    pending[0](frame(1, 1, { evaluation: { centipawns: 15 } }));
    await flush();
    session.close();
    await session.open({ checkpoint: 'other', ply: 2 });
    session.close();
    pending[1](frame(1, 2, { evaluation: { centipawns: 15 } }));
    await flush();
    assert.deepEqual(renders, [1, 0, 2]);
});

test('Analysis retains a playable session when storage is blocked', async () => {
    const session = analysisStudySession({
        storage: () => { throw new Error('Storage disabled'); },
        failed: () => assert.fail('Unavailable storage must not disable the board'),
        render: () => {},
        call: async (action, input) => {
            assert.deepEqual([action, input], ['resume', { saved: '' }]);
            return frame(1, 0, { analysis: false });
        },
    });
    assert.equal((await session.open()).ply, 0);
});

test('Match analysis restores its own line after review without touching the standalone bookmark', async () => {
    const observed = [];
    const storageReads = [];
    const storageWrites = [];
    const storage = () => ({
        getItem: key => { storageReads.push(key); return 'standalone-before'; },
        setItem: (key, value) => storageWrites.push([key, value]),
    });
    const analysis = analysisStudySession({
        storage,
        failed: () => assert.fail('Both lines should restore'),
        render: () => {},
        call: async (action, input) => {
            observed.push([action, input]);
            const ply = action === 'resume' ? input.saved === 'standalone-before' ? 4 : 2 : input.index;
            return frame(1, ply, { analysis: false });
        },
    });
    await analysis.open({ checkpoint: 'game-checkpoint', ply: 3, blackBelow: true });
    await analysis.request('seek', { index: 2 });
    analysis.close();
    assert.equal((await analysis.restore()).ply, 2, 'return from Game Review preserves the contextual cursor');
    analysis.close();
    assert.deepEqual(observed, [
        ['open', { value: 'game-checkpoint', index: 3, option: 'black' }],
        ['seek', { index: 2 }],
        ['resume', { saved: 'line:2' }],
    ]);
    assert.deepEqual(storageReads, []);
    assert.deepEqual(storageWrites, []);

    assert.equal((await analysis.open()).ply, 4);
    assert.deepEqual(observed.at(-1), ['resume', { saved: 'standalone-before' }]);
    assert.deepEqual(storageReads, ['chesslab.analysis-study.v1']);
    assert.deepEqual(storageWrites, [['chesslab.analysis-study.v1', 'line:4']]);
});

test('Contextual analysis returns once to the exact active or archived game and restores focus', () => {
    const origins = [['ai', '#ai'], ['match', '#game'], ['archive', '#archive/finished-12']];
    for (const [mode, hash] of origins) {
        const match = Object.freeze({
            checkpoint: 'encoded-ledger-move-history', reviewCheckpoint: 'bare-chess-line',
            viewPly: 2, ply: 5, blackBelow: true, revision: 6,
        });
        const shown = [];
        const history = [];
        let screen = mode;
        let focused = 0;
        let onHashChange;
        const browser = {
            location: { hash },
            history: {
                pushState(state, _title, hash) {
                    history.push(['push', state, hash]);
                    browser.location.hash = hash;
                },
                back() { history.push(['back']); },
            },
            addEventListener(type, handler) {
                assert.equal(type, 'hashchange');
                onHashChange = handler;
            },
        };
        const navigation = matchAnalysisNavigation({
            browser,
            currentMatch: () => match,
            openStudy(entry) {
                screen = 'analysis';
                shown.push(['open', entry]);
                writeModeHash(browser, studyHashes.analysis, true);
            },
            returnToMatch(route) {
                screen = route;
                shown.push(['resume source', route, match.viewPly, match.revision]);
            },
        });
        watchRouteHistory(browser, () => screen === 'analysis' ? studyHashes.analysis : hash, destination => {
            if (navigation.restore(destination)) return;
            screen = routeForHash(destination).mode;
            shown.push(['direct', destination]);
        });
        const opener = { isConnected: true, focus({ preventScroll }) { assert.equal(preventScroll, true); focused++; } };
        assert.equal(navigation.open(mode, opener), true);
        assert.equal(navigation.open(mode, opener), false, 'double activation must not replace the source');
        assert.equal(browser.location.hash, studyHashes.analysis);
        assert.equal(navigation.back(), true);
        assert.equal(navigation.back(), true);
        browser.location.hash = hash;
        onHashChange();
        onHashChange();
        assert.equal(focused, 1);
        assert.deepEqual(history, [['push', null, '#analysis'], ['back']], 'no source data enters browser history');
        assert.deepEqual(shown, [
            ['open', { checkpoint: 'bare-chess-line', ply: 2, blackBelow: true }],
            ['resume source', mode, 2, 6],
        ]);
        assert.equal(navigation.back(), false);
        browser.location.hash = '#analysis';
        onHashChange();
        assert.deepEqual(shown.at(-1), ['direct', '#analysis'], 'forward navigation has no stale transient source');
    }
});

test('Leaving contextual analysis through another route discards the old game origin', () => {
    const current = { reviewCheckpoint: 'game', viewPly: 0, blackBelow: false };
    const navigation = matchAnalysisNavigation({
        browser: { location: { hash: '#ai' }, history: { back: () => assert.fail('No saved origin remains') } },
        currentMatch: () => current,
        openStudy: () => {},
        returnToMatch: () => assert.fail('Do not replace a newly selected route'),
    });
    assert.equal(navigation.open('ai'), true);
    assert.equal(navigation.restore('#saved'), false);
    assert.equal(navigation.restore('#ai'), false);
    assert.equal(navigation.back(), false);
});

test('Reported analysis score uses the same side, mate and decimal policy as Android', () => {
    assert.equal(analysisScore({ ending: 'HORIZON', centipawns: 42 }, 'ro'), '+0,42 · Alb');
    assert.equal(analysisScore({ ending: 'HORIZON', centipawns: -42 }, 'en'), '−0.42 · Black');
    assert.equal(analysisScore({ ending: 'HORIZON', centipawns: 0 }, 'en'), '0.00 · Balanced');
    assert.equal(analysisScore({ ending: 'CHECKMATE', mate: -2 }, 'ro'), 'Negru · Mat în 2');
    assert.equal(analysisScore({ ending: 'FINISHED' }, 'en'), 'AI analysis · Completed game');
});

test('A revealed analysis hint names its moves and opening for screen readers', () => {
    const hint = { move: 'e2e4', number: 1, count: 3, family: { ro: 'Jocul deschis', en: 'Open game' } };
    assert.equal(analysisHintDescription(hint, 'ro'), 'Varianta 1 din 3. e2 la e4. Jocul deschis.');
    assert.equal(analysisHintDescription({ move: 'a7a8n', number: 1, count: 1 }, 'en'), 'Variation 1 of 1. a7 to a8 Knight.');
    assert.equal(analysisHintDescription({ number: 0 }, 'en'), '');
});

async function mountAnalysis(openingState, locale = 'en') {
    class Element {
        constructor(tag) { this.tag = tag; }
        children = [];
        attributes = new Map();
        events = new Map();
        classList = { add() {}, toggle() {} };
        dataset = {};
        style = { setProperty(name, value) { this[name] = value; } };
        width = 328.8;
        getBoundingClientRect() { return { width: this.width }; }
        hidden = false;
        scrollLeft = 0;
        append(...items) {
            this.children.push(...items);
            for (const item of items) if (typeof item === 'object') item.parentElement = this;
        }
        replaceChildren(...items) { this.children = items; }
        setAttribute(name, value) { this.attributes.set(name, value); }
        removeAttribute(name) { this.attributes.delete(name); }
        addEventListener(name, action) { this.events.set(name, action); }
        focus(options) { this.ownerDocument.activeElement = this; this.focusOptions = options; }
        contains(item) { return this === item || this.children.some(child => typeof child === 'object' && child.contains(item)); }
        querySelector() {
            for (const child of this.children) {
                if (typeof child !== 'object') continue;
                if (['input', 'button'].includes(child.tag) && !child.hidden && !child.disabled) return child;
                const match = child.querySelector();
                if (match) return match;
            }
            return null;
        }
    }

    const root = new Element('section');
    const document = {
        events: new Map(),
        addEventListener(name, action) { this.events.set(name, action); },
        createElement(tag) { return Object.assign(new Element(tag), { ownerDocument: document }); },
        createElementNS(namespace, tag) { return Object.assign(new Element(tag), { ownerDocument: document, namespace }); },
    };
    root.ownerDocument = document;
    const commands = [];
    const view = createAnalysisStudy({ root, locale, storage: () => undefined,
        home: () => assert.fail('The study stays open'), board: () => ({ render() {} }),
        call: async (action, { index }) => {
            commands.push(action);
            if (action === 'resume' || action === 'evaluate') return openingState;
            if (action === 'flip') return { ...openingState, blackBelow: !openingState.blackBelow };
            if (action === 'seek') return { ...openingState, ply: index };
            assert.fail('Unexpected analysis fixture action: ' + action);
        },
    });
    await view.open();
    return { root, view, commands, setFrame(value) { openingState = value; } };
}

test('Analysis places evaluation to the left and all history controls in APK order', async () => {
    const evaluation = { ending: 'HORIZON', centipawns: 20, whiteShare: .55 };
    const { root, commands } = await mountAnalysis(frame(1, 1, { blackBelow: true, sideToMove: 'BLACK', history: ['e2e4'], promotions: [], evaluation }));
    const stage = root.children.find(item => item.className === 'analysis-study-stage');
    assert.deepEqual(commands, ['resume'], 'The restored evaluation is displayed without a second request');
    const [top, panel, bottom] = stage.children[0].children;
    const [meter, board] = panel.children;
    assert.equal(meter.attributes.get('role'), 'meter');
    assert.ok(Math.abs(Number(meter.attributes.get('aria-valuenow')) - 55) < 1e-10);
    assert.equal(meter.children[0].style.insetBlockStart, '0');
    assert.equal(board.className, 'analysis-study-board');
    assert.equal(top.children[0].textContent, 'White');
    assert.equal(bottom.children[0].textContent, 'Black to move');

    const toolbar = root.children.find(item => item.className?.includes('analysis-study-toolbar'));
    assert.deepEqual(toolbar.children.filter(item => !item.hidden).map(item => item.attributes.get('aria-label')),
        ['Previous move', 'Move history', 'Next move', 'Jump to latest move', 'Show AI variation']);
    assert.equal(toolbar.children[2].tag, 'nav');
    assert.equal(toolbar.children[2].children[1].attributes.get('aria-current'), 'step');

    const { root: replay, commands: replayCommands } = await mountAnalysis(frame(1, 1, { history: ['e2e4'], promotions: [], preview: {
        kind: 'THEORY', sideToMove: 'BLACK', ply: 0, total: 4, branch: 0,
        branches: ['e7e5', 'c7c5', 'e7e6'], name: { en: 'Italian Game' }, eco: 'C54', idea: { en: 'Control the center' },
    } }));
    assert.deepEqual(replayCommands, ['resume', 'evaluate'], 'A restored position without an evaluation requests one');
    const details = replay.children.find(item => item.className === 'analysis-study-replay-details');
    const replayToolbar = replay.children.find(item => item.className?.includes('analysis-study-toolbar'));
    const variants = replay.children.find(item => item.className === 'analysis-study-variants');
    assert.equal(details.hidden, false);
    assert.equal(variants.attributes.has('data-chess-lines'), true);
    assert.equal(replayToolbar.attributes.has('data-chess-navigation'), true);
    assert.equal(replayToolbar.children[1].dataset.boundary, 'START');
    assert.deepEqual(variants.children.map(item => item.textContent), ['Line 1 · e7 → e5', 'Line 2 · c7 → c5', 'Line 3 · e7 → e6']);
    assert.equal(variants.children[1].attributes.get('aria-label'), 'Line 2 · c7 → c5');
    assert.deepEqual(variants.children.map(item => item.attributes.get('aria-pressed')), [true, false, false]);
    assert.match(details.children[0].textContent, /Control the center/);
    assert.equal(details.children.includes(replayToolbar), false);
    assert.equal(replayToolbar.children[2].hidden, true);
    assert.match(replayToolbar.children[1].textContent, /Step 0 of 4 · e7 → e5/);
});

test('Analysis bulb is a muted outline until a recommendation is revealed', async () => {
    const opening = frame(1, 0, { analysis: true, history: [], promotions: [], hint: { count: 0 } });
    const { root, view, commands, setFrame } = await mountAnalysis(opening);
    const toolbar = root.children.find(item => item.className?.includes('analysis-study-toolbar'));
    const bulb = toolbar.children.at(-1);
    const icon = bulb.children[0];
    assert.equal(icon.tag, 'svg');
    assert.equal(icon.namespace, 'http://www.w3.org/2000/svg');
    assert.equal(icon.attributes.get('aria-hidden'), 'true');
    assert.match(icon.children[0].attributes.get('d'), /M9 18h6/);
    assert.equal(bulb.attributes.get('aria-pressed'), false);
    assert.equal(bulb.attributes.get('aria-label'), 'Show AI variation');
    setFrame({ ...opening, hint: { count: 3, move: 'e2e4', number: 1 } });
    await view.seek(0);
    assert.deepEqual(commands, ['resume', 'evaluate', 'seek'], 'Seeking the same revision does not repeat the evaluation request');
    assert.equal(bulb.attributes.get('aria-pressed'), true);
    assert.equal(bulb.attributes.get('aria-label'), 'Show next AI variation');
});

test('Analysis uses the AI match capture trays at the selected ply and clears them in replay', async () => {
    const rows = (blackBelow, humanCapture, replyCapture) => ({
        top: { side: blackBelow ? 'WHITE' : 'BLACK', pieces: blackBelow ? humanCapture : replyCapture,
            advantage: blackBelow && humanCapture.length && !replyCapture.length ? 1 : 0 },
        bottom: { side: blackBelow ? 'BLACK' : 'WHITE', pieces: blackBelow ? replyCapture : humanCapture,
            advantage: !blackBelow && humanCapture.length && !replyCapture.length ? 1 : 0 },
    });
    const pawn = [{ kind: 'PAWN', count: 1 }];
    const opening = frame(1, 3, { total: 4, blackBelow: false, sideToMove: 'BLACK', analysis: false,
        history: ['e2e4', 'd7d5', 'e4d5', 'd8d5'], promotions: [], captures: rows(false, pawn, []) });
    const { root, view, setFrame } = await mountAnalysis(opening);
    const [top, , bottom] = root.children.find(item => item.className === 'analysis-study-stage').children[0].children;
    assert.equal(top.children[1].attributes.get('aria-hidden'), 'true');
    assert.equal(bottom.children[1].attributes.get('aria-label'), 'White captured pawn · Material +1');

    setFrame({ ...opening, captures: rows(false, pawn, pawn) });
    await view.seek(4);
    assert.equal(top.children[1].attributes.get('aria-label'), 'Black captured pawn');
    assert.equal(bottom.children[1].attributes.get('aria-label'), 'White captured pawn');
    setFrame({ ...opening, blackBelow: true, captures: rows(true, pawn, []) });
    await view.seek(3);
    assert.equal(top.children[1].attributes.get('aria-label'), 'White captured pawn · Material +1');
    assert.equal(bottom.children[1].attributes.get('aria-hidden'), 'true');

    setFrame({ ...opening, preview: { kind: 'THEORY', ply: 0, total: 1, branch: 0, branches: ['e7e5'] } });
    await view.seek(3);
    assert.equal(top.children[1].attributes.get('aria-hidden'), 'true', 'a different replay position must not inherit study captures');
    assert.equal(bottom.children[1].attributes.get('aria-hidden'), 'true');
});

test('Selecting an offscreen analysis move scrolls only the strip in either direction', async () => {
    const { root, view } = await mountAnalysis(frame(1, 0, { analysis: false, total: 3,
        history: ['e2e4', 'e7e5', 'g1f3'], promotions: [] }));
    const toolbar = root.children.find(item => item.className?.includes('analysis-study-toolbar'));
    const strip = toolbar.children.find(item => item.tag === 'nav');
    strip.clientWidth = 100;
    strip.getBoundingClientRect = () => ({ left: 40, right: 140 });
    strip.children.forEach((item, index) => {
        item.getBoundingClientRect = () => ({ left: 40 + index * 60 - strip.scrollLeft, right: 100 + index * 60 - strip.scrollLeft });
    });

    await view.seek(3);
    assert.equal(strip.scrollLeft, 140);
    assert.equal(strip.children[3].attributes.get('aria-current'), 'step');
    assert.equal(strip.children[0].attributes.has('aria-current'), false);
    await view.seek(0);
    assert.equal(strip.scrollLeft, 0);
    assert.equal(strip.children[0].attributes.get('aria-current'), 'step');
    assert.equal(root.scrollLeft, 0);
});

test('Analysis replay captures the source before hiding its meter and keeps the size through stepping', async () => {
    const normal = frame(1, 0, { analysis: false, promotions: [], history: [], sideToMove: 'WHITE' });
    const { root, view, setFrame } = await mountAnalysis(normal);
    const board = root.children.find(item => item.className === 'analysis-study-stage').children[0].children[1].children[1];
    board.width = 315.8;
    const preview = { kind: 'THEORY', ply: 0, total: 2, branch: 0, branches: ['e2e4'], sideToMove: 'WHITE' };
    setFrame({ ...normal, preview });
    await view.seek(0);
    assert.equal(root.style['--replay-board-side'], '315.8px');
    board.width = 560;
    await view.seek(1);
    assert.equal(root.style['--replay-board-side'], '315.8px', 'the preview cannot capture its own enlarged container');
    setFrame(normal);
    await view.seek(0);
    setFrame({ ...normal, preview });
    await view.seek(0);
    assert.equal(root.style['--replay-board-side'], '560px', 'opening again uses the current normal board');
});

test('Analysis options use the shared anchored menu and preserve the board on dismissal in RO and EN', async () => {
    for (const [locale, label] of [['en', 'Analysis board options'], ['ro', 'Opțiunile tablei de analiză']]) {
        const { root, view, commands } = await mountAnalysis(frame(1, 0, {
            analysis: false, promotions: [], history: [], sideToMove: 'WHITE',
        }), locale);
        const header = root.children.find(child => child.className === 'analysis-study-header');
        const menu = header.children.find(child => child.className === 'analysis-study-menu options-anchor');
        const [trigger, panel] = menu.children;
        const board = root.children.find(child => child.className === 'analysis-study-stage');
        assert.equal(trigger.tag, 'button');
        assert.equal(trigger.attributes.get('aria-label'), label);
        assert.equal(trigger.attributes.get('aria-controls'), panel.id);
        assert.equal(panel.hidden, true);
        trigger.events.get('click')();
        assert.equal(panel.hidden, false);
        assert.equal(trigger.attributes.get('aria-expanded'), 'true');
        assert.equal(root.ownerDocument.activeElement, panel.children[0].children[0]);
        let handled = false;
        menu.events.get('keydown')({ key: 'Escape', preventDefault() { handled = true; }, stopPropagation() {} });
        assert.equal(handled, true);
        assert.equal(panel.hidden, true);
        assert.equal(root.ownerDocument.activeElement, trigger);
        assert.deepEqual(trigger.focusOptions, { preventScroll: true });
        assert.deepEqual(commands, ['resume']);
        trigger.events.get('click')();
        panel.children.at(-1).events.get('click')();
        await flush();
        assert.equal(panel.hidden, true);
        assert.equal(root.ownerDocument.activeElement, trigger);
        assert.deepEqual(commands, ['resume', 'flip']);
        assert.equal(root.children.find(child => child.className === 'analysis-study-stage'), board);
        trigger.events.get('click')();
        view.close();
        assert.equal(panel.hidden, true);
    }
});
