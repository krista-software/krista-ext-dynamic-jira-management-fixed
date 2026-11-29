# Add Comment

## Overview
Adds a comment to a Jira issue, optionally restricted to a project role/group.

## Request Details
- **Area**: Comments
- **Type**: CHANGE_SYSTEM
- **External API**: `POST /issue/{issueIdOrKey}/comment`
- **Ask Agent (MCP)**: Enabled (callable by the Krista AI agent)

## Input Parameters
| Parameter | Type | Required | Description |
|---|---|---|---|
| Issue Key | Text | Yes | The issue to comment on. |
| Comment Text | RichText | Yes | Converted to Jira's Atlassian Document Format. |
| Visibility Role | Text | No | Restricts visibility to a Jira project role/group name, if supplied. |

## Output Parameters
| Parameter | Type | Description |
|---|---|---|
| Comment | Entity(Comment) | The created comment — see [Entities](pages/entities.md#comment). |

## Example
**Input**: `Issue Key="KE-5"`, `Comment Text="Reproduced on staging."`
**Output**: `Comment={Author Display Name:"Alice Example", Body:"Reproduced on staging.", ...}`

## Error Handling
- **Input error** — Comment Text is blank.
- **400 from Jira** — the named Visibility Role does not exist on this project.
