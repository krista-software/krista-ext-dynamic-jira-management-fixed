# List Jira Projects

## Overview
Lists the Jira projects accessible to the authenticated user/connection — Step 1 of dynamic schema
discovery: select a target project before creating a ticket.

## Request Details
- **Area**: Projects
- **Type**: QUERY_SYSTEM
- **External API**: `GET /project/search`
- **Ask Agent (MCP)**: Enabled (callable by the Krista AI agent)

## Input Parameters
| Parameter | Type | Required | Description |
|---|---|---|---|
| Search Query | Text | No | Filters projects by name/key substring. |
| Start At | Number | No | Pagination offset. Defaults to 0. |
| Max Results | Number | No | Page size. Defaults to 50. |

## Output Parameters
| Parameter | Type | Description |
|---|---|---|
| Projects | [ Entity(Project) ] | Matching projects — see [Entities](pages/entities.md#project). |
| Count | Number | Number of projects returned on this page. |
| Has More | Boolean | Whether another page is available. |

## Example
**Input**: `Search Query="Krista"`
**Output**: `Projects=[{Key: "KE", Name: "Krista Extensions", ...}]`, `Count=1`, `Has More=false`

## Error Handling
- Only returns projects the authenticated user can actually browse — Jira itself enforces this; the
  extension does not add its own additional filtering.
