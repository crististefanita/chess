import {assert, test} from '../support/atf-node.mjs';
import {deployPages} from '../../scripts/deploy-pages.mjs';
function fixture(overrides={}) {
    const calls=[], outputs=[], waits=[];
    let elapsed = 0;
    const artifact={id:123, name:'github-pages', expired:false, workflow_run:{id:456}, ...overrides.artifact};
    const created={id:'deployment-1',page_url:'https://example.github.io/chess/',...overrides.created};
    const states=[...(overrides.states??['deployment_in_progress','succeed'])];
    const artifactFailures = [...(overrides.artifactFailures ?? [])];
    const github={rest:{actions:{getArtifact:async input=>{
        calls.push(['artifact',input]);
        if (overrides.artifactError) throw new Error(overrides.artifactError);
        const status = artifactFailures.shift();
        if (status) throw Object.assign(new Error('private artifact response'), { status });
        return {data:artifact};
    }}},
        request:async (route,input)=>{
            calls.push([route,input]);
            if (route === 'POST /repos/{owner}/{repo}/pages/deployments') {
                if (overrides.createError) throw new Error(overrides.createError);
                return {data:created};
            }
            if (route.startsWith('GET ')) {
                if (overrides.pollError && states.length === 1) throw new Error(overrides.pollError);
                return {data:{status:states.length>1?states.shift():states[0]}};
            }
            if (overrides.cancelError) throw new Error(overrides.cancelError);
            return {data:{}};
        }};
    const core={getIDToken:async()=>{calls.push(['OIDC']);return 'test-only-token'},setOutput:(...v)=>outputs.push(v)};
    const context = {repo:{owner:'example',repo:'chess'},runId:456,sha:'a'.repeat(40)};
    const execute = () => deployPages({github, core, context, uploadId:overrides.receipt??'123',
        now: () => elapsed, pause: async milliseconds => { waits.push(milliseconds); elapsed += milliseconds; }});
    return {calls,outputs,waits,execute};
}

test('Pages deploys the exact current upload with OIDC and waits for confirmed success', async()=>{
    const f=fixture();await f.execute();
    assert.deepEqual(f.calls[0],['artifact',{owner:'example',repo:'chess',artifact_id:123}]);
    const post=f.calls.find(([route])=>route==='POST /repos/{owner}/{repo}/pages/deployments');
    assert.deepEqual(post[1],{owner:'example',repo:'chess',artifact_id:123,pages_build_version:'a'.repeat(40),oidc_token:'test-only-token'});
    assert.equal(f.calls.filter(([route])=>route.startsWith('GET ')).length,2);
    assert.deepEqual(f.waits,[5000]);
    assert.deepEqual(f.outputs,[['page_url','https://example.github.io/chess/']]);
    assert.equal(f.calls.some(([route])=>/list|cancel/.test(route)),false);
});

test('Pages waits for the exact upload to appear in the REST index', async () => {
    const f = fixture({ artifactFailures: [404, 503], states: ['succeed'] });
    await f.execute();
    const expected = ['artifact', { owner: 'example', repo: 'chess', artifact_id: 123 }];
    assert.deepEqual(f.calls.slice(0, 3), [expected, expected, expected]);
    assert.deepEqual(f.waits, [1000, 2000]);
    assert.equal(f.calls[3][0], 'OIDC');
    assert.deepEqual(f.outputs, [['page_url', 'https://example.github.io/chess/']]);
});

test('Artifact lookup retries are bounded and access failures stop immediately', async () => {
    const initialDenied = fixture({ artifactFailures: [403] });
    await assert.rejects(initialDenied.execute(), { message: 'Pages artifact lookup failed (HTTP 403)' });
    assert.equal(initialDenied.calls.length, 1);
    assert.deepEqual(initialDenied.waits, []);
    const unavailable = fixture({ artifactFailures: [404, 404, 404, 404, 404] });
    await assert.rejects(unavailable.execute(), { message: 'Pages artifact lookup failed (HTTP 404)' });
    assert.deepEqual(unavailable.waits, [1000, 2000, 4000, 8000]);
    assert.equal(unavailable.calls.length, 5);
    assert.equal(unavailable.calls.every(([operation, input]) => operation === 'artifact' && input.artifact_id === 123), true);
    assert.deepEqual(unavailable.outputs, []);
    const foreign = fixture({ artifactFailures: [404], artifact: { workflow_run: { id: 789 } } });
    await assert.rejects(foreign.execute(), { message: 'Foreign or expired Pages artifact' });
    assert.equal(foreign.calls.some(([operation]) => operation === 'OIDC' || operation.startsWith('POST ')), false);
});

