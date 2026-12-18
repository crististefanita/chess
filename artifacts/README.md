# Test report artifacts

## Overview

The [component workflow](../.github/workflows/chess-components.yml) saves the Extent report, execution receipt and native JUnit results together in `artifacts/runs`.

The [shared report storage check](../.github/workflows/report-artifacts.yml) verifies the destinations in the [project profile](../config/atf-report-artifacts.json).

- [Published editions](releases/README.md) keep the catalog and versioned qualification dossiers.
- [Reporting library evidence](reporting-j34/README.md) keeps the consumer acceptance record.
- The local verified delivery uses `artifacts/published`. Its inventory and APK belong to the synchronization checkout.

- [Archived edition 0.18.3](archived-releases/0.18.3/README.md)
