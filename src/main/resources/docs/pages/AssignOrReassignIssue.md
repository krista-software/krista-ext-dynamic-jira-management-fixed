# Assign Or Reassign Issue

## Overview
Assigns or reassigns a Jira issue to the given account. To assign to the currently authenticated user,
first call [Get Current Jira User](pages/GetCurrentJiraUser.md) and pass its Account Id here.

## Request Details
- **Area**: Assignment
- **Type**: CHANGE_SYSTEM
- **External API**: `PUT /issue/{issueIdOrKey}/assignee`
- **Ask Agent (MCP)**: Enabled (callable by the Krista AI agent)

## Input Parameters
| Parameter | Type | Required | Description |
|---|---|---|---|
| Issue Key | Text | Yes | The issue to assign. |
| Assignee Account Id | Text | Yes | A Jira accountId — validate it first with [Search Assignable Users](pages/SearchAssignableUsers.md). |

## Output Parameters
| Parameter | Type | Description |
|---|---|---|
| Success | Boolean | `true` only once the re-fetched issue confirms the new assignee. |
| Issue | Entity(Issue) | The issue, re-fetched after assignment. |

## Example
**Input**: `Issue Key="KE-5"`, `Assignee Account Id="5b10..."`
**Output**: `Success=true`, `Issue={Assignee Account Id:"5b10...", ...}`

## Error Handling
- **403/400 from Jira** — the account cannot be assigned to this project, or lacks permission.
