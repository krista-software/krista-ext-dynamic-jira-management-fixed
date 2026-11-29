# Configuration

The extension is configured through the **Setup** tab in Krista. Configuration is stored per-invoker
— each invoker keeps its own independent connection and settings.

## Setup tab fields

| Field | Required | Default | Description |
|-------|----------|---------|-------------|
| Auth Mode | Yes | -- | One of `API Token`, `OAuth 2.0 (Interactive)`, `OAuth 2.0 (Client Credentials)`. Selects which of the fields below apply. |
| Jira Site URL | Required for API Token mode | -- | Your Jira Cloud site, e.g. `https://yourcompany.atlassian.net`. Must start with `https://`. |
| Account Email | Required for API Token mode | -- | The Atlassian account email the API Token belongs to. |
| API Token | Required for API Token mode | -- | A secured Atlassian API token. Sent as HTTP Basic auth (email:token). |
| OAuth Client Id | Required for either OAuth mode | -- | The OAuth 2.0 client id from your Atlassian Developer Console app. |
| OAuth Client Secret | Required for either OAuth mode | -- | A secured OAuth 2.0 client secret from the same app. |

## Required vs optional

The extension validates these fields on save, based on the selected Auth Mode:

1. **API Token mode** — Jira Site URL, Account Email, and API Token must all be present; Jira Site URL
   must start with `https://`.
2. **Either OAuth mode** — OAuth Client Id and OAuth Client Secret must both be present.

## Notes

- Only one Auth Mode is active per connection at a time. Changing Auth Mode on the Setup tab takes
  effect on the next catalog request.
- Schema discovery results (Discover Issue Create Field Schema / Get Issue Edit Field Schema) are
  cached in memory for 60 minutes per Project Key + Issue Type (or Issue Key), and are refreshed
  automatically whenever Jira reports a field-validation error, so a stale schema is never used to
  silently reject a valid request for long.
