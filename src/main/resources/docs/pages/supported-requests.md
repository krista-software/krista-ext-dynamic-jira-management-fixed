# Supported Requests

Dynamic Jira Management-Fixed exposes **25 catalog requests** across **13 areas**. Each links to its
detailed page.

## Setup
| Request | Type | Description |
|---|---|---|
| [Test Connection](pages/TestConnection.md) | QUERY_SYSTEM | Validates connectivity and authentication. |
| [Health Check](pages/HealthCheck.md) | CHANGE_SYSTEM | Reports extension and Jira connectivity health. |

## Current User
| Request | Type | Description |
|---|---|---|
| [Get Current Jira User](pages/GetCurrentJiraUser.md) | QUERY_SYSTEM | The Jira identity behind this connection. |

## Users
| Request | Type | Description |
|---|---|---|
| [Search Jira Users](pages/SearchJiraUsers.md) | QUERY_SYSTEM | Search users by name/email. |
| [Search Assignable Users](pages/SearchAssignableUsers.md) | QUERY_SYSTEM | Users assignable to a project/issue. |

## Projects
| Request | Type | Description |
|---|---|---|
| [List Jira Projects](pages/ListJiraProjects.md) | QUERY_SYSTEM | Projects accessible to this connection. |
| [Get Project Details](pages/GetProjectDetails.md) | QUERY_SYSTEM | Details for one project. |

## Projects & Metadata
| Request | Type | Description |
|---|---|---|
| [Get Project Priorities](pages/GetProjectPriorities.md) | QUERY_SYSTEM | Site-wide priority levels. |
| [Get Project Components](pages/GetProjectComponents.md) | QUERY_SYSTEM | Components on a project. |
| [Get Project Versions](pages/GetProjectVersions.md) | QUERY_SYSTEM | Fix versions/releases on a project. |

## Issue Types & Schema
| Request | Type | Description |
|---|---|---|
| [Get Issue Types For Project](pages/GetIssueTypesForProject.md) | QUERY_SYSTEM | Issue types available on a project. |

## Schema Discovery
| Request | Type | Description |
|---|---|---|
| [Discover Issue Create Field Schema](pages/DiscoverIssueCreateFieldSchema.md) | QUERY_SYSTEM | Dynamic create-time field schema. |
| [Get Issue Edit Field Schema](pages/GetIssueEditFieldSchema.md) | QUERY_SYSTEM | Dynamic edit-time field schema. |

## Issues
| Request | Type | Description |
|---|---|---|
| [Create Jira Issue](pages/CreateJiraIssue.md) | CHANGE_SYSTEM | Creates a ticket from the discovered schema. |
| [Update Jira Issue](pages/UpdateJiraIssue.md) | CHANGE_SYSTEM | Updates only the fields supplied. |
| [Get Issue Details](pages/GetIssueDetails.md) | QUERY_SYSTEM | Full details for one issue. |

## History
| Request | Type | Description |
|---|---|---|
| [Get Issue Changelog](pages/GetIssueChangelog.md) | QUERY_SYSTEM | Field-change history. |

## Comments
| Request | Type | Description |
|---|---|---|
| [Add Comment](pages/AddComment.md) | CHANGE_SYSTEM | Adds a comment. |
| [Get Comments](pages/GetComments.md) | QUERY_SYSTEM | Paginated comment retrieval. |
| [Get Latest N Comments](pages/GetLatestNComments.md) | QUERY_SYSTEM | Most recent N comments. |

## Workflow
| Request | Type | Description |
|---|---|---|
| [Get Available Transitions](pages/GetAvailableTransitions.md) | QUERY_SYSTEM | Transitions valid right now. |
| [Transition Issue Status](pages/TransitionIssueStatus.md) | CHANGE_SYSTEM | Executes a validated transition. |

## Assignment
| Request | Type | Description |
|---|---|---|
| [Assign Or Reassign Issue](pages/AssignOrReassignIssue.md) | CHANGE_SYSTEM | Assigns/reassigns a ticket. |
| [Unassign Issue](pages/UnassignIssue.md) | CHANGE_SYSTEM | Removes the current assignee. |

## Search
| Request | Type | Description |
|---|---|---|
| [Search Jira Issues (JQL)](pages/SearchJiraIssuesJql.md) | QUERY_SYSTEM | Structured, injection-safe JQL search. |
