# Create Jira Issue

## Overview
Creates a Jira issue. Mandatory fields are validated locally against the project + issue type's
discovered schema before anything is submitted to Jira — if a mandatory field is still missing, the
request is rejected with the specific field name rather than silently omitting it.

## Request Details
- **Area**: Issues
- **Type**: CHANGE_SYSTEM
- **External API**: `POST /issue`
- **Ask Agent (MCP)**: Enabled (callable by the Krista AI agent)

## Input Parameters
| Parameter | Type | Required | Description |
|---|---|---|---|
| Project Key | Text | Yes | Target project. |
| Issue Type | Text | Yes | Issue type name, e.g. `Bug`. |
| Summary | Text | Yes | Ticket title. |
| Description | RichText | No | Converted to Jira's Atlassian Document Format. |
| Priority | Text | No | Priority name, e.g. `High`. |
| Assignee Account Id | Text | No | A Jira accountId (from [Get Current Jira User](pages/GetCurrentJiraUser.md) or [Search Jira Users](pages/SearchJiraUsers.md)). |
| Labels | [ Text ] | No | Label values. |
| Components | [ Text ] | No | Component names. |
| Due Date | Date | No | Due date. |
| Additional Fields | [ { Key: Text, Value: Text } ] | No | Any other field discovered by [Discover Issue Create Field Schema](pages/DiscoverIssueCreateFieldSchema.md), keyed by its Jira field id (e.g. `customfield_10020`). |

## Output Parameters
| Parameter | Type | Description |
|---|---|---|
| Issue | Entity(Issue) | The created issue, re-fetched from Jira. |
| Success | Boolean | `true` only once Jira has confirmed the created issue's id/key. |
| Issue Key | Text | The new issue's key, e.g. `KE-42`. |
| Issue Url | Text | Direct browse URL. |

## Example
**Input**: `Project Key="KE"`, `Issue Type="Bug"`, `Summary="Login fails on Safari"`,
`Additional Fields=[{Key:"customfield_10020", Value:"Production"}]`
**Output**: `Success=true`, `Issue Key="KE-42"`, `Issue Url="https://.../browse/KE-42"`

## Error Handling
- **Input error** — a mandatory field (named or Additional Fields) is missing; the message lists every
  missing field by name, and nothing is sent to Jira.
- **400/422 from Jira** — a supplied value fails Jira's own validation; the schema cache for this
  Project Key + Issue Type is refreshed so the next attempt uses current metadata.
- Never reports `Success=true` unless Jira's response confirms the issue id/key.
