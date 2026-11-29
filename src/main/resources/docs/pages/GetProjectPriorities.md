# Get Project Priorities

## Overview
Lists the priority levels configured on this Jira site — used to validate and auto-populate the
Priority field.

## Request Details
- **Area**: Projects & Metadata
- **Type**: QUERY_SYSTEM
- **External API**: `GET /priority/search`
- **Ask Agent (MCP)**: Enabled (callable by the Krista AI agent)

## Input Parameters
| Parameter | Type | Required | Description |
|---|---|---|---|
| Start At | Number | No | Pagination offset. Defaults to 0. |
| Max Results | Number | No | Page size. Defaults to 50. |

## Output Parameters
| Parameter | Type | Description |
|---|---|---|
| Priorities | [ Entity(Priority) ] | Priority levels — see [Entities](pages/entities.md#priority). |
| Count | Number | Number of priorities returned. |

## Example
**Input**: (none)
**Output**: `Priorities=[{Name:"Highest"},{Name:"High"},{Name:"Medium"},{Name:"Low"},{Name:"Lowest"}]`, `Count=5`
