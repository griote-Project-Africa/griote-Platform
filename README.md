# Griote Project

**The home of African academic knowledge: master's and doctoral theses, checked by hand and shared.**

[![Website](https://img.shields.io/website?url=https%3A%2F%2Fgriote-project.lescracks.com&label=website&up_message=online&down_message=offline)](https://griote-project.lescracks.com)
[![API](https://img.shields.io/badge/dynamic/json?url=https%3A%2F%2Fapi-griote.lescracks.com%2Fapi%2Fcategories&query=%24.length&label=API%20online%20%C2%B7%20domains&color=brightgreen)](https://api-griote.lescracks.com/api/categories)
[![Deploy](https://github.com/griote-Project-Africa/griote-Platform/actions/workflows/deploy.yml/badge.svg?branch=main)](https://github.com/griote-Project-Africa/griote-Platform/actions/workflows/deploy.yml)
[![Last commit](https://img.shields.io/github/last-commit/griote-Project-Africa/griote-Platform/main)](https://github.com/griote-Project-Africa/griote-Platform/commits/main)
[![Commit activity](https://img.shields.io/github/commit-activity/m/griote-Project-Africa/griote-Platform)](https://github.com/griote-Project-Africa/griote-Platform/pulse)

![Java 21](https://img.shields.io/badge/Java-21-437291)
![Spring Boot 3](https://img.shields.io/badge/Spring%20Boot-3.5-6DB33F)
![React 18](https://img.shields.io/badge/React-18-087EA4)
![TypeScript](https://img.shields.io/badge/TypeScript-5.9-3178C6)
![Tailwind CSS 4](https://img.shields.io/badge/Tailwind%20CSS-4-0F766E)
![PostgreSQL 16](https://img.shields.io/badge/PostgreSQL-16-4169E1)

**Visit the platform: [griote-project.lescracks.com](https://griote-project.lescracks.com)**

## The project

Too many theses defended on the continent stay on a faculty shelf and are never read beyond the
jury. Griote Project gives them a lasting archive. A member deposits a master's or doctoral thesis,
the team checks it by hand against proofs of identity, enrolment and defence, and the work is then
published: its description is open to everyone, its full text to members.

Like the griot who carried memory through speech, the platform carries it through today's tools.

## Our vision

| | |
| --- | --- |
| **Preserve** | Every defended work deserves a durable, verified archive. |
| **Innovate** | Build open services, starting with Griote AI, designed for African languages, disciplines and realities, so that African research feeds the technologies that talk about it. |
| **Promote** | Give research an audience, a recognised author and people to talk to, and build ties between universities of the continent and the world. |

## What the platform offers

| For | |
| --- | --- |
| **Visitors** | browse theses by domain, level and keyword; read the blog and the announcements |
| **Members** | deposit a thesis with its documents and proofs, follow its review, read full texts, comment on articles |
| **Verified authors** | a public page, and messages from readers through the platform without exposing their address |
| **The team** | review deposits document by document, write and schedule articles and announcements, follow activity, audience and platform health |

## Status

**In production** since December 2026.

| | |
| --- | --- |
| Website | https://griote-project.lescracks.com |
| API | https://api-griote.lescracks.com/api |
| Interface language | French |
| Delivery | every merge into `main` is deployed automatically |
| Backups | database and files, every night |

The badges at the top of this page show the current state of the website, the API and the last
deployment.

## The code in numbers

Measured in December 2026.

| | |
| --- | --- |
| Business modules in the API | 8 |
| REST routes | more than 100 |
| Automated backend tests | more than 400 |
| Database migrations | 14 |
| Spaces of the web app | public, member, back office |

## Documentation

| Guide | Content |
| --- | --- |
| [Installation](docs/installation.md) | run the platform locally |
| [Backend architecture](docs/architecture-backend.md) | modules, layers, security, data |
| [Frontend architecture](docs/architecture-frontend.md) | spaces, folders, conventions |
| [API overview](docs/api.md) | routes and access rules |
| [Deployment and operations](docs/deployment.md) | releases, secrets, backups |
| [Monitoring](monitoring/README.md) | metrics, logs, alerts |
| [Contributing](CONTRIBUTING.md) | branches, commits, pull requests |

## Developers

<table>
  <tr>
    <td align="center" width="220">
      <img src="docs/images/brandon-kamga.jpg" width="140" alt="Brandon Kamga"><br>
      <strong>Brandon Kamga</strong><br>
      Developer · Vice-president<br>
      <a href="https://github.com/brandonkamga237">GitHub</a> ·
      <a href="https://www.linkedin.com/in/brandon-duclerc-tamwa-kamga/">LinkedIn</a>
    </td>
    <td align="center" width="220">
      <img src="docs/images/idriss-nango.jpg" width="140" alt="Idriss Nango"><br>
      <strong>Idriss Nango</strong><br>
      Developer · Vice-president<br>
      <a href="https://www.linkedin.com/in/idriss-nango-706abb253">LinkedIn</a>
    </td>
  </tr>
</table>

The whole team is presented on the
[executive board page](https://griote-project.lescracks.com/a-propos/bureau-executif).

## Contributing

Contributions are welcome: branch off `develop`, commit in small steps and open a pull request.
Start with [CONTRIBUTING.md](CONTRIBUTING.md).
