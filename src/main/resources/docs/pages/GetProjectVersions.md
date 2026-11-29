# Get Project Versions

## Overview
Lists the fix versions/releases configured on a Jira project.

## Request Details
- **Area**: Projects & Metadata
- **Type**: QUERY_SYSTEM
- **External API**: `GET /project/{projectIdOrKey}/versions`
- **Ask Agent (MCP)**: Enabled (callable by the Krista AI agent)

## Input Parameters
| Parameter | Type | Required | Description |
|---|---|---|---|
| Project Key | Text | Yes | The project key. |

## Output Parameters
| Parameter | Type | Description |
|---|---|---|
| Versions | [ Entity(Version) ] | Versions configured on the project — see [Entities](pages/entities.md#version). |
| Count | Number | Number of versions returned. |

## Example
**Input**: `Project Key="KE"`
**Output**: `Versions=[{Name:"1.0", Released: true},{Name:"1.1", Released: false}]`, `Count=2`
