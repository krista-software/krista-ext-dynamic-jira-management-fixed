# Discover Issue Create Field Schema

## Overview
The core of this extension's dynamic-schema requirement: discovers the real, current field schema
(required/optional, data types, allowed values, custom fields, defaults) for creating an issue of the
given type in the given project — instead of using a single fixed ticket form for every project.

## Request Details
- **Area**: Schema Discovery
- **Type**: QUERY_SYSTEM
- **External API**: `GET /issue/createmeta/{projectIdOrKey}/issuetypes/{issueTypeId}` (the issue type
  name is resolved to its id first; select/multi-select custom fields lacking inline allowed values are
  enriched via `GET /field/{fieldId}/context` and `GET /field/{fieldId}/context/{contextId}/option`)
- **Ask Agent (MCP)**: Enabled (callable by the Krista AI agent)

## Input Parameters
| Parameter | Type | Required | Description |
|---|---|---|---|
| Project Key | Text | Yes | The project key. |
| Issue Type | Text | Yes | The issue type name (from [Get Issue Types For Project](pages/GetIssueTypesForProject.md)). |

## Output Parameters
| Parameter | Type | Description |
|---|---|---|
| Fields | [ Entity(Field Schema) ] | One entry per field — see [Entities](pages/entities.md#field-schema). |
| Count | Number | Number of fields returned. |

## Example
**Input**: `Project Key="KE"`, `Issue Type="Bug"`
**Output**: `Fields=[{Field Id:"summary", Required:true, ...}, {Field Id:"customfield_10020", Field Name:"Environment", Required:true, ...}]`

## Error Handling
- **Input error** — the given Issue Type is not available on the project; the message lists where to
  find the valid options.
- Results are cached by Project Key + Issue Type for 60 minutes and refreshed automatically after a
  stale-schema error from Jira — see [Configuration](pages/ExtensionConfiguration.md).
