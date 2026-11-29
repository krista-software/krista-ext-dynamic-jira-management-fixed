# Transition Issue Status

## Overview
Moves an issue to a new status by executing a validated workflow transition. The status field is
never written directly — the Transition Name is always resolved against
[Get Available Transitions](pages/GetAvailableTransitions.md) first.

## Request Details
- **Area**: Workflow
- **Type**: CHANGE_SYSTEM
- **External API**: `POST /issue/{issueIdOrKey}/transitions`
- **Ask Agent (MCP)**: Enabled (callable by the Krista AI agent)

## Input Parameters
| Parameter | Type | Required | Description |
|---|---|---|---|
| Issue Key | Text | Yes | The issue to transition. |
| Transition Name | Text | Yes | Must match one of the names from Get Available Transitions. |
| Comment Text | RichText | No | Adds a comment as part of the transition. |
| Additional Fields | [ { Key: Text, Value: Text } ] | No | Fields the target transition's screen requires, if any. |

## Output Parameters
| Parameter | Type | Description |
|---|---|---|
| Issue | Entity(Issue) | The issue, re-fetched after the transition. |
| Success | Boolean | `true` only once the resulting status matches the requested transition's target. |
| New Status | Text | The issue's status after the transition. |

## Example
**Input**: `Issue Key="KE-5"`, `Transition Name="Start Progress"`
**Output**: `Success=true`, `New Status="In Progress"`

## Error Handling
- **Input error** — Transition Name is not currently available; the message lists the actual valid
  transitions for this issue right now.
