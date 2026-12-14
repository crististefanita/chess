# Test report artifacts

## Overview

The [component workflow](../.github/workflows/chess-components.yml) saves the Extent report, execution receipt and native JUnit results together in `artifacts/runs`.

The [shared report storage check](../.github/workflows/report-artifacts.yml) verifies the destinations in the [project profile](../config/atf-report-artifacts.json).
