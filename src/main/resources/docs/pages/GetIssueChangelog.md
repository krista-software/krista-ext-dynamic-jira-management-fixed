# Get Issue Changelog

## Overview
Retrieves the change history for a Jira issue, one row per individual field change.

## Request Details
- **Area**: History
- **Type**: QUERY_SYSTEM
- **External API**: `GET /issue/{issueIdOrKey}/changelog`
- **Ask Agent (MCP)**: Enabled (callable by the Krista AI agent)

## Input Parameters
| Parameter | Type | Required | Description |
|---|---|---|---|
| Issue Key | Text | Yes | The issue key. |
| Start At | Number | No | Pagination offset. Defaults to 0. |
| Max Results | Number | No | Page size. Defaults to 50. |

## Output Parameters
| Parameter | Type | Description |
|---|---|---|
| Changes | [ Entity(Changelog Entry) ] | One entry per field change — see [Entities](pages/entities.md#changelog-entry). |
| Count | Number | Number of entries returned. |
| Has More | Boolean | Whether another page is available. |

## Example
**Input**: `Issue Key="KE-5"`
**Output**: `Changes=[{Field:"status", From Display Value:"To Do", To Display Value:"In Progress"}]`

## Error Handling
- A Jira history record that changes several fields at once is split into one Changelog Entry per
  field — this is deliberate flattening, not a data-loss defect (an entity's own fields cannot nest
  another entity list).
