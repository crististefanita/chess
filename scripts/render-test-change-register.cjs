const fs = require('node:fs');
const path = require('node:path');

const root = path.join(__dirname, '..');
const source = path.join(root, 'docs', 'testing', 'test-changes.yaml');
const guide = path.join(root, 'docs', 'governance', 'ATF_Test_Changes_Baseline.md');
const begin = '<!-- test-change-register:start -->';
const end = '<!-- test-change-register:end -->';
const fence = '```';
const sha = /^(?:[a-f0-9]{40}|[a-f0-9]{64})$/;
const read = file => fs.readFileSync(file, 'utf8').replace(/\r\n/g, '\n');

function scalar(block, key) {
    const value = new RegExp("^    " + key + ": (.+)$", "m").exec(block)?.[1]?.trim();
    if (!value) return undefined;
    if (value.startsWith("\"") && value.endsWith("\"")) return value.slice(1, -1);
    if (value.startsWith("'") && value.endsWith("'")) return value.slice(1, -1).replaceAll("''", "'");
    return value;
}

function readRegister(yaml) {
    const [header, ...blocks] = yaml.trimEnd().split(/\n(?=  - id: )/);
    if (header !== 'testChanges:' || blocks.length === 0) {
        throw new Error('Expected the Chess testChanges register');
    }

    const ids = new Set();
    const cohorts = new Map();
    const controls = [];
    for (const block of blocks) {
        const id = /^  - id: ([A-Z][A-Z0-9-]+)$/m.exec(block)?.[1];
        const base = scalar(block, "base");
        const from = scalar(block, "from");
        if (!id || ids.has(id) || !base || !sha.test(base) || !from) {
            throw new Error('Expected a unique control ID, full base SHA and exact from path');
        }
        let paths = cohorts.get(base);
        if (!paths) {
            paths = new Map();
            cohorts.set(base, paths);
        }
        if (paths.has(from)) {
            throw new Error('Ambiguous controls for ' + base + ' and ' + from);
        }
        const control = { id, yaml: block.trimEnd() };
        ids.add(id);
        paths.set(from, control);
        controls.push(control);
    }
    return { controls, cohorts };
}

function yamlBlock(controls) {
    return 'testChanges:\n' + controls.map(control => control.yaml).join('\n\n');
}

function disclosure(control) {
    return [
        '<details>',
        '<summary><strong>' + control.id + '</strong></summary>',
        '',
        fence + 'yaml',
        yamlBlock([control]),
        fence,
        '',
        '</details>',
    ].join('\n');
}

function renderGuide(controls, check) {
    const markdown = read(guide);
    const start = markdown.indexOf(begin);
    const stop = markdown.indexOf(end);
    if (start < 0 || stop < start || start !== markdown.lastIndexOf(begin) || stop !== markdown.lastIndexOf(end)) {
        throw new Error('Expected one generated register section');
    }
    const offset = start + begin.length;
    const rendered = '\n\n' + controls.slice(-3).reverse().map(disclosure).join('\n\n') + '\n\n';
    if (check && rendered !== markdown.slice(offset, stop)) {
        throw new Error('The Markdown register is stale. Render it from test-changes.yaml.');
    }
    if (!check && rendered !== markdown.slice(offset, stop)) {
        fs.writeFileSync(guide, markdown.slice(0, offset) + rendered + markdown.slice(stop));
    }
}

const args = process.argv.slice(2);
const { controls, cohorts } = readRegister(read(source));
if (!args.length || (args.length === 1 && args[0] === '--check')) {
    renderGuide(controls, args.length === 1);
    console.log('PASS ' + controls.length + ' controls across ' + cohorts.size + ' Git bases');
} else if (args.length === 1 && args[0] === '--list-bases') {
    console.log('base\tcontrols');
    for (const [base, paths] of cohorts) console.log(base + '\t' + paths.size);
} else if (args[0] === '--base' && sha.test(args[1] ?? '')
        && (args.length === 2 || (args.length === 4 && args[2] === '--path' && args[3]))) {
    const paths = cohorts.get(args[1]);
    const selected = args.length === 2 ? [...(paths?.values() ?? [])] : [paths?.get(args[3])].filter(Boolean);
    if (!selected.length) throw new Error('No recorded control for the requested Git base and path');
    console.log(yamlBlock(selected));
} else {
    throw new Error('Usage: render-test-change-register.cjs [--check | --list-bases | --base SHA [--path PATH]]');
}
