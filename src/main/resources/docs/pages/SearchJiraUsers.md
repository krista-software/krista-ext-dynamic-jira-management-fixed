# Search Jira Users

## Overview
Searches for Jira users by name or email — used to validate a user identity before assigning or
reassigning a ticket.

## Request Details
- **Area**: Users
- **Type**: QUERY_SYSTEM
- **External API**: `GET /user/search`
- **Ask Agent (MCP)**: Enabled (callable by the Krista AI agent)

## Input Parameters
| Parameter | Type | Required | Description |
|---|---|---|---|
| Query | Text | No | Name/email substring to search for. Defaults to matching the broadest practical set if omitted. |
| Max Results | Number | No | Page size. Defaults to 50. |

## Output Parameters
| Parameter | Type | Description |
|---|---|---|
| Users | [ Entity(User) ] | Matching Jira users — see [Entities](pages/entities.md#user). |
| Count | Number | Number of users returned. |

## Example
**Input**: `Query="alice"`
**Output**: `Users=[{Display Name: "Alice Example", ...}]`, `Count=1`

## Error Handling
- Returns an empty list (not an error) when the query matches no users.
