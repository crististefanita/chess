import { readFileSync } from 'node:fs';
import { assert, test } from '../../support/atf-node.mjs';
import { createOpeningFlow, createOpeningStudy, openingComparisonJump, openingControls, pickOpeningTap } from '../../../src/main/web/study-openings.mjs';

const tick = () => new Promise(resolve => setImmediate(resolve));

function fixture(responses, stored = null) {
  const calls = [];
  const checkpoints = [];
  const rendered = [];
  const errors = [];
  const timers = new Map();
  let timer = 0;
  const flow = createOpeningFlow({
    locale: 'ro',
    async call(action, fields) {
      calls.push({ action, ...fields });
      const answer = responses[action];
      if (answer instanceof Error) throw answer;
      if (typeof answer === 'function') return answer(fields);
      return answer;
    },
    read: () => stored,
    save: saved => { checkpoints.push(saved); stored = saved; },
    change: (_, state) => rendered.push(state),
    fail: error => errors.push(error),
    wait: (task, delay) => { timers.set(++timer, { task, delay }); return timer; },
    cancel: id => timers.delete(id),
  });
  return { flow, calls, checkpoints, rendered, errors, timers };
}

test('A learner move schedules exactly one native book reply with its saved position', async () => {
  const pending = { saved: 'lesson:white:move', canAutoReply: true };
  const done = { saved: 'lesson:white:reply', canAutoReply: false };
  const { flow, calls, checkpoints, timers, rendered } = fixture({
    CATALOG: { entries: [{ id: 'italian' }] },
    START: { saved: 'lesson:white:start', canAutoReply: false },
    PLAY: pending, REPLY: done,
  });
  await flow.open();
  await flow.dispatch('START', 'italian', 0);
  await flow.dispatch('PLAY', 'e2e4');
  assert.equal(timers.size, 1);
  const [[id, reply]] = timers;
  assert.equal(reply.delay, 450);
  timers.delete(id);
  reply.task();
  await tick();
  assert.deepEqual(calls.at(-1), { action: 'REPLY', value: '', index: 0, saved: pending.saved, option: 'ro' });
  assert.deepEqual(checkpoints, ['lesson:white:start', pending.saved, done.saved]);
  assert.equal(rendered.at(-1), done);
  assert.equal(timers.size, 0);
});

test('History review and route changes cancel delayed replies without moving the visible board', async () => {
  let establish;
  const { flow, rendered, timers, calls, checkpoints } = fixture({
    CATALOG: { entries: [] },
    RESTORE: { saved: 'black:pending', canAutoReply: true },
    SEEK: { saved: 'black:history', canAutoReply: false },
    FORWARD: () => new Promise(resolve => { establish = resolve; }),
  }, 'black:pending');
  await flow.open();
  flow.visibility(false);
  assert.equal(timers.size, 0);
  flow.visibility(true);
  assert.equal(timers.size, 1);
  await flow.dispatch('SEEK', '', 0);
  assert.equal(timers.size, 0);
  assert.equal(calls.at(-1).saved, 'black:pending');
  const late = flow.dispatch('FORWARD');
  flow.close();
  establish({ saved: 'must-not-overwrite', canAutoReply: true });
  await late;
  assert.equal(rendered.at(-1).saved, 'black:history');
  assert.deepEqual(checkpoints, ['black:history']);
  assert.equal(timers.size, 0);
});

test('An invalid opening checkpoint returns to the catalog without replaying a move', async () => {
  const { flow, checkpoints, rendered, errors, calls } = fixture({
    CATALOG: { entries: [] }, RESTORE: new Error('Invalid checkpoint'),
  }, 'corrupt');
  await flow.open();
  assert.deepEqual(checkpoints, ['']);
  assert.deepEqual(rendered, [null]);
  assert.deepEqual(errors, []);
  assert.deepEqual(calls.map(item => item.action), ['CATALOG', 'RESTORE']);
});

test('Only the taught move can be played by clicking a revealed destination directly', () => {
  const view = { canPlay: true, nextStep: { move: 'e2e4' }, hint: 'PIECE', legal: ['e2e4', 'e2e3', 'g1f3'] };
  assert.deepEqual(pickOpeningTap(view, null, 'f3', 'g1f3'), { selected: null, moves: [] });
  assert.deepEqual(pickOpeningTap(view, null, 'g1'), { selected: 'g1', moves: [] });
  assert.deepEqual(pickOpeningTap(view, 'g1', 'f3'), { selected: 'g1', moves: ['g1f3'] });
  assert.deepEqual(pickOpeningTap(view, null, 'e4', 'e2e4'), { selected: null, moves: ['e2e4'] });
  assert.deepEqual(pickOpeningTap({ ...view, hint: 'SOLUTION' }, null, 'e4'), { selected: null, moves: ['e2e4'] });
  assert.deepEqual(pickOpeningTap({ ...view, canPlay: false }, null, 'e4', 'e2e4'), { selected: null, moves: [] });
});

