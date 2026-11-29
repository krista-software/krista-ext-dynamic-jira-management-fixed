# Get Project Components

## Overview
Lists the components configured on a Jira project.

## Request Details
- **Area**: Projects & Metadata
- **Type**: QUERY_SYSTEM
- **External API**: `GET /project/{projectIdOrKey}/components`
- **Ask Agent (MCP)**: Enabled (callable by the Krista AI agent)

## Input Parameters
| Parameter | Type | Required | Description |
|---|---|---|---|
| Project Key | Text | Yes | The project key. |

## Output Parameters
| Parameter | Type | Description |
|---|---|---|
| Components | [ Entity(Component) ] | Components configured on the project — see [Entities](pages/entities.md#component). |
| Count | Number | Number of components returned. |

## Example
**Input**: `Project Key="KE"`
**Output**: `Components=[{Name:"API"},{Name:"UI"}]`, `Count=2`

## Error Handling
- Returns an empty list for a project with no components configured.
