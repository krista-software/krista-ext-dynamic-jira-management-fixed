# Search Assignable Users

## Overview
Lists users who can be assigned a ticket in a given project or issue — used to validate assignment
permissions before calling [Assign Or Reassign Issue](pages/AssignOrReassignIssue.md).

## Request Details
- **Area**: Users
- **Type**: QUERY_SYSTEM
- **External API**: `GET /user/assignable/search`
- **Ask Agent (MCP)**: Enabled (callable by the Krista AI agent)

## Input Parameters
| Parameter | Type | Required | Description |
|---|---|---|---|
| Project Key | Text | No* | The project to search within. |
| Issue Key | Text | No* | The issue to search within. |
| Query | Text | No | Name/email substring. |
| Max Results | Number | No | Page size. Defaults to 50. |

\* At least one of Project Key or Issue Key is required.

## Output Parameters
| Parameter | Type | Description |
|---|---|---|
| Users | [ Entity(User) ] | Assignable Jira users. |
| Count | Number | Number of users returned. |

## Example
**Input**: `Project Key="KE"`
**Output**: `Users=[...]`, `Count=3`

## Error Handling
- **Input error** — neither Project Key nor Issue Key supplied; the request is rejected locally
  without calling Jira.