test('Lesson controls follow native boundaries, pause, review and completion', () => {
  const start = { ply: 0, practicePly: 0, total: 10, phase: 'LEARNER', canPlay: true };
  assert.deepEqual(openingControls(start), { previous: false, next: true, history: false, action: 'THEORY', actionEnabled: true });
  const replying = { ...start, ply: 1, practicePly: 1, phase: 'REPLY', canPlay: false };
  assert.deepEqual(openingControls(replying), { previous: true, next: true, history: true, action: 'THEORY', actionEnabled: false });
  assert.equal(openingControls({ ...replying, replyPaused: true }).action, 'RESUME');
  assert.equal(openingControls({ ...replying, replyPaused: true, reviewing: true }).action, 'REPLAY');
  const complete = { ...start, ply: 10, practicePly: 10, phase: 'COMPLETE', canPlay: false };
  assert.deepEqual(openingControls(complete), { previous: true, next: false, history: true, action: 'RESTART', actionEnabled: true });
});

test('A decisive comparison reaches the exact verified branch and ply', () => {
  const variants = [
    { move: 'e2e4', proof: { addedDefense: false }, frames: [{ lastMove: null }, { lastMove: 'e2e4' }, { lastMove: 'e7e5' }] },
    { move: 'd2d4', proof: { addedDefense: false }, frames: [{ lastMove: null }, { lastMove: 'd2d4' }, { lastMove: 'd7d5' }] },
  ];
  const proof = { branch: 'd2d4', ply: 2, move: 'd7d5' };
  assert.deepEqual(openingComparisonJump(variants, proof), { branch: 1, ply: 2 });
  assert.equal(openingComparisonJump(variants, { ...proof, move: 'e7e5' }), null);
  assert.equal(openingComparisonJump(variants, { ...proof, ply: 0 }), null);
  assert.equal(openingComparisonJump(variants, { ...proof, ply: 3 }), null);
  assert.equal(openingComparisonJump(variants, { ...proof, branch: 'g1f3' }), null);
  assert.equal(openingComparisonJump([variants[0], { ...variants[1], proof: { addedDefense: true } }], proof), null);
  assert.equal(openingComparisonJump([variants[0], { ...variants[1], proof: null }], proof), null);
});

const longPlan = 'Develop the knight with tempo and retain control of the centre.\n'.repeat(7).trim();

