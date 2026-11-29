# Test Connection

## Overview
Validates that the Setup tab's credentials work and the connection can reach Jira. Use this first,
after saving the Setup tab.

## Request Details
- **Area**: Setup
- **Type**: QUERY_SYSTEM
- **External API**: `GET /myself`
- **Ask Agent (MCP)**: Enabled (callable by the Krista AI agent)

## Input Parameters
None.

## Output Parameters
| Parameter | Type | Description |
|---|---|---|
| Success | Boolean | Whether the connectivity check succeeded. |
| Message | Text | "Connected to Jira." on success, or the error detail on failure. |

## Example
**Input**: (none)
**Output**: `Success=true`, `Message="Connected to Jira."`

## Error Handling
- **Authentication failure** — `Success=false` with Jira's rejection reason in `Message`; verify the
  Setup tab fields for the selected Auth Mode.
- This request never throws — failures are reported through `Success`/`Message`, not an error response.
