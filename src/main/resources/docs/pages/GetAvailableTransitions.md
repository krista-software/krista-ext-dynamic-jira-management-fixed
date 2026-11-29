# Get Available Transitions

## Overview
Lists the workflow transitions currently available from an issue's status — always call this before
[Transition Issue Status](pages/TransitionIssueStatus.md) to see what's actually valid right now.

## Request Details
- **Area**: Workflow
- **Type**: QUERY_SYSTEM
- **External API**: `GET /issue/{issueIdOrKey}/transitions`
- **Ask Agent (MCP)**: Enabled (callable by the Krista AI agent)

## Input Parameters
| Parameter | Type | Required | Description |
|---|---|---|---|
| Issue Key | Text | Yes | The issue key. |

## Output Parameters
| Parameter | Type | Description |
|---|---|---|
| Transitions | [ Entity(Transition) ] | Transitions available right now — see [Entities](pages/entities.md#transition). |

## Example
**Input**: `Issue Key="KE-5"`
**Output**: `Transitions=[{Name:"Start Progress", To Status Name:"In Progress"},{Name:"Done", To Status Name:"Done"}]`

## Error Handling
- Returns an empty list (not an error) when the workflow has no outgoing transitions from the current status.