async function mountLesson(locale, responses = {}, position = {}) {
  const document = { addEventListener() {}, removeEventListener() {} };
  let sourceWidth = position.sourceWidth ?? 344;
  class Element {
    children = [];
    attributes = new Map();
    dataset = {};
    events = new Map();
    classList = { add() {}, toggle() {} };
    style = { values: new Map(), setProperty(name, value) { this.values.set(name, value); },
      getPropertyValue(name) { return this.values.get(name) ?? ''; }, removeProperty(name) { this.values.delete(name); } };
    isConnected = true;
    open = false;
    #text = '';
    textWrites = 0;
    constructor(tag) { this.tag = tag; }
    getBoundingClientRect() { return { width: sourceWidth }; }
    get textContent() { return this.#text; }
    set textContent(value) { this.#text = value; this.textWrites++; }
    parentNode = null;
    append(...children) {
      for (const child of children) {
        child.remove();
        child.parentNode = this;
        this.children.push(child);
      }
    }
    replaceChildren(...children) {
      for (const child of this.children) child.parentNode = null;
      this.children = [];
      this.append(...children);
    }
    remove() {
      if (!this.parentNode) return;
      this.parentNode.children = this.parentNode.children.filter(child => child !== this);
      this.parentNode = null;
    }
    setAttribute(name, value) { this.attributes.set(name, value); }
    toggleAttribute(name, flag) { if (flag) this.attributes.set(name, ''); else this.attributes.delete(name); }
    addEventListener(name, callback) { this.events.set(name, callback); }
    click() { this.events.get('click')(); }
    focus(options) { this.focusOptions = options; document.activeElement = this; }
    showModal() { this.open = true; this.children.at(-1).focus(); }
    close() { this.open = false; this.events.get('close')(); }
  }
  document.createElement = tag => new Element(tag);
  document.createElementNS = (namespace, tag) => Object.assign(new Element(tag), { namespace });
  document.body = new Element('body');
  document.body.focus();
  const root = new Element('section');
  root.ownerDocument = document;
  function find(className, parent = root) {
    if (parent.className === className) return parent;
    for (const child of parent.children) {
      const found = find(className, child);
      if (found) return found;
    }
  }
  const lesson = { id: 'italian', title: 'Italian Game', ply: 0, practicePly: 0, total: 4,
    phase: 'LEARNER', canPlay: true, learner: 'WHITE', canAutoReply: false, sideToMove: 'WHITE',
    fen: '8/8/8/8/8/8/4P3/8', plan: longPlan, hint: 'NONE', legal: ['e2e3', 'e2e4'], nextStep: { move: 'e2e4', idea: 'Control d5.' }, ...position };
  let tap;
  let hint = 'NONE';
  let state = lesson;
  const calls = [];
  const frames = [];
  const study = createOpeningStudy({
    root, locale, home() {},
    board: (_, onTap) => { tap = onTap; return { render: frame => frames.push(frame) }; },
    async call(action, fields) {
      calls.push({ action, ...fields });
      if (action in responses) return responses[action](fields, state);
      if (action === 'CATALOG') return { entries: [{ ...lesson, eco: 'C50', variation: 'Giuoco Piano', source: '#' }] };
      if (action === 'START') return lesson;
      if (action === 'THEORY') {
        hint = { NONE: 'PIECE', PIECE: 'SOLUTION', SOLUTION: 'NONE' }[state.hint];
        return state = { ...state, hint, hintPiece: 'PAWN' };
      }
      if (action === 'CLEAR_HINT') return state = { ...state, hint: 'NONE', offLine: false };
      if (action === 'AI_TOGGLE') return state = { ...state, aiEnabled: !state.aiEnabled };
      if (action === 'SEEK') return state = { ...state, ply: fields.index, hint: 'NONE' };
      if (action === 'FORWARD') return state = { ...state, ply: state.ply + 1, hint: 'NONE' };
      if (action === 'ANALYZE') return { evaluation: { whiteCentipawns: 22, whiteShare: .55 }, variants: [] };
      assert.fail('Unexpected worker action ' + action);
    },
  });
  await study.open();
  find('opening-card').click();
  find('opening-dialog-actions').children[0].click();
  await tick();
  return { find, document, tap, frames, calls, study, resizeSource: width => { sourceWidth = width; } };
}

for (const [locale, title, hint] of [
  ['en', 'Lesson explanation', 'Try moving the pawn.'],
  ['ro', 'Explicația lecției', 'Încearcă să muți piesa pion.'],
]) {
  test(`${locale.toUpperCase()} long caption opens in full and returns focus without duplicate announcements`, async () => {
    const { find, document, tap } = await mountLesson(locale);
    const caption = find('opening-message');
    assert.deepEqual(find('opening-header').children[1].focusOptions, { preventScroll: true });
    const live = find('opening-message-announcement');
    assert.equal(caption.tag, 'button');
    assert.equal(caption.attributes.get('aria-label'), title);
    assert.equal(caption.attributes.get('aria-haspopup'), 'dialog');
    assert.equal(live.attributes.get('role'), 'status');
    assert.equal(live.textContent, longPlan);
    assert.equal(live.textWrites, 1);

    caption.focus();
    caption.click();
    const dialog = find('opening-dialog');
    assert.ok(dialog.open);
    assert.equal(dialog.children[0].attributes.has('data-chess-header'), true);
    assert.equal(dialog.children[0].children[1].textContent, title);
    assert.equal(find('opening-message-full').textContent, longPlan);
    assert.equal(dialog.children[0].children[0].attributes.get('aria-label'), locale === 'ro' ? 'Închide' : 'Close');
    dialog.children[0].children[0].click();
    assert.equal(document.activeElement, caption);
    assert.deepEqual(caption.focusOptions, { preventScroll: true });
    assert.equal(live.textWrites, 1);

    tap('e2');
    assert.equal(live.textWrites, 1);
    find('opening-actions').children[0].click();
    await tick();
    assert.equal(live.textContent, hint);
    assert.equal(live.textWrites, 2);
  });
}

test('The board and leading evaluation meter share one row before and after enabling analysis', async () => {
  const { find, frames } = await mountLesson('en');
  const row = find('opening-board-row');
  const [meter, board] = row.children;
  const controls = find('opening-actions');
  const [guidance, aiToggle, bulb] = controls.children;
  assert.equal(meter.className, 'opening-evaluation-bar');
  assert.equal(board.className, 'board');
  assert.ok(meter.attributes.has('data-withheld'));
  assert.ok(bulb.attributes.has('data-withheld'));
  assert.equal(guidance.textContent, 'Lesson hint');
  aiToggle.click();
  await tick();
  assert.deepEqual(row.children, [meter, board]);
  assert.equal(meter.attributes.has('data-withheld'), false);
  assert.ok(meter.attributes.has('data-measured'));
  assert.equal(bulb.attributes.has('data-withheld'), false);
  assert.equal(aiToggle.attributes.get('aria-pressed'), 'true');
  guidance.click();
  await tick();
  assert.deepEqual(frames.at(-1).targets, []);
  assert.deepEqual(frames.at(-1).marks, ['e2']);
  guidance.click();
  await tick();
  assert.equal(frames.at(-1).selected, 'e2');
  assert.deepEqual(frames.at(-1).targets, ['e3', 'e4']);
  assert.deepEqual(frames.at(-1).marks, ['e2', 'e4']);
  assert.deepEqual(controls.children, [guidance, aiToggle, bulb]);
  assert.equal(guidance.textContent, 'Hide hint');
  const css = readFileSync(new URL('../../../src/main/web/study-openings.css', import.meta.url), 'utf8');
  assert.match(css, /\.opening-workspace \.opening-actions > button\s*\{[^}]*min-block-size: 48px[^}]*border-radius: 8px/);
  assert.match(css, /\.opening-message-text\s*\{[^}]*block-size: 3lh[^}]*overflow: hidden/);
  assert.match(css, /\.opening-board-row \.square\[data-study-hint\]::before\s*\{[^}]*border-radius: 13%[^}]*#57e0b4[^}]*pointer-events: none/);
  assert.match(css, /inline-size: min\(100%, var\(--play-column\)\)/);
  const lessonCss = css.replace(/\.opening-dialog\[data-opening-replay\]\s*\{[^}]*\}/g, '');
  assert.doesNotMatch(lessonCss, /2 \* var\(--play-room\)|max-inline-size: none/);
  assert.match(css, /--opening-board-side:\s*max\(0px, min\(var\(--play-board-limit\)/);
});

function recommendation(centipawns = 22, moves = ['e2e4', 'e2e3']) {
  return { evaluation: { whiteCentipawns: centipawns, whiteShare: .55 },
    variants: moves.map(move => ({ move, previewMoves: moves, depth: 4, proof: { reason: 'HORIZON' },
      frames: [{ fen: '8/8/8/8/8/8/4P3/8', sideToMove: 'WHITE' }] })) };
}

for (const locale of ['en', 'ro']) {
  test(`${locale.toUpperCase()} score and first recommendation arrive together and the bulb only cycles the completed analysis`, async () => {
    let finish;
    const { find, frames, calls } = await mountLesson(locale, {
      ANALYZE: () => new Promise(resolve => { finish = resolve; }),
    });
    const [, toggle, bulb] = find('opening-actions').children;
    const meter = find('opening-evaluation-bar');
    const assessment = find('opening-assessment');
    toggle.click();
    await tick();
    const [icon] = bulb.children;
    assert.equal(icon.tag, 'svg');
    assert.equal(icon.namespace, 'http://www.w3.org/2000/svg');
    assert.equal(icon.attributes.get('aria-hidden'), 'true');
    assert.equal(bulb.className, 'opening-ai-hint review-icon');
    const sharedIcon = readFileSync(new URL('../../../src/main/web/index.html', import.meta.url), 'utf8')
      .match(/id="match-inline-hint"[^]*?<path d="([^"]+)"/)[1];
    assert.equal(icon.children[0].attributes.get('d'), sharedIcon);
    const colors = readFileSync(new URL('../../../src/main/web/study-openings.css', import.meta.url), 'utf8');
    const matchColors = readFileSync(new URL('../../../src/main/web/game-review.css', import.meta.url), 'utf8');
    const activeColor = matchColors.match(/#match-inline-hint\[aria-pressed="true"\]\s*\{\s*color:\s*([^;]+)/)[1];
    assert.equal(colors.match(/\.opening-ai-hint\[aria-pressed="true"\]\s*\{\s*color:\s*([^;]+)/)[1], activeColor);
    assert.equal(bulb.disabled, true);
    assert.equal(meter.attributes.has('data-measured'), false);
    assert.equal(assessment.disabled, true);
    finish(recommendation());
    await tick();
    assert.equal(meter.attributes.has('data-measured'), true);
    assert.equal(assessment.disabled, false);
    assert.match(assessment.textContent, /1\/2 · e2 → e4/);
    assert.deepEqual(frames.at(-1).marks, ['e2', 'e4']);
    assert.equal(bulb.attributes.get('aria-label'), locale === 'ro' ? 'Arată următoarea variantă' : 'Show next best move');
    assessment.click();
    assert.equal(find('opening-dialog').open, true);
    find('opening-dialog').children[0].children[0].click();
    bulb.click();
    await tick();
    assert.match(assessment.textContent, /2\/2 · e2 → e3/);
    assert.deepEqual(frames.at(-1).marks, ['e2', 'e3']);
    assert.match(assessment.textContent, locale === 'ro' ? /\+0,22/ : /\+0\.22/);
    assert.equal(calls.filter(call => call.action === 'ANALYZE').length, 1);
  });
}

test('Hiding and showing AI preserves the completed recommendation and does not search again', async () => {
  const { find, calls, frames } = await mountLesson('en', { ANALYZE: async () => recommendation() });
  const [, toggle, bulb] = find('opening-actions').children;
  toggle.click(); await tick();
  bulb.click(); await tick();
  toggle.click(); await tick();
  assert.equal(find('opening-assessment').attributes.has('data-withheld'), true);
  assert.deepEqual(frames.at(-1).marks, []);
  toggle.click(); await tick();
  assert.match(find('opening-assessment').textContent, /2\/2 · e2 → e3/);
  assert.equal(calls.filter(call => call.action === 'ANALYZE').length, 1);
});

test('A replaced frame and a closed lesson reject late analysis even after returning to the same position', async () => {
  const pending = [];
  const { find, study, calls, frames } = await mountLesson('en', {
    ANALYZE: () => new Promise(resolve => pending.push(resolve)),
  });
  const [, toggle] = find('opening-actions').children;
  const [previous, , next] = find('opening-navigation').children;
  toggle.click(); await tick();
  next.click(); await tick();
  previous.click(); await tick();
  pending[0](recommendation(900)); await tick();
  assert.equal(find('opening-evaluation-bar').attributes.has('data-measured'), false);
  pending[1](recommendation(800)); await tick();
  assert.equal(find('opening-evaluation-bar').attributes.has('data-measured'), false);
  pending[2](recommendation(33)); await tick();
  assert.match(find('opening-assessment').textContent, /\+0\.33/);
  next.click(); await tick();
  assert.equal(calls.filter(call => call.action === 'ANALYZE').length, 4);
  study.close();
  const before = [find('opening-assessment').textContent, frames.length];
  pending[3](recommendation(700)); await tick();
  assert.deepEqual([find('opening-assessment').textContent, frames.length], before);
});

test('One in-flight analysis survives visibility toggles while lesson guidance retains its own cue', async () => {
  let finish;
  const { find, calls, frames } = await mountLesson('en', { ANALYZE: () => new Promise(resolve => { finish = resolve; }) });
  const [guidance, toggle, bulb] = find('opening-actions').children;
  toggle.click(); await tick();
  toggle.click(); await tick();
  guidance.click(); await tick();
  finish(recommendation()); await tick();
  assert.deepEqual(frames.at(-1).marks, ['e2']);
  toggle.click(); await tick();
  assert.deepEqual(frames.at(-1).marks, ['e2']);
  assert.match(find('opening-assessment').textContent, /1\/2 · e2 → e4/);
  bulb.click(); await tick();
  assert.deepEqual(frames.at(-1).marks, ['e2', 'e3']);
  assert.equal(calls.filter(call => call.action === 'ANALYZE').length, 1);
});

test('An empty or failed analysis cannot keep a stale recommendation and a failed request can be retried', async () => {
  let attempt = 0;
  const { find, calls } = await mountLesson('en', { ANALYZE: async () => {
    if (++attempt === 1) throw new Error('worker unavailable');
    return { evaluation: null, variants: [] };
  } });
  const [, toggle, bulb] = find('opening-actions').children;
  toggle.click(); await tick();
  assert.equal(bulb.disabled, true);
  assert.equal(find('opening-assessment').disabled, true);
  toggle.click(); await tick();
  toggle.click(); await tick();
  assert.equal(calls.filter(call => call.action === 'ANALYZE').length, 2);
  assert.equal(bulb.disabled, true);
  assert.equal(find('opening-assessment').disabled, true);
  assert.equal(find('opening-evaluation-bar').attributes.has('data-measured'), false);
});

for (const locale of ['en', 'ro']) {
  test(`${locale.toUpperCase()} reference score, white delta and source stay together while cycling cached continuations`, async () => {
    const measured = { ...recommendation(32), reference: { engine: 'Stockfish 19', depth: 16, deltaWhiteCentipawns: -5 } };
    const { find, calls } = await mountLesson(locale, { ANALYZE: async () => measured });
    const [, toggle, bulb] = find('opening-actions').children;
    toggle.click(); await tick();
    const assessment = find('opening-assessment');
    assert.match(assessment.textContent, locale === 'ro' ? /Ref\. Δ −0,05/ : /Ref\. Δ −0\.05/);
    assert.match(assessment.title, /Stockfish 19.*16/);
    bulb.click(); await tick();
    assert.match(assessment.textContent, /2\/2/);
    assert.match(assessment.textContent, locale === 'ro' ? /\+0,32/ : /\+0\.32/);
    assert.equal(calls.filter(row => row.action === 'ANALYZE').length, 1);
  });
}

for (const locale of ['en', 'ro']) {
  test(`${locale.toUpperCase()} replay separates the recorded White delta from a native Black estimate`, async () => {
    const fen = '4k3/4p3/8/8/8/8/8/4K3';
    const cached = { ...recommendation(32, ['e7e5']),
      reference: { engine: 'Stockfish 19', depth: 16, deltaWhiteCentipawns: -5 } };
    cached.variants[0].frames = [{ fen, sideToMove: 'BLACK' },
      { fen: '4k3/8/8/4p3/8/8/8/4K3', sideToMove: 'WHITE', lastMove: 'e7e5' }];
    cached.variants[0].proof = { reason: 'ESTIMATE', estimate: { initial: 12, end: 65, change: 53 } };
    const position = { fen, learner: 'BLACK', sideToMove: 'BLACK', legal: ['e7e5'], nextStep: { move: 'e7e5' } };
    const lesson = await mountLesson(locale, { ANALYZE: async () => cached }, position);
    lesson.find('opening-actions').children[1].click(); await tick();
    const assessment = lesson.find('opening-assessment');
    assert.match(assessment.textContent, locale === 'ro' ? /Ref\. Δ −0,05/ : /Ref\. Δ −0\.05/);
    assessment.click();
    assert.match(lesson.find('opening-replay-source').textContent, /Stockfish 19.*16/);
    const estimate = lesson.find('opening-replay-estimate');
    assert.equal(estimate.hidden, false);
    assert.equal(estimate.textContent, locale === 'ro'
      ? 'Estimare statică nativă pentru negru · +0,12 → +0,65 · Diferență +0,53'
      : 'Native static estimate for Black · +0.12 → +0.65 · Change +0.53');
    assert.doesNotMatch(estimate.textContent, /Stockfish|Ref\. Δ/);
    assert.equal(lesson.calls.filter(call => call.action === 'ANALYZE').length, 1);

    const live = { ...cached, reference: null,
      variants: cached.variants.map(variant => ({ ...variant, proof: null })),
      evaluation: { ...cached.evaluation, engine: { providerID: 'stockfish-19-lite' } } };
    const observed = await mountLesson(locale, { ANALYZE: async () => live }, position);
    observed.find('opening-actions').children[1].click(); await tick();
    observed.find('opening-assessment').click();
    assert.match(observed.find('opening-replay-source').textContent, /Stockfish 19 Lite/);
    assert.equal(observed.find('opening-replay-estimate').hidden, true);
    assert.equal(observed.find('opening-replay-estimate').textContent, '');
    const dialog = observed.find('opening-dialog');
    const tabs = observed.find('opening-dialog-actions', dialog);
    const [, status, next] = observed.find('opening-navigation', dialog).children;
    assert.equal(tabs.children[0].attributes.get('aria-pressed'), 'true');
    assert.equal(dialog.children.some(child => child.tag === 'button'), false);
    next.click();
    assert.match(status.textContent, /1 \/ 1/);
    assert.equal(next.disabled, true);
  });
}

for (const locale of ['en', 'ro']) for (const count of [1, 2, 3]) {
  test(`${locale.toUpperCase()} cached replay exposes ${count} selectable lines and preserves branch cursors`, async () => {
    const initial = 'rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR';
    const candidates = [
      ['e2e4', 'rnbqkbnr/pppppppp/8/8/4P3/8/PPPP1PPP/RNBQKBNR', 'rnbqkbnr/1ppppppp/p7/8/4P3/8/PPPP1PPP/RNBQKBNR'],
      ['d2d4', 'rnbqkbnr/pppppppp/8/8/3P4/8/PPP1PPPP/RNBQKBNR', 'rnbqkbnr/1ppppppp/p7/8/3P4/8/PPP1PPPP/RNBQKBNR'],
      ['g1f3', 'rnbqkbnr/pppppppp/8/8/8/5N2/PPPPPPPP/RNBQKB1R', 'rnbqkbnr/1ppppppp/p7/8/8/5N2/PPPPPPPP/RNBQKB1R'],
    ].slice(0, count);
    const roots = candidates.map(candidate => candidate[0]);
    const response = { evaluation: { whiteCentipawns: 32, whiteShare: .55 },
      reference: { engine: 'Stockfish 19', depth: 16, deltaWhiteCentipawns: 0 },
      variants: candidates.map(([move, first, second]) => ({ move, previewMoves: roots, depth: 16,
        proof: { reason: 'ESTIMATE', addedDefense: false },
        frames: [{ fen: initial, sideToMove: 'WHITE' }, { fen: first, sideToMove: 'BLACK', lastMove: move },
          { fen: second, sideToMove: 'WHITE', lastMove: 'a7a6' }] })) };
    const { find, calls, frames } = await mountLesson(locale, { ANALYZE: async () => response }, { fen: initial, legal: roots });
    const [, toggle, bulb] = find('opening-actions').children;
    toggle.click(); await tick();
    if (count > 1) bulb.click();
    find('opening-assessment').click();
    const dialog = find('opening-dialog');
    const tabs = find('opening-dialog-actions', dialog);
    const navigation = find('opening-navigation', dialog);
    const [earlier, status, later] = navigation.children;
    assert.equal(dialog.open, true);
    assert.equal(tabs.attributes.has('data-chess-lines'), true);
    assert.equal(tabs.children.length, count);
    assert.equal(tabs.hidden, count === 1);
    const pressed = () => tabs.children.map(tab => tab.attributes.get('aria-pressed') === 'true');
    assert.deepEqual(pressed(), roots.map((_, index) => index === (count > 1 ? 1 : 0)));
    for (let index = 0; index < count; index++) {
      tabs.children[index].click();
      assert.deepEqual(pressed(), roots.map((_, branch) => branch === index));
      assert.match(tabs.children[index].textContent, new RegExp('^' + (index + 1) + ' · '));
      assert.deepEqual(frames.at(-1).marks, [roots[index].slice(0, 2), roots[index].slice(2, 4)]);
      assert.match(status.textContent, /0 \/ 2/);
    }
    const selected = count - 1;
    later.click();
    assert.match(status.textContent, /1 \/ 2/);
    assert.equal(earlier.disabled, false);
    if (count > 1) {
      tabs.children[0].click(); assert.match(status.textContent, /0 \/ 2/);
      tabs.children[selected].click(); assert.match(status.textContent, /1 \/ 2/);
    }
    earlier.click(); assert.match(status.textContent, /0 \/ 2/);
    assert.equal(earlier.disabled, true);
    dialog.children[0].children[0].click();
    assert.equal(dialog.open, false);
    assert.equal(calls.filter(call => call.action === 'ANALYZE').length, 1);
    assert.equal(calls.some(call => ['PLAY', 'REPLY', 'SEEK'].includes(call.action)), false);
  });
}

for (const [locale, action] of [
  ['en', 'Show this move on the board.'],
  ['ro', 'Arată această mutare pe tablă.'],
]) {
  test(`${locale.toUpperCase()} replay mounts a named action only for a verified comparison jump`, async () => {
    const fen = '4k3/8/8/8/8/3p4/4P3/4K3';
    const response = recommendation(22, ['e2e4', 'e2d3']);
    const [main, capture] = response.variants;
    main.frames = [{ fen, sideToMove: 'WHITE' },
      { fen: '4k3/8/8/8/4P3/3p4/8/4K3', sideToMove: 'BLACK', lastMove: 'e2e4' }];
    capture.frames = [{ fen, sideToMove: 'WHITE' },
      { fen: '4k3/8/8/8/8/3P4/8/4K3', sideToMove: 'BLACK', lastMove: 'e2d3' }];
    main.decisive = { branch: 'e2d3', ply: 1, move: 'e2d3', piece: 'PAWN', reason: 'CAPTURE' };
    capture.decisive = { ...main.decisive, ply: 2 };
    const { find, document, frames } = await mountLesson(locale, { ANALYZE: async () => response },
      { fen, legal: ['e2e4', 'e2d3'] });
    find('opening-actions').children[1].click(); await tick();
    find('opening-assessment').click();
    const dialog = find('opening-dialog');
    const tabs = find('opening-dialog-actions', dialog).children;
    const [, status] = find('opening-navigation', dialog).children;
    const actions = () => dialog.children.filter(child => child.tag === 'button');
    assert.equal(actions().length, 1, 'a verified comparison exposes exactly one jump');
    const [jump] = actions();
    assert.ok(jump.textContent.trim(), 'the comparison has a visible label');
    assert.equal(jump.attributes.get('aria-label'), jump.textContent + ' ' + action);
    tabs[1].click();
    assert.deepEqual(actions(), [], 'an invalid ply leaves no action in the dialog');
    tabs[0].click();
    assert.deepEqual(actions(), [jump], 'returning to the verified line restores one action');
    jump.click();
    assert.match(status.textContent, /1 \/ 1/);
    assert.equal(document.activeElement, status);
    assert.equal(frames.at(-1).lastMove, 'e2d3');
    assert.deepEqual(actions(), [], 'jumping to a branch without a verified action removes the old control');
  });
}

test('A wide lesson fits its two control rows inside the reference board height budget', () => {
  const css = readFileSync(new URL('../../../src/main/web/study-openings.css', import.meta.url), 'utf8');
  assert.match(css, /@media \(min-width: 760px\) and \(min-height: 600px\)\s*\{\s*\.opening-controls\s*\{([^}]+)\}/);
  const chrome = css.match(/@media \(min-width: 760px\) and \(min-height: 600px\)\s*\{\s*\.opening-controls\s*\{([^}]+)\}/)[1];
  assert.match(chrome, /grid-template-columns: repeat\(2, minmax\(0, 1fr\)\)/);
  assert.match(chrome, /grid-template-rows: 44px var\(--chess-control-size\)/);
  assert.match(chrome, /gap: 4px 8px/);
  assert.match(chrome, /padding-block: 0/);
  assert.match(css, /\.opening-controls > \.opening-actions\s*\{[^}]*grid-column: 1 \/ -1;[^}]*grid-row: 2/);
  assert.match(css, /\.opening-controls > \.opening-assessment\s*\{[^}]*grid-column: 2;[^}]*grid-row: 1/);
  const budget = 720 - 20 - 2 * 48 - 2 * 21.6 - 460.8;
  assert.ok(44 + 4 + 48 <= budget, 'all first- and second-row targets fit below the full reference board');
});

