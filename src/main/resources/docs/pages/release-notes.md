# Release Notes

- **Developer Name**: Krista Extension Builder
- **Krista Service APIs Java**: 1.0.126
- **Global Catalog Version**: Not Available

## v1.0.0 (November 2026)

Initial release — a schema-driven Jira Cloud extension that discovers each project + issue type's real
field metadata instead of using a fixed ticket form.

### New Features
* Dynamic project, issue-type, and field-schema discovery (create and edit), cached by Project Key +
  Issue Type (or Issue Key) with a 60-minute refresh and automatic invalidation on a stale-schema error.
* Ticket creation and update built from the discovered schema, with local mandatory-field validation
  before any Jira call.
* Comment management (add, paginated retrieval, latest-N).
* Workflow management via validated transitions — status is never written directly.
* Assignment management (assign, reassign, unassign) with assignable-user validation.
* JQL-based search across projects with combinable structured filters, sorting, and pagination — the
  JQL is always built server-side from filters, never from raw caller text.
* Ticket details and changelog retrieval.
* Entity search (KME) on the Issue entity.
* Three admin-selectable authentication modes: API Token, OAuth 2.0 (Interactive), and OAuth 2.0
  (Client Credentials).

### Resolved Bugs
* Not Available (initial release).

### Dependency Updates
* Not Available (initial release).

### Known Issues
* Entity-search pagination (via the generic Issue EntityStore) always starts from the first page of a
  given query — Jira's current search API is cursor/token-based, not offset-based. Deep pagination is
  available through the dedicated Search Jira Issues (JQL) request, which exposes the real
  Next Page Token.
* OAuth 2.0 (Client Credentials) mode's support depends on how the Atlassian Developer Console app is
  configured; Atlassian does not universally guarantee this grant type for all app types.

### Limitations and Caveats
* Requires Jira Cloud (REST API v3). Jira Server/Data Center is out of scope.
* "Additional Fields" values are supplied as plain text and coerced to the field's discovered Jira
  schema type — deeply nested or multi-level custom field shapes beyond option/array/user/priority/
  number/string references may need the field's native Jira value shape typed in directly.
