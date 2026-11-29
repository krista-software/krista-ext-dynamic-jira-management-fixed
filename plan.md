# Dynamic Jira Project Management Extension — Implementation Plan

## Extension summary

| | |
|---|---|
| Title | Dynamic Jira Management-Fixed |
| Module name (slug) | `dynamic-jira-management-fixed` |
| Version | 1.0.0 |
| Package | `app.krista.extensions.zzztestsandbox.zzzdeleteme.dynamicjiramanagementfixed` |
| Ecosystem | ZZZ Test Sandbox |
| Domain | ZZZ Delete Me |
| Provider | Jira (Atlassian Cloud), REST API v3 |

The extension lets users create, update, comment on, transition, assign, and search Jira tickets via
natural language, across any Jira Cloud project. Instead of one fixed ticket form, it discovers each
project + issue type's real field schema from Jira (create-metadata, field, field-context, and
field-context-option APIs) at the point of use, caches it briefly, and builds the create/update request
from that live schema — auto-populating what it safely can and asking the user only for whatever
mandatory field is still missing. This is the build's central architectural requirement, and every area
below is organized around it: discovery first, then the operations that consume the discovered schema.

## Authentication

**User's confirmed mechanisms:** `api-key`, `oauth2-client-credentials`, `oauth2-interactive` (all
three, no `basic`). Per the wizard rule, the primary `authPattern` recorded in `implementation-plan.json`
is **A** (the first-listed mechanism, `api-key`), but all three are in scope and will be built as
admin-selectable modes, not just the first:

- **`api-key` → own-credentials "API token" login** (Jira calls this Basic Auth under the hood — email +
  API token — but the wizard categorizes it as `api-key`, and that is what gets implemented): three
  connection fields — Host Url, Admin User Name (email), Admin Auth Token (secured).
- **`oauth2-interactive` → OAuth 2.0 three-legged (3LO)**: Client Id + Client Secret, an authorize
  redirect, and a per-user consent/token exchange.
- **`oauth2-client-credentials` → OAuth 2.0 two-legged (2LO) service-account mode**: the same Client
  Id/Secret plus a "Service Account" flag, used for unattended/background calls.

This is exactly the shape the **`krista-atlassian-sdk`** already provides for Atlassian products
(confirmed in `skills/adding-krista-atlassian-tabs/SKILL.md`, extracted from the real shipping `jira`
extension): one `BaseAtlassianAttributes` subclass with a `Credentials Mode` picker (api-key / own-OAuth /
managed-OAuth) and a `Service Account` boolean, `AbstractAtlassianOAuthService` for the 3LO/2LO token
lifecycle, and the SDK's pre-built Authentication + Audit Dashboard tabs. The build phase will migrate
onto this SDK rather than hand-rolling three separate auth code paths from the generic Pattern A/B/C
templates — it is the verified, already-correct way to combine all three modes for a Jira extension.
Required OAuth scopes: `read:jira-user`, `read:jira-work`, `write:jira-work`, `manage:jira-project`,
`offline_access`.

**cloudId resolution:** for OAuth modes, calls route through
`https://api.atlassian.com/ex/jira/{cloudId}/rest/api/3/...`, with `cloudId` resolved once per
connection from `GET https://api.atlassian.com/oauth/token/accessible-resources`. For the api-key
(email + token) mode, calls go directly to `https://{site}.atlassian.net/rest/api/3/...`.

## Domain reuse

`domain-catalog.json` reports **`found: false`** for ecosystem "ZZZ Test Sandbox" / domain "ZZZ Delete
Me" — this ecosystem/domain has never been through a real global-catalog publish, so there is nothing to
reuse and no per-item reuse question was needed. Every entity and request in this plan is **new**.

In the spirit of the reuse guidance anyway, every entity is named for its generic business concept, not
the vendor — `User`, `Project`, `Issue`, `Comment`, `Transition`, `Component`, `Version`, `Priority`,
`Issue Type`, `Field Schema`, `Changelog Entry` — matching the naming style already used in the
framework's own verified Jira reference snippets (`Entity(Issue)`, not `Entity(Jira Issue)`), so a future
extension in this domain can reuse these instead of inventing its own.

## Areas, requests, and endpoints

### Setup
| Request | Inputs | Output | Endpoint | Reused? |
|---|---|---|---|---|
| Test Connection | — | Success, Message | `GET /myself` | New |
| Health Check | — | Is Healthy, Heap Used MB, Details | `GET /myself` (optional ping) | New |

### User & Identity
| Request | Inputs | Output | Endpoint | Reused? |
|---|---|---|---|---|
| Get Current Jira User | — | `Entity(User)` | `GET /myself` | New |
| Search Jira Users | Query, Max Results | `[ Entity(User) ]` + Count | `GET /user/search` | New |

