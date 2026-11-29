# Authentication

Dynamic Jira Management-Fixed supports three authentication modes, selected via the **Auth Mode**
field on the Setup tab. All three run through the standard Setup tab — there is no separate custom
Authentication tab for this extension.

## API Token (recommended for a single Jira account)

1. Sign in to [id.atlassian.com/manage-profile/security/api-tokens](https://id.atlassian.com/manage-profile/security/api-tokens)
   and create an API token.
2. Note the Atlassian account email the token belongs to.
3. On the Setup tab, set **Auth Mode** to `API Token`, then fill in **Jira Site URL**, **Account
   Email**, and **API Token**.

The extension sends these as HTTP Basic authentication directly against
`https://<your-site>.atlassian.net/rest/api/3`.

## OAuth 2.0 (Interactive) — three-legged, per-connection sign-in

1. Create an OAuth 2.0 (3LO) app at [developer.atlassian.com/console/myapps](https://developer.atlassian.com/console/myapps).
2. Add the Jira platform REST API and enable the scopes listed below.
3. Register the callback URL the extension's Setup tab shows after you select this mode and save —
   it is per-invoker (`https://<host>/rest/jiraauth/callback`).
4. On the Setup tab, set **Auth Mode** to `OAuth 2.0 (Interactive)`, fill in **OAuth Client Id** and
   **OAuth Client Secret**, and save. The next catalog request (or Test Connection) opens Atlassian's
   consent screen; after you approve, the extension stores the access/refresh token pair and resolves
   the authorized Jira site automatically.

## OAuth 2.0 (Client Credentials) — unattended/service access

1. Use the same Developer Console app as above (or a dedicated one).
2. On the Setup tab, set **Auth Mode** to `OAuth 2.0 (Client Credentials)` and fill in **OAuth Client
   Id**/**OAuth Client Secret**.
3. The extension exchanges these directly for a token on each request — no browser step. Whether
   Atlassian issues client-credentials tokens depends on how your app is configured; if Test Connection
   fails in this mode, confirm with Atlassian that your app supports this grant type.

## Required scopes / permissions

| Scope | Why it's needed |
|---|---|
| `read:jira-user` | Resolve the current user, search/validate users and assignees. |
| `read:jira-work` | Read projects, issue types, fields, issues, comments, transitions, changelog, search. |
| `write:jira-work` | Create/update issues, add comments, execute transitions, assign/unassign. |
| `manage:jira-project` | Field/field-context/field-context-option lookups used by schema discovery. |
| `offline_access` | Obtain a refresh token for OAuth 2.0 (Interactive) mode. |

## Verifying

Run **Test Connection** in the Setup area. A successful result confirms the credentials and
connectivity against `GET /myself`; a failure returns an actionable message (e.g. missing
credentials, 401 unauthorized, or — for OAuth Interactive mode on first use — a sign-in prompt).
