# Search Jira Issues (JQL)

## Overview
Searches for issues across projects using combinable structured filters, with sorting and pagination.
The JQL sent to Jira is always built server-side from these filters — never from raw caller text — so
no filter value can inject extra JQL clauses.

## Request Details
- **Area**: Search
- **Type**: QUERY_SYSTEM
- **External API**: `POST /search/jql`
- **Ask Agent (MCP)**: Enabled (callable by the Krista AI agent)

## Input Parameters
| Parameter | Type | Required | Description |
|---|---|---|---|
| Project Key | Text | No | Restrict to one project. |
| Issue Key | Text | No | Restrict to one issue key. |
| Status | Text | No | Exact status name. |
| Reporter Account Id | Text | No | Exact reporter accountId. |
| Assignee Account Id | Text | No | Exact assignee accountId. |
| Priority | Text | No | Exact priority name. |
| Issue Type | Text | No | Exact issue type name. |
| Labels | [ Text ] | No | Matches any of the given labels. |
| Components | [ Text ] | No | Matches any of the given component names. |
| Created After / Created Before | Date | No | Date range on created. |
| Updated After / Updated Before | Date | No | Date range on updated. |
| Due Date | Date | No | Exact due date. |
| Resolution | Text | No | A resolution name, or `Unresolved`/`Resolved`. |
| Text Search | Text | No | Free-text search across summary/description/comments. |
| Sort By | Text | No | One of Key, Summary, Status, Priority, Created, Updated, Due Date. |
| Sort Direction | PickOne (Ascending/Descending) | No | Defaults to Descending. |
| Max Results | Number | No | Page size. Defaults to 50. |
| Page Token | Text | No | From a previous page's Next Page Token, to continue. |

## Output Parameters
| Parameter | Type | Description |
|---|---|---|
| Issues | [ Entity(Issue) ] | Matching issues. |
| Count | Number | Number of issues returned on this page. |
| Next Page Token | Text | Pass back as Page Token to get the next page. |
| Is Last | Boolean | Whether this is the last page. |

## Example
**Input**: `Status="In Progress"`, `Priority="High"`, `Assignee Account Id="5b10..."`
**Output**: `Issues=[...]`, `Count=7`, `Is Last=true`

## Error Handling
- With zero filters supplied, returns the connection's default accessible-issues query — not an error.
