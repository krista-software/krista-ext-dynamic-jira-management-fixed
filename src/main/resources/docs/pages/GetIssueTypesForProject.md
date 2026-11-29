# Get Issue Types For Project

## Overview
Lists the issue types available on a project (Bug, Task, Story, ...), so the user can choose one when
more than one is possible, before ticket creation.

## Request Details
- **Area**: Issue Types & Schema
- **Type**: QUERY_SYSTEM
- **External API**: `GET /issue/createmeta/{projectIdOrKey}/issuetypes`
- **Ask Agent (MCP)**: Enabled (callable by the Krista AI agent)

## Input Parameters
| Parameter | Type | Required | Description |
|---|---|---|---|
| Project Key | Text | Yes | The project key. |

## Output Parameters
| Parameter | Type | Description |
|---|---|---|
| Issue Types | [ Entity(Issue Type) ] | Issue types available on the project — see [Entities](pages/entities.md#issue-type). |
| Count | Number | Number of issue types returned. |

## Example
**Input**: `Project Key="KE"`
**Output**: `Issue Types=[{Name:"Bug"},{Name:"Task"},{Name:"Story"}]`, `Count=3`

## Error Handling
- Automatically paginates through every issue type when a project has more than one page's worth.
