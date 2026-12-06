import { setTimeout as delay } from 'node:timers/promises';
import { performance } from 'node:perf_hooks';

const DEPLOYMENTS = '/repos/{owner}/{repo}/pages/deployments';
const DEPLOYMENT = DEPLOYMENTS + '/{deploymentId}';
const ARTIFACT_LOOKUP_DELAYS = [1000, 2000, 4000, 8000, 0];
const RETRYABLE_ARTIFACT_STATUSES = new Set([404, 500, 502, 503, 504]);
const FINAL_FAILURES = new Set([
    'deployment_failed', 'deployment_content_failed', 'deployment_cancelled', 'deployment_lost', 'deployment_purged'
]);
const STATUSES = new Set([
    ...FINAL_FAILURES, 'queued', 'deployment_queued', 'deployment_in_progress',
    'deployment_attempt_error', 'not_found', 'unknown_status', 'succeed'
]);

export async function deployPages({ github, core, context, uploadId, pause = delay, now = () => performance.now() }) {
    const artifactId = Number(uploadId);
    if (!Number.isSafeInteger(artifactId) || artifactId < 1) throw new Error('Missing exact upload receipt');
    const scope = { owner: context.repo.owner, repo: context.repo.repo };
    const artifact = await exactArtifact(github, scope, artifactId, pause);
    if (artifact?.id !== artifactId || artifact.name !== 'github-pages' || artifact.expired
        || artifact.workflow_run?.id !== context.runId) throw new Error('Foreign or expired Pages artifact');

    // The creation request carries OIDC. Its provider error must never reach the Actions log.
    const created = await createDeployment(github, core, context.sha, scope, artifactId);
    const id = deploymentId(created?.id);
    if (!id) throw new Error('Missing Pages deployment receipt');
    const deployment = { ...scope, deploymentId: id };
    const started = now();
    let status = 'not_observed';
    let reason = 'status request failed';
    try {
        if (typeof created.page_url !== 'string' || !created.page_url.trim()) {
            reason = 'receipt has no page URL';
            throw new Error(reason);
        }
        for (let attempt = 0; attempt < 120; attempt++) {
            const observed = (await github.request('GET ' + DEPLOYMENT, deployment)).data?.status;
            status = STATUSES.has(observed) ? observed : 'unknown_status';
            if (status === 'succeed') {
                core.setOutput('page_url', created.page_url);
                return;
            }
            if (FINAL_FAILURES.has(status)) {
                reason = 'reported terminal failure';
                throw new Error(reason);
            }
            await pause(5000);
        }
        reason = 'timed out';
        throw new Error(reason);
    } catch {
        const elapsedMs = Math.round(now() - started);
        const cancellation = await cancel(github, deployment);
        throw new Error(`Pages deployment ${reason} (id=${id}, status=${status}, elapsedMs=${elapsedMs}, cancellation=${cancellation})`);
    }
}

async function exactArtifact(github, scope, artifactId, pause) {
    for (const wait of ARTIFACT_LOOKUP_DELAYS) {
        try {
            return (await github.rest.actions.getArtifact({ ...scope, artifact_id: artifactId })).data;
        } catch (failure) {
            const status = failure?.status;
            if (!wait || !RETRYABLE_ARTIFACT_STATUSES.has(status)) {
                const diagnostic = Number.isInteger(status) && status >= 100 && status <= 599 ? ` (HTTP ${status})` : '';
                throw new Error('Pages artifact lookup failed' + diagnostic);
            }
        }
        await pause(wait);
    }
}

async function createDeployment(github, core, source, scope, artifactId) {
    try {
        return (await github.request('POST ' + DEPLOYMENTS, {
            ...scope, artifact_id: artifactId, pages_build_version: source, oidc_token: await core.getIDToken()
        })).data;
    } catch {
        throw new Error('Pages deployment creation failed');
    }
}

function deploymentId(value) {
    if (Number.isSafeInteger(value) && value > 0) return String(value);
    return typeof value === 'string' && /^[a-zA-Z0-9][a-zA-Z0-9._-]{0,127}$/.test(value) ? value : null;
}

async function cancel(github, deployment) {
    try {
        await github.request('POST ' + DEPLOYMENT + '/cancel', deployment);
        return 'accepted';
    } catch {
        return 'failed';
    }
}
