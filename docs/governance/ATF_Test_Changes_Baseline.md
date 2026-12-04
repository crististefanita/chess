# Test change register

## At a glance

Test changes for Chess rules, engine, replay, Android, web and release evidence stay with this project. J0 maintains the [shared libraries](https://github.com/crististefanita/atf_j0/blob/main/docs/governance/ATF_Governance_Library.md) and [their test controls](https://github.com/crististefanita/atf_j0/blob/main/docs/governance/ATF_Test_Changes_Baseline.md).

The [local YAML register](../testing/test-changes.yaml) preserves the old test path, replacement, Git base, JUnit selector and verified contract.

## Reviewing a change

- Identify the owner, invariant and exact path of each changed test.
- Bind the diff to an immutable Git base and to native test evidence from TMP.
- Keep the oracle and negative proof with the local policy owner.

[Governance](README.md) · [Local checks](../../docs/testing/README.md).
