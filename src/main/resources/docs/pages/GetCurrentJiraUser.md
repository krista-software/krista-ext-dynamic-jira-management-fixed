# Get Current Jira User

## Overview
Returns the Jira user identity behind this connection. Used throughout the extension to auto-populate
Reporter/Assignee and to resolve "assign this to me".

## Request Details
- **Area**: Current User
- **Type**: QUERY_SYSTEM
- **External API**: `GET /myself`
- **Ask Agent (MCP)**: Enabled (callable by the Krista AI agent)

## Input Parameters
None.

## Output Parameters
| Parameter | Type | Description |
|---|---|---|
| User | Entity(User) | The authenticated Jira user. |

Each **User** contains:

| Field | Type | Description |
|---|---|---|
| Account Id | Text | Jira's stable user identifier. |
| Display Name | Text | The user's display name. |
| Email Address | Email | The user's email address. |
| Active | Boolean | Whether the account is active. |
| Time Zone | Text | The user's configured time zone. |

## Example
**Input**: (none)
**Output**: `User={Account Id: "5b10...", Display Name: "Alice Example", ...}`

## Error Handling
- **401/403** — the saved credentials are invalid or lack permission; check the Setup tab.
