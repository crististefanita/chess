const fs = require('node:fs');
const path = require('node:path');

const root = path.join(__dirname, '..');
const source = path.join(root, 'docs', 'testing', 'test-changes.yaml');
const guide = path.join(root, 'docs', 'governance', 'ATF_Test_Changes_Baseline.md');
const begin = '<!-- test-change-register:start -->';
const end = '<!-- test-change-register:end -->';
const fence = '```';
const read = file => fs.readFileSync(file, 'utf8').replace(/\r\n/g, '\n');

function disclosure(title, entries) {
    return [
        '<details>',
        '<summary><strong>' + title + '</strong></summary>',
        '',
        fence + 'yaml',
        'testChanges:',
        entries.join('\n\n'),
        fence,
        '',
        '</details>',
    ].join('\n');
}

const mode = process.argv[2];
if (process.argv.length > 3 || (mode !== undefined && mode !== '--check')) {
    throw new Error('Usage: node scripts/render-test-change-register.cjs [--check]');
}
const [header, ...blocks] = read(source).trimEnd().split(/\n(?=  - id: )/);
const entries = blocks.map(block => block.trimEnd());
const ids = entries.map(entry => /^  - id: ([A-Z][A-Z0-9-]+)\n/.exec(entry)?.[1]);
if (header !== 'testChanges:' || entries.length === 0 || ids.includes(undefined) || new Set(ids).size !== entries.length) {
    throw new Error('Expected the Chess testChanges register with unique control IDs');
}

const markdown = read(guide);
const [prefix, tail] = markdown.split(begin);
const [old, suffix] = tail?.split(end) ?? [];
if (markdown.split(begin).length !== 2 || tail?.split(end).length !== 2) {
    throw new Error('Expected one generated register section');
}
const historyTitle = markdown.startsWith('# Registrul ') ? 'Controale anterioare' : 'Earlier controls';
const recent = entries.slice(-3).map((entry, index) => disclosure(ids.slice(-3)[index], [entry])).reverse();
const earlier = entries.slice(0, -3);
const sections = earlier.length ? [...recent, disclosure(historyTitle, earlier)] : recent;
const rendered = '\n\n' + sections.join('\n\n') + '\n\n';

if (mode === '--check') {
    if (rendered !== old) throw new Error('The Markdown register is stale. Render it from test-changes.yaml.');
} else if (rendered !== old) {
    fs.writeFileSync(guide, prefix + begin + rendered + end + suffix);
}
console.log('PASS ' + entries.length + ' controls from docs/testing/test-changes.yaml');