### Project Discovery
| Request | Inputs | Output | Endpoint | Reused? |
|---|---|---|---|---|
| List Jira Projects | Search Query, Start At, Max Results | `[ Entity(Project) ]` + Count + Has More | `GET /project/search` | New |
| Get Project Details | Project Key | `Entity(Project)` | `GET /project/{projectIdOrKey}` | New |
| Get Project Priorities | Start At, Max Results | `[ Entity(Priority) ]` + Count | `GET /priority/search` | New |
| Get Project Components | Project Key | `[ Entity(Component) ]` + Count | `GET /project/{projectIdOrKey}/components` | New |
| Get Project Versions | Project Key | `[ Entity(Version) ]` + Count | `GET /project/{projectIdOrKey}/versions` | New |

### Issue Type & Schema Discovery — the core requirement
| Request | Inputs | Output | Endpoint | Reused? |
|---|---|---|---|---|
| Get Issue Types For Project | Project Key | `[ Entity(Issue Type) ]` + Count | `GET /issue/createmeta/{projectIdOrKey}/issuetypes` | New |
| Discover Issue Create Field Schema | Project Key, Issue Type | `[ Entity(Field Schema) ]` + Count | `GET /issue/createmeta/{projectIdOrKey}/issuetypes/{issueTypeId}`, enriched via `/field/{fieldId}/context` + `/context/{contextId}/option` when needed | New |
| Get Issue Edit Field Schema | Issue Key | `[ Entity(Field Schema) ]` + Count | `GET /issue/{issueIdOrKey}/editmeta` | New |

`GET /field` (all fields), `GET /field/{fieldId}/context`, and `GET /field/{fieldId}/context/{contextId}/option`
from the Phase-0 API inventory are **not** separate catalog requests — they are internal lookups the
schema-discovery business logic calls as needed (e.g. when a custom select/multi-select field's allowed
values are context-dependent rather than inlined in the createmeta response). Same for the OAuth
`accessible-resources` call, which is pure connection plumbing. This is a deliberate consolidation, not a
dropped endpoint — each of those four calls is exercised by `Discover Issue Create Field Schema` and/or
`Get Issue Edit Field Schema`.

### Issue Management
| Request | Inputs | Output | Endpoint | Reused? |
|---|---|---|---|---|
| Create Jira Issue | Project Key, Issue Type, Summary, Description, Priority, Assignee Account Id, Labels, Components, Due Date, Additional Fields (FreeForm) | `Entity(Issue)` + Success + Issue Key + Issue Url | `POST /issue` | New |
| Update Jira Issue | Issue Key, Summary, Description, Priority, Labels, Additional Fields (FreeForm) | `Entity(Issue)` + Success | `PUT /issue/{issueIdOrKey}` | New |
| Get Issue Details | Issue Key | `Entity(Issue)` | `GET /issue/{issueIdOrKey}` | New |
| Get Issue Changelog | Issue Key, Start At, Max Results | `[ Entity(Changelog Entry) ]` + Count + Has More | `GET /issue/{issueIdOrKey}/changelog` | New |

`Additional Fields` is the generic, schema-driven escape hatch (`FreeForm`, keyed by Jira fieldId) that
carries whatever mandatory/optional/custom field the discovered schema calls for beyond the small set of
universally-common named inputs — this is the same shape as the framework's own verified "Update an
issue" snippet (`Custom Fields` FreeForm input, extracted from the real shipping `jira` extension), not
an invented pattern.

### Comment Management
| Request | Inputs | Output | Endpoint | Reused? |
|---|---|---|---|---|
| Add Comment | Issue Key, Comment Text, Visibility Role | `Entity(Comment)` | `POST /issue/{issueIdOrKey}/comment` | New |
| Get Comments | Issue Key, Start At, Max Results, Order By | `[ Entity(Comment) ]` + Count + Has More | `GET /issue/{issueIdOrKey}/comment` | New |
| Get Latest N Comments | Issue Key, Count | `[ Entity(Comment) ]` | `GET /issue/{issueIdOrKey}/comment` (newest-first, truncated) | New |

### Workflow Management
| Request | Inputs | Output | Endpoint | Reused? |
|---|---|---|---|---|
| Get Available Transitions | Issue Key | `[ Entity(Transition) ]` | `GET /issue/{issueIdOrKey}/transitions` | New |
| Transition Issue Status | Issue Key, Transition Name, Comment Text, Additional Fields | `Entity(Issue)` + Success + New Status | `POST /issue/{issueIdOrKey}/transitions` | New |

Status is **never** written directly — `Transition Issue Status` always resolves the requested name
against `Get Available Transitions` first and rejects anything not currently valid.

