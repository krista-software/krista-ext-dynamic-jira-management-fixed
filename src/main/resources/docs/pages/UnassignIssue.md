# Unassign Issue

## Overview
Removes the current assignee from a Jira issue, where the project permits unassigned issues.

## Request Details
- **Area**: Assignment
- **Type**: CHANGE_SYSTEM
- **External API**: `PUT /issue/{issueIdOrKey}/assignee` (accountId = null)
- **Ask Agent (MCP)**: Enabled (callable by the Krista AI agent)

## Input Parameters
| Parameter | Type | Required | Description |
|---|---|---|---|
| Issue Key | Text | Yes | The issue to unassign. |

## Output Parameters
| Parameter | Type | Description |
|---|---|---|
| Success | Boolean | `true` only once the re-fetched issue confirms no assignee. |

## Example
**Input**: `Issue Key="KE-5"`
**Output**: `Success=true`

## Error Handling
- **400 from Jira** — the project is configured to require an assignee; the error is surfaced rather
  than silently treated as success.
