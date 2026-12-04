---
name: seo-page
description: Make a public Griote page visible to search engines. Use whenever an indexable public page or a new slug-based content type (article, depot, announcement) is added.
---

# Search visibility

## What exists

The site is a client-rendered SPA: a crawler that does not execute JavaScript receives the shell
of `frontend/index.html` on every route. That file carries the title, description, Open Graph and
canonical tags that every page inherits, plus `public/og-image.png` and `public/favicon.svg`.

## For a new public page

1. Give the page its own title and description at the top of the component, so a crawler that
   runs JavaScript, and a person sharing the link, see the right ones.
2. Articles, depots and announcements are addressed by id today; the API also returns a `slug`
   for articles and depots. A page that must be indexed uses the slug in its URL.
3. Only published content is public: the API never returns a draft, pending or rejected item to
   a visitor, so never link one.

## Not in place yet

A server-rendered snapshot for crawlers that do not run JavaScript, and a sitemap, do not exist.
Adding them is a feature of its own: plan it with the `feature-planner` agent, with the backend
rendering the snapshot from the `content` and `depot` application services (never from their
tables) and nginx routing bot user-agents to it.
