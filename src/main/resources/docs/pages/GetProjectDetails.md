# Get Project Details

## Overview
Returns details for one Jira project by key.

## Request Details
- **Area**: Projects
- **Type**: QUERY_SYSTEM
- **External API**: `GET /project/{projectIdOrKey}`
- **Ask Agent (MCP)**: Enabled (callable by the Krista AI agent)

## Input Parameters
| Parameter | Type | Required | Description |
|---|---|---|---|
| Project Key | Text | Yes | The project key, e.g. `KE`. |

## Output Parameters
| Parameter | Type | Description |
|---|---|---|
| Project | Entity(Project) | The project's details — see [Entities](pages/entities.md#project). |

## Example
**Input**: `Project Key="KE"`
**Output**: `Project={Key: "KE", Name: "Krista Extensions", Project Type: "software", ...}`

## Error Handling
- **404 Not Found** — the project key does not exist or is not visible to this connection.
