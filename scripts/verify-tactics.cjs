const fs = require('node:fs');
const { createHash } = require('node:crypto');
const { resolve } = require('node:path');

const [modulePath, catalog, proof] = process.argv.slice(2);
if (!modulePath || !catalog) throw Error('Usage: node verify-tactics.cjs <chess.js 1.4.0> <catalog> [proof]');
const { Chess } = require(resolve(modulePath));
const values = { p: 100, n: 320, b: 330, r: 500, q: 900, k: 0 };
const mate = 100000;
const lessons = new Set(['FORK', 'DEFLECTION', 'PIN', 'INTERMEZZO', 'CLEARANCE', 'DISCOVERY', 'PROMOTION',
  'REMOVE_DEFENDER', 'DEFENSE', 'QUIET_THREAT', 'XRAY', 'SKEWER', 'SACRIFICE', 'TRAPPED_PIECE']);

function material(board, side = board.turn()) {
  return board._board.reduce((total, piece) =>
    piece ? total + (piece.color === side ? 1 : -1) * values[piece.type] : total, 0);
}

// chess.js 1.4.0 raw legal moves avoid SAN formatting at every node of the exhaustive tree.
function after(board, move, visit) {
  board._makeMove(move);
  try { return visit(); } finally { board._undoMove(); }
}

function score(board, remaining, distance, alpha, beta) {
  const moves = board._moves();
  if (!moves.length) return board.isCheck() ? distance - mate : 0;
  if (!remaining) return material(board);
  let best = -Infinity;
  for (const move of moves) {
    best = Math.max(best, after(board, move, () => -score(board, remaining - 1, distance + 1, -beta, -alpha)));
    if (best >= beta) return best;
    alpha = Math.max(alpha, best);
  }
  return best;
}

function verify(id, fen, solution) {
  const board = new Chess(fen);
  const moves = board.moves({ verbose: true });
  if (moves.some(move => move.san.endsWith('#'))) throw Error(id + ' has an immediate mate');
  const ranked = moves.map(move => {
    board.move(move);
    try { return { move: move.lan, score: -score(board, 2, 1, -Infinity, Infinity) }; } finally { board.undo(); }
  }).sort((a, b) => b.score - a.score);
  const [best, next] = ranked;
  const gain = best.score - material(board);
  if (best.move !== solution || best.score === next.score || Math.abs(best.score) >= mate - 3 || gain < 200) {
    throw Error(id + ' does not have the expected unique material-winning solution');
  }
  return id + ' ' + solution + ' ' + gain + '\n';
}

function verifyPayoff(id, fen, solution, payoff, lesson) {
  if (lesson && !lessons.has(lesson)) throw Error(id + ' has an unknown lesson');
  if (!payoff) return;
  const board = new Chess(fen);
  const side = board.turn();
  const opening = material(board, side);
  const line = payoff.split(' ');
  if (line.length < 3 || line.length % 2 === 0 || line[0] !== solution) throw Error(id + ' has an invalid payoff line');
  for (const move of line) {
    try { board.move(move); } catch (error) { throw Error(id + ' has an illegal payoff move ' + move, { cause: error }); }
  }
  const replies = board._moves();
  if (!replies.length || material(board, side) - opening < 200
      || replies.some(reply => after(board, reply, () => !board._moves().length || material(board, side) - opening < 200))) {
    throw Error(id + ' does not demonstrate a material gain of two pawns after immediate replies');
  }
}

function verifyContinuations(id, fen, solution, payoff, continuations) {
  if (!continuations) return;
  const reference = (payoff ?? solution).split(' ');
  const goal = new Chess(fen);
  const side = goal.turn();
  const opening = material(goal, side);
  for (const move of reference) goal.move(move);
  const target = material(goal, side);
  const ids = new Set();
  const entries = new Set();
  for (const route of continuations.slice(1).split(/\n(?=      - id: )/)) {
    const [label, from, marker, ...lines] = route.split('\n');
    const name = /^      - id: ([a-z][a-z0-9-]*)$/.exec(label)?.[1];
    const stage = Number(/^        from-stage: ([1-9][0-9]*)$/.exec(from)?.[1]) - 1;
    if (!name || ids.has(name) || !Number.isInteger(stage) || stage * 2 >= reference.length || marker !== '        moves: >-'
        || !lines.every(line => /^ {10}[a-h][1-8][a-h][1-8][qrbn]?(?: [a-h][1-8][a-h][1-8][qrbn]?)*$/.test(line))) {
      throw Error(id + ' has an invalid continuation');
    }
    const moves = lines.map(line => line.trim()).join(' ').split(' ');
    const entry = `${stage}:${moves[0]}`;
    if (moves.length < 3 || moves.length % 2 === 0 || moves[0] === reference[stage * 2] || entries.has(entry)) {
      throw Error(id + ' has an invalid or repeated continuation entry');
    }
    ids.add(name);
    entries.add(entry);
    const board = new Chess(fen);
    for (const move of [...reference.slice(0, stage * 2), ...moves]) board.move(move);
    const replies = board._moves();
    if (target <= opening || material(board, side) < target || !replies.length
        || !replies.every(reply => after(board, reply, () => holdsGain(board, side, target)))) {
      throw Error(id + ' does not secure the material payoff on continuation ' + name);
    }
  }
}

function holdsGain(board, side, target) {
  const moves = board._moves();
  if (material(board, side) >= target && moves.length) return true;
  return moves.some(move => after(board, move, () => {
    const replies = board._moves();
    return material(board, side) >= target && replies.length && replies.every(reply =>
      after(board, reply, () => material(board, side) >= target && board._moves().length));
  }));
}

const source = fs.readFileSync(catalog, 'utf8').replaceAll('\r\n', '\n').replace(/^[ \t]*#[^\n]*(?:\n|$)/gm, '');
const rows = [...source.matchAll(/^  - id: ((?:tactic|training|holdout|root|intermezzo|reply|challenge|newcase|pvcase|attack|pressure|promotion|drillcheck)-[0-9]{3})\n    fen: "([^"\n]+)"\n    solution: ([a-h][1-8][a-h][1-8][qrbn]?)\n    difficulty: [1-9][0-9]*(?:\n    payoff-line: ([^\n]+))?(?:\n    lesson: ([^\n]+))?(?:\n    continuations:((?:\n {6,}\S[^\n]*)+))?(?!\n {4}\S)$/gm)];
if (!rows.length || rows.length !== (source.match(/^  - id:/gm) || []).length) throw Error('Malformed tactics catalog');
rows.sort(([, a], [, b]) => a.localeCompare(b));
for (const [, id, fen, solution, payoff, lesson, continuations] of rows) {
  verifyPayoff(id, fen, solution, payoff, lesson);
  verifyContinuations(id, fen, solution, payoff, continuations);
}
const hash = createHash('sha256').update(rows.map(([, id, fen, solution]) => verify(id, fen, solution)).join('')).digest('hex');
if (proof && fs.readFileSync(proof, 'utf8').trim() !== hash) throw Error('Tactics proof fingerprint changed');
console.log('Verified payoff lines: ' + rows.filter(row => row[4]).length);
console.log(`Verified ${rows.length} unique material-winning tactics.\n${hash}`);
