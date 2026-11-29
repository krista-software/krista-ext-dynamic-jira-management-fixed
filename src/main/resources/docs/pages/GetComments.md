# Get Comments

## Overview
Retrieves comments on a Jira issue with pagination and ordering.

## Request Details
- **Area**: Comments
- **Type**: QUERY_SYSTEM
- **External API**: `GET /issue/{issueIdOrKey}/comment`
- **Ask Agent (MCP)**: Enabled (callable by the Krista AI agent)

## Input Parameters
| Parameter | Type | Required | Description |
|---|---|---|---|
| Issue Key | Text | Yes | The issue key. |
| Start At | Number | No | Pagination offset. Defaults to 0. |
| Max Results | Number | No | Page size. Defaults to 50. |
| Order By | Text | No | Jira ordering expression, e.g. `-created` for newest first. |

## Output Parameters
| Parameter | Type | Description |
|---|---|---|
| Comments | [ Entity(Comment) ] | Comments on the issue. |
| Count | Number | Number of comments returned on this page. |
| Has More | Boolean | Whether another page is available. |

## Example
**Input**: `Issue Key="KE-5"`, `Order By="-created"`
**Output**: `Comments=[...]`, `Count=4`, `Has More=false`