test('Three cached hint selectors stay in one row inside the source-sized replay window', async () => {
  const css = readFileSync(new URL('../../../src/main/web/study-openings.css', import.meta.url), 'utf8');
  const shared = readFileSync(new URL('../../../src/main/web/chess-controls.css', import.meta.url), 'utf8');
  assert.match(css, /\.opening-dialog\[data-opening-replay\] \.opening-dialog-actions\[data-chess-lines\]\s*\{[^}]*flex-flow:\s*row nowrap/);
  assert.match(css, /\.opening-dialog\[data-opening-replay\] \.opening-dialog-actions\[data-chess-lines\]\s*>\s*button\s*\{[^}]*flex:\s*1 1 0;[^}]*min-inline-size:\s*0;[^}]*text-overflow:\s*ellipsis;[^}]*white-space:\s*nowrap/);
  assert.match(css, /\.opening-dialog\[data-opening-replay\] \.opening-dialog-actions\[data-chess-lines\]\s*>\s*button\s*\{[^}]*min-block-size:\s*var\(--chess-control-size\)/);
  assert.match(shared, /--chess-control-size:\s*48px;/);
  assert.match(shared, /\[data-chess-lines\]\s*\{\s*flex-wrap:\s*wrap;\s*\}/,
    'unrelated line collections keep their existing wrapping policy');
  for (const width of [288, 344, 468, 592]) {
    const gap = 8;
    const tabWidth = (width - 2 * gap) / 3;
    assert.ok(tabWidth >= 48, `three accessible tabs fit across a ${width}px replay board (${tabWidth}px each)`);
  }
});