### Assignment Management
| Request | Inputs | Output | Endpoint | Reused? |
|---|---|---|---|---|
| Assign Or Reassign Issue | Issue Key, Assignee Account Id | Success + `Entity(Issue)` | `PUT /issue/{issueIdOrKey}/assignee` | New |
| Unassign Issue | Issue Key | Success | `PUT /issue/{issueIdOrKey}/assignee` (accountId=null) | New |
| Search Assignable Users | Project Key, Issue Key, Query, Max Results | `[ Entity(User) ]` + Count | `GET /user/assignable/search` | New |

"Assign to me" is handled at the conversation level by resolving `Get Current Jira User` first, then
calling `Assign Or Reassign Issue` with that account id — no separate request needed for it.

### Search
| Request | Inputs | Output | Endpoint | Reused? |
|---|---|---|---|---|
| Search Jira Issues (JQL) | Project Key, Issue Key, Status, Reporter, Assignee, Priority, Issue Type, Labels, Components, Created/Updated After/Before, Due Date, Resolution, Text Search, Sort By, Sort Direction, Max Results, Page Token | `[ Entity(Issue) ]` + Count + Next Page Token + Is Last | `POST /search/jql` | New |

Uses Jira's current enhanced-search endpoint (`/search/jql`, token-based pagination) rather than the
deprecated offset-based `/search`. The JQL string is always built server-side from the structured filter
inputs above — never from raw user-supplied JQL text — specifically to keep filter values from being
able to inject extra JQL clauses.

## Entities (11, all new)

| Entity | Searchable (EntityStore) | Key fields |
|---|---|---|
| User | No | Account Id, Display Name, Email Address, Active, Time Zone |
| Project | No | Id, Key, Name, Project Type, Lead, Url |
| Issue Type | No | Id, Name, Description, Is Subtask |
| Component | No | Id, Name, Description |
| Version | No | Id, Name, Released, Archived, Release Date |
| Priority | No | Id, Name, Icon Url |
| Field Schema | No | Field Id, Field Name, Required, Field Type, Custom Field Type, Default Value (FreeForm), Allowed Values (FreeForm) |
| **Issue** | **Yes** | Key, Summary, Description, Status, Priority, Reporter, Assignee, Labels, Components, Fix Versions, dates, Custom Fields (FreeForm) |
| Comment | No | Id, Author, Body, Created/Updated, Visibility Role |
| Transition | No | Id, Name, To Status Name/Category, Has Screen |
| Changelog Entry | No | Id, Author, Created, Field, From/To (value + display) |

`Field Schema`'s `Default Value` / `Allowed Values` and `Issue`'s `Custom Fields` are `FreeForm`
deliberately — a Jira field's default/allowed-value shape genuinely varies by field type (a plain string
for a text field, `{accountId}` for a user picker, an array of `{id, value}` for a multi-select), and
custom fields vary per project by design. Every other field is a typed scalar or a `[ { Key: Type } ]`
inline list — no entity nests another entity (illegal per the framework; `Components`/`Fix Versions` on
`Issue` are inline `[ { Id: Text, Name: Text } ]`, not `[ Entity(Component) ]`).

Only **Issue** gets `supportStore = true` / an `EntityStore` (entity search) — it is the one object users
need to resolve/search generically across the conversation; the reference-data entities
(Project/Component/Version/Priority/Issue Type) are returned by their own list requests and don't need an
independent search store.

## Capabilities

| Capability | Enabled | Why |
|---|---|---|
| Entity search | Yes | `Issue` is the primary searchable business object (entity-search-implementation skill, Phase 5a) |
| Webhooks / WAIT_FOR_EVENT | No | nothing in scope needs the extension to wait on a Jira-pushed event |
| MCP (`tool = true`) | Yes | the create/update/comment/transition/assign/search/details requests are meaningful AI-agent actions; Setup/Health-check and low-level schema-discovery plumbing stay off or minimal |
| Solutions tab | No | not requested |
| File handling | No | no attachment upload/download in scope |

## Schema caching

Per the requirement's Section 6, `Discover Issue Create Field Schema` / `Get Issue Edit Field Schema`
cache by **Project Key + Issue Type**, with a configurable refresh interval (connection-level setting,
default proposed: 60 minutes) and an explicit refresh path whenever Jira reports a stale/invalid field in
a create or update call — covered in the business-logic implementation phase, not a separate catalog
request.

## Placeholder IDs — must replace before deploy

- `@Domain` id, `ecosystemId`, and `ecosystemVersion` for "ZZZ Test Sandbox" / "ZZZ Delete Me" — this
  ecosystem/domain has never been published (`domain-catalog.json` `found: false`), so there are no
  registered IDs to copy from a sibling extension. The build will mint stable placeholder UUIDs so the
  code compiles; they **must** be swapped for the real registered values before this extension can bind
  in Krista.
- Note for the author: "ZZZ Test Sandbox" / "ZZZ Delete Me" read as throwaway/test entries (the domain
  name is literally "Delete Me"). Worth confirming this is the intended long-term home before deploying
  anything built here, independent of the placeholder-ID issue above.
