# Update Jira Issue

## Overview
Updates only the fields supplied, leaving every other field untouched. Each supplied field is checked
against the issue's edit-field schema first.

## Request Details
- **Area**: Issues
- **Type**: CHANGE_SYSTEM
- **External API**: `PUT /issue/{issueIdOrKey}`
- **Ask Agent (MCP)**: Enabled (callable by the Krista AI agent)

## Input Parameters
| Parameter | Type | Required | Description |
|---|---|---|---|
| Issue Key | Text | Yes | The issue to update. |
| Summary | Text | No | New summary, if changing it. |
| Description | RichText | No | New description, converted to ADF. |
| Priority | Text | No | New priority name. |
| Labels | [ Text ] | No | Replaces the label set if supplied. |
| Additional Fields | [ { Key: Text, Value: Text } ] | No | Any other editable field, keyed by its Jira field id. |

## Output Parameters
| Parameter | Type | Description |
|---|---|---|
| Issue | Entity(Issue) | The updated issue, re-fetched from Jira. |
| Success | Boolean | `true` once the update is confirmed. |

## Example
**Input**: `Issue Key="KE-42"`, `Priority="Highest"`
**Output**: `Success=true`, `Issue={Priority:"Highest", ...}`

## Error Handling
- **Input error** — no fields supplied at all; the request is rejected locally.
- **403/400 from Jira** — an edit-permission or screen-configuration error; the edit schema cache for
  this issue is refreshed so the next attempt uses current metadata.