test('Terminal failure retains ID status elapsed time and cancellation', async () => {
    const f = fixture({ states: ['deployment_queued', 'deployment_content_failed'] });
    await assert.rejects(f.execute(), {
        message: 'Pages deployment reported terminal failure (id=deployment-1, status=deployment_content_failed, elapsedMs=5000, cancellation=accepted)'
    });
    assert.deepEqual(f.calls.at(-1), ['POST /repos/{owner}/{repo}/pages/deployments/{deploymentId}/cancel',
        { owner: 'example', repo: 'chess', deploymentId: 'deployment-1' }]);
    assert.deepEqual(f.outputs, []);
});

test('Timeout retains the last safe status and reports rejected cancellation', async () => {
    const f = fixture({ states: ['deployment_in_progress'], cancelError: 'private cancellation payload' });
    await assert.rejects(f.execute(), {
        message: 'Pages deployment timed out (id=deployment-1, status=deployment_in_progress, elapsedMs=600000, cancellation=failed)'
    });
    assert.equal(f.waits.length, 120);
    assert.deepEqual(f.outputs, []);
    const unknown = fixture({ states: ['private status payload'] });
    await assert.rejects(unknown.execute(), {
        message: 'Pages deployment timed out (id=deployment-1, status=unknown_status, elapsedMs=600000, cancellation=accepted)'
    });
});

test('Transport failures keep the last status and never expose provider payloads', async () => {
    const f = fixture({ states: ['deployment_queued', 'unused'], pollError: 'private request payload' });
    await assert.rejects(f.execute(), {
        message: 'Pages deployment status request failed (id=deployment-1, status=deployment_queued, elapsedMs=5000, cancellation=accepted)'
    });
    assert.deepEqual(f.outputs, []);
    await assert.rejects(fixture({ artifactError: 'private request payload' }).execute(),
        { message: 'Pages artifact lookup failed' });
    await assert.rejects(fixture({ createError: 'private OIDC payload' }).execute(),
        { message: 'Pages deployment creation failed' });
    await assert.rejects(fixture({ created: { id: 'opaque\n::error::private' } }).execute(),
        { message: 'Missing Pages deployment receipt' });
    await assert.rejects(fixture({ created: { id: 12345, page_url: '' } }).execute(), {
        message: 'Pages deployment receipt has no page URL (id=12345, status=not_observed, elapsedMs=0, cancellation=accepted)'
    });
});

test('Missing foreign or expired upload receipts cannot create a deployment',async()=>{
    for(const option of [{receipt:'0'},{receipt:'abc'},{receipt:'9007199254740992'},
        {artifact:{id:999}},{artifact:{name:'another'}},{artifact:{expired:true}},{artifact:{workflow_run:{id:789}}}]) {
        const f=fixture(option);await assert.rejects(f.execute(),/receipt|artifact/);
        assert.equal(f.calls.some(([route])=>route==='OIDC'||route.startsWith('POST ')),false);
        assert.deepEqual(f.outputs,[]);
    }
});

test('Failure timeout and malformed deployment receipts never publish a success URL',async()=>{
    for(const option of [{states:['deployment_failed']},{states:['deployment_cancelled']},
        {states:['deployment_in_progress']},{created:{id:null}},{created:{page_url:''}}]) {
        const f=fixture(option);await assert.rejects(f.execute(),/deployment|Deployment|Pages/);
        assert.deepEqual(f.outputs,[]);
        if(!option.created) assert.equal(f.calls.filter(([route])=>route.endsWith('/cancel')).length,1);
        if(option.states?.[0]==='deployment_in_progress') {
            assert.equal(f.waits.length,120);
            assert.equal(f.calls.filter(([route])=>route.startsWith('GET ')).length,120);
        }
    }
});
