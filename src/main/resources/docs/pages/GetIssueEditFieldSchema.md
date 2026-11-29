# Get Issue Edit Field Schema

## Overview
Discovers which fields are currently editable on an existing issue and their requirement/type/allowed-
value metadata — used before [Update Jira Issue](pages/UpdateJiraIssue.md).

## Request Details
- **Area**: Schema Discovery
- **Type**: QUERY_SYSTEM
- **External API**: `GET /issue/{issueIdOrKey}/editmeta`
- **Ask Agent (MCP)**: Enabled (callable by the Krista AI agent)

## Input Parameters
| Parameter | Type | Required | Description |
|---|---|---|---|
| Issue Key | Text | Yes | The issue key, e.g. `KE-5`. |

## Output Parameters
| Parameter | Type | Description |
|---|---|---|
| Fields | [ Entity(Field Schema) ] | Editable fields and their metadata. |
| Count | Number | Number of fields returned. |

## Example
**Input**: `Issue Key="KE-5"`
**Output**: `Fields=[{Field Id:"summary", Required:true}, ...]`, `Count=12`

## Error Handling
- A field editable at create time can be absent here if the issue's current screen/workflow step no
  longer allows editing it — reflects Jira's own behavior, not a defect.
- Cached by Issue Key for 60 minutes; refreshed automatically after a stale-schema error.