for (const locale of ['en', 'ro']) {
  test(`${locale.toUpperCase()} replay captures the source width once and leaves ordinary dialogs at their original size`, async () => {
    for (const width of [288, 344, 468, 592]) {
      const response = recommendation();
      response.variants.forEach(variant => variant.frames.push({ fen: '8/8/8/8/4P3/8/8/8', sideToMove: 'BLACK', lastMove: variant.move }));
      const { find, resizeSource, calls, document } = await mountLesson(locale, { ANALYZE: async () => response }, { sourceWidth: width });
      find('opening-actions').children[1].click(); await tick();
      const opener = find('opening-assessment');
      opener.focus();
      opener.click();
      const dialog = find('opening-dialog');
      assert.equal(dialog.attributes.has('data-opening-replay'), true);
      assert.equal(dialog.style.getPropertyValue('--replay-board-side'), width + 'px');
      resizeSource(width + 20);
      find('opening-navigation', dialog).children[2].click();
      find('opening-dialog-actions', dialog).children[1].click();
      assert.equal(dialog.style.getPropertyValue('--replay-board-side'), width + 'px');
      dialog.children[0].children[0].click();
      assert.equal(document.activeElement, opener);
      assert.deepEqual(opener.focusOptions, { preventScroll: true });
      find('opening-message').click();
      assert.equal(dialog.attributes.has('data-opening-replay'), false);
      assert.equal(dialog.style.getPropertyValue('--replay-board-side'), '');
      dialog.children[0].children[0].click();
      find('opening-assessment').click();
      assert.equal(dialog.style.getPropertyValue('--replay-board-side'), (width + 20) + 'px');
      assert.equal(calls.filter(call => call.action === 'ANALYZE').length, 1);
    }
    const css = readFileSync(new URL('../../../src/main/web/study-openings.css', import.meta.url), 'utf8');
    const replay = css.match(/\.opening-dialog\[data-opening-replay\]\s*\{([^}]+)\}/)[1];
    assert.match(replay, /min\(var\(--replay-board-side, var\(--play-board-limit\)\), var\(--play-board-limit\)\)/);
    assert.match(replay, /2 \* var\(--opening-replay-padding\) \+ 2px/);
    assert.match(replay, /max-inline-size: none/);
    assert.match(replay, /calc\(100% - \.5rem\)/);
    assert.doesNotMatch(replay, /30rem|27rem/);
    assert.match(css, /\.opening-dialog\s*\{[^}]*inline-size: min\(30rem,/);
  });
}
