# Entities

Data structures returned by the requests. Request output tables link here instead of repeating the
full field list. Fields are pulled verbatim from each `@Entity` class's `@Field`-annotated fields.

## User
A Jira/Atlassian account. **Account Id** references itself from Issue.Reporter/Assignee Account Id.

| Field | Type | Description |
|---|---|---|
| Account Id | Text | Jira accountId — the stable user identifier. |
| Display Name | Text | The user's display name. |
| Email Address | Email | The user's email address. |
| Active | Boolean | Whether the account is active. |
| Time Zone | Text | The user's configured time zone. |

## Project
A Jira project. **Key** is referenced by Issue.Project Key.

| Field | Type | Description |
|---|---|---|
| Id | Text | Jira's internal numeric project id. |
| Key | Text | The project key, e.g. KE. |
| Name | Text | The project's display name. |
| Project Type | Text | e.g. software, business, service_desk. |
| Style | Text | classic or next-gen (team-managed). |
| Lead Account Id | Text | References User.Account Id. |
| Lead Display Name | Text | The project lead's display name. |
| Url | Text | Direct browse URL for the project. |

## Issue Type
An issue type (Bug, Task, Story, ...) scoped to a project.

| Field | Type | Description |
|---|---|---|
| Id | Text | Jira's internal issue type id. |
| Name | Text | e.g. Bug, Task, Story. |
| Description | Paragraph | Jira's description of the issue type. |
| Is Subtask | Boolean | Whether this is a sub-task type. |
| Icon Url | Text | Icon image URL. |

## Component
A component configured on a Jira project. Referenced by Issue.Components.

| Field | Type | Description |
|---|---|---|
| Id | Text | Component id. |
| Name | Text | Component name. |
| Description | Paragraph | Component description. |

## Version
A fix version/release configured on a Jira project. Referenced by Issue.Fix Versions.

| Field | Type | Description |
|---|---|---|
| Id | Text | Version id. |
| Name | Text | Version name. |
| Released | Boolean | Whether this version has been released. |
| Archived | Boolean | Whether this version is archived. |
| Release Date | Date | The release date. |

## Priority
A priority level available on this Jira site. Referenced by Issue.Priority.

| Field | Type | Description |
|---|---|---|
| Id | Text | Priority id. |
| Name | Text | e.g. Highest, High, Medium, Low, Lowest. |
| Icon Url | Text | Icon image URL. |

## Field Schema
One discovered field definition for a project + issue type (create) or an issue (edit) — the central
entity of the dynamic schema-discovery requirement.

| Field | Type | Description |
|---|---|---|
| Field Id | Text | The Jira field id, e.g. `summary` or `customfield_10011`. |
| Field Name | Text | The field's display name. |
| Required | Boolean | Whether this field is mandatory. |
| Field Type | Text | Jira schema type, e.g. string, number, option, array, user. |
| Custom Field Type | Text | Jira schema.custom key when this is a custom field. |
| Is Custom Field | Boolean | Whether this is a custom (not system) field. |
| Has Default Value | Boolean | Whether Jira has a default for this field. |
| Default Value | FreeForm | The default value — shape varies by field type; see `json` key. |
| Allowed Values | FreeForm | Allowed values for select-type fields; see `json` key. |
| Description | Paragraph | The field's description, if any. |
| Auto Complete Url | Text | Lookup URL for user-picker/searchable fields. |
| Operations | [ Text ] | Supported operations, e.g. set, add, remove. |

## Issue
A Jira issue/ticket — the only entity-search-enabled (`EntityStore`) entity in this build. **Key** is
the primary key, and is referenced by Comment/Transition/Changelog Entry requests via the Issue Key
input. **Project Key** references Project.Key; **Reporter/Assignee Account Id** reference User.Account Id.

| Field | Type | Description |
|---|---|---|
| Id | Text | Jira's internal numeric issue id. |
| Key | Text | The issue key, e.g. KE-123. |
| Url | Text | Direct browse URL for the issue. |
| Project Key | Text | References Project.Key. |
| Issue Type | Text | e.g. Bug, Task, Story. |
| Summary | Text | Ticket title. |
| Description | RichText | Rendered from Jira's ADF description. |
| Status | Text | Current workflow status name. |
| Priority | Text | Current priority name. |
| Reporter Account Id | Text | References User.Account Id. |
| Reporter Display Name | Text | Reporter's display name. |
| Assignee Account Id | Text | References User.Account Id; null if unassigned. |
| Assignee Display Name | Text | Assignee's display name. |
| Labels | [ Text ] | Label values. |
| Components | [ { Id: Text, Name: Text } ] | Components on the issue. |
| Fix Versions | [ { Id: Text, Name: Text } ] | Fix versions on the issue. |
| Created | Date | Creation timestamp. |
| Updated | Date | Last-updated timestamp. |
| Due Date | Date | Due date, if set. |
| Resolution | Text | Resolution name, if resolved. |
| Custom Fields | FreeForm | Every `customfield_*` not modeled above — genuinely dynamic per project. |

## Comment
A comment on a Jira issue. **Author Account Id** references User.Account Id.

| Field | Type | Description |
|---|---|---|
| Id | Text | Comment id. |
| Author Account Id | Text | References User.Account Id. |
| Author Display Name | Text | Author's display name. |
| Body | RichText | Rendered from Jira's ADF comment body. |
| Created | Date | Creation timestamp. |
| Updated | Date | Last-updated timestamp. |
| Visibility Role | Text | Restricted project role/group, if any. |

## Transition
A workflow transition available from an issue's current status.

| Field | Type | Description |
|---|---|---|
| Id | Text | Transition id. |
| Name | Text | Transition display name. |
| To Status Name | Text | The status this transition leads to. |
| To Status Category | Text | The destination status's category. |
| Has Screen | Boolean | Whether this transition has an associated field screen. |
| Is Available | Boolean | Whether this transition is currently available. |
| Is Initial | Boolean | Whether this is an initial (creation) transition. |
| Is Global | Boolean | Whether this transition is available from any status. |

## Changelog Entry
One field change from a Jira issue's history/changelog — one history record's multiple field changes
are flattened into one entry per field.

| Field | Type | Description |
|---|---|---|
| Id | Text | Synthesized as `<history id>-<field index>`. |
| Author Account Id | Text | References User.Account Id. |
| Author Display Name | Text | Author's display name. |
| Created | Date | When the change was made. |
| Field | Text | The field that changed. |
| Field Type | Text | Jira's internal field-type discriminator. |
| From Value | Text | Raw previous value. |
| From Display Value | Text | Human-readable previous value. |
| To Value | Text | Raw new value. |
| To Display Value | Text | Human-readable new value. |
