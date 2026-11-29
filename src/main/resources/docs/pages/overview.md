# Overview

Dynamic Jira Management-Fixed connects Krista to **Atlassian Jira Cloud** via its REST API v3. Use it
to create, update, comment on, transition, assign, and search Jira tickets directly from Krista
workflows and conversations — without maintaining a separate fixed ticket form per project.

Jira projects are not all alike: one project's "Bug" issue type can require a field another project
doesn't even have. Instead of a single static schema, this extension discovers each project + issue
type's real, current field requirements directly from Jira at the moment a ticket is created or
edited, and builds the request from that live schema.

## Use cases

- **Create a ticket from a plain-language request** — the extension auto-populates what it safely can
  (reporter from the signed-in user, project defaults, labels/components when unambiguous) and asks
  only for whatever mandatory field is still missing.
- **Update, comment on, and manage existing tickets** — without relying on the creation schema.
- **Move a ticket through its workflow** — by requesting a valid transition, never by writing the
  status field directly.
- **Assign, reassign, or unassign** — and validate the target user first.
- **Search across projects** — by status, assignee, reporter, priority, labels, dates, and free text.
- **Retrieve full ticket details and history** — including comments and the field-change changelog.

## What you can do

The extension exposes **25 requests** across **13 areas** — see
[Supported Requests](pages/supported-requests.md) for the full list, or the sidebar for each request's
detailed page.

## Before you start

1. Obtain credentials — see [Authentication](pages/Authentication.md).
2. Configure the Setup tab — see [Configuration](pages/ExtensionConfiguration.md).
3. Run **Test Connection** (Setup area) to verify connectivity.
4. For ticket creation, call **List Jira Projects** → **Get Issue Types For Project** →
   **Discover Issue Create Field Schema** before **Create Jira Issue**, so mandatory fields are known
   up front.
