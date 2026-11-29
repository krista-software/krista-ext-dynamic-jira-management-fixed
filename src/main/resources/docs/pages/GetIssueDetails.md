# Get Issue Details

## Overview
Retrieves full details for one Jira issue by key.

## Request Details
- **Area**: Issues
- **Type**: QUERY_SYSTEM
- **External API**: `GET /issue/{issueIdOrKey}`
- **Ask Agent (MCP)**: Enabled (callable by the Krista AI agent)

## Input Parameters
| Parameter | Type | Required | Description |
|---|---|---|---|
| Issue Key | Text | Yes | The issue key, e.g. `KE-5`. |

## Output Parameters
| Parameter | Type | Description |
|---|---|---|
| Issue | Entity(Issue) | Full issue details — see [Entities](pages/entities.md#issue). |

## Example
**Input**: `Issue Key="KE-5"`
**Output**: `Issue={Key:"KE-5", Summary:"Fix the login bug", Status:"In Progress", ...}`

## Error Handling
- **404 Not Found** — the issue key does not exist or is not visible to this connection.
