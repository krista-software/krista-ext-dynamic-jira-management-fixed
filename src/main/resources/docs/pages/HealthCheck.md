# Health Check

## Overview
Reports extension JVM health plus a lightweight Jira connectivity check — useful for monitoring.

## Request Details
- **Area**: Setup
- **Type**: CHANGE_SYSTEM
- **External API**: `GET /myself` (connectivity ping)
- **Ask Agent (MCP)**: Enabled (callable by the Krista AI agent)

## Input Parameters
None.

## Output Parameters
| Parameter | Type | Description |
|---|---|---|
| Is Healthy | Boolean | `true` if the JVM is up and the Jira ping succeeded. |
| Heap Used MB | Number | Current JVM heap usage in megabytes. |
| Details | Text | "OK" or the connectivity failure reason. |

## Example
**Input**: (none)
**Output**: `Is Healthy=true`, `Heap Used MB=128`, `Details="OK"`

## Error Handling
- A failed Jira ping sets `Is Healthy=false` with the reason in `Details`, but does not throw.
