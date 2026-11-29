# Get Latest N Comments

## Overview
Retrieves the most recent N comments on a Jira issue, newest first.

## Request Details
- **Area**: Comments
- **Type**: QUERY_SYSTEM
- **External API**: `GET /issue/{issueIdOrKey}/comment` (requested newest-first, truncated to Count)
- **Ask Agent (MCP)**: Enabled (callable by the Krista AI agent)

## Input Parameters
| Parameter | Type | Required | Description |
|---|---|---|---|
| Issue Key | Text | Yes | The issue key. |
| Count | Number | No | How many comments to return. Defaults to 5. |

## Output Parameters
| Parameter | Type | Description |
|---|---|---|
| Comments | [ Entity(Comment) ] | The most recent comments, newest first. |

## Example
**Input**: `Issue Key="KE-5"`, `Count=3`
**Output**: `Comments=[<newest>, <2nd newest>, <3rd newest>]`
