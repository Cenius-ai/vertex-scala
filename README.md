# Vertex — Scala monitoring dashboard reference implementation

**Vertex** is a free, open-source monitoring dashboard written in Scala. Vertex is a developer Q&A forum built with Play (Scala) and H2 in-memory DB. Every Vertex file — code, design, seeded demo data — ships in this repository under the Apache-2.0 license. Self-host it, or [remix Vertex on cenius.ai](https://cenius.ai/marketplace/p/vertex?ref=gh&utm_campaign=vertex-scala) to get a custom build with full rebrand rights.


[![License: Apache 2.0](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE) ![Stack](https://img.shields.io/badge/Stack-Scala-3b82f6) [![Built with cenius.ai](https://img.shields.io/badge/Built%20with-cenius.ai-8b5cf6)](https://cenius.ai)

[![Open in cenius.ai](https://img.shields.io/badge/▶%20Open%20%26%20edit%20in-cenius.ai-8b5cf6?style=for-the-badge)](https://cenius.ai/marketplace/p/vertex?ref=gh&utm_campaign=vertex-scala)

> **▶ [Open & edit in cenius.ai](https://cenius.ai/marketplace/p/vertex?ref=gh&utm_campaign=vertex-scala)** — one click to an editable workspace: describe changes in plain English, get an instant preview, one-click deploy and host. Modifications made on the platform come with full rebrand & relicense rights.

_Local clone? See [Quick start](#quick-start) below. cenius.ai is the zero-setup path._

## Demo

![Vertex — monitoring dashboard](.github/media/poster.png)

![Vertex demo — monitoring dashboard built with Scala](.github/media/hero_flagship.gif)

▶ **[See it in action](https://cenius.ai/marketplace/p/vertex?ref=gh&utm_campaign=vertex-scala)** — full demo on the project page · [MP4](.github/media/demo.mp4)

## Screenshots

<img src=".github/media/shot-1.png" width="32%" alt="Vertex monitoring dashboard screenshot 1"/> <img src=".github/media/shot-2.png" width="32%" alt="Vertex monitoring dashboard screenshot 2"/> <img src=".github/media/shot-3.png" width="32%" alt="Vertex monitoring dashboard screenshot 3"/>

## Quick start

```bash
./install.sh   # installs dependencies + seeds demo data
```

See [`INSTALL.md`](INSTALL.md) for full setup and usage instructions.

## Usage guide

Once the Vertex server is running (default: `http://localhost:9000`), you can use the following features via a web browser.

### Home Page

The home page (`/`) displays a paginated list of recently asked questions. Click any question title to view its details and answers.

### User Authentication

- **Register:** Create a new account using the registration form.
- **Login:** Log in with your credentials. An OAuth authorization flow is also available for external authentication providers (see `app/views/oauthAuthorize.scala.html`).

### Asking a Question

Navigate to the "Ask a Question" page (usually accessible from the navigation bar) and fill in the title and body. After submission, the new question will appear on the home page.

### Viewing and Answering Questions

On a question’s detail page (`/questions/:id`), you can:

- Read the full question and its answers.
- Post a new answer using the answer form.
- Add comments to the question or to individual answers.
- Upvote or downvote questions and answers (using the scripts in `public/javascripts/vote.js`).

### User Profiles

Click on a username anywhere in the application to visit that user’s profile. The profile page (`/users/:username`) shows their activity, including questions asked and answers given. You can edit your own profile via the "Edit Profile" link (see `app/views/editProfile.scala.html`).

### Theme Toggle

The UI supports light and dark modes. Click the theme toggle button (implemented in `public/javascripts/theme.js`) to switch between themes. Your preference is saved and applied on subsequent visits.

_Full guide: [`USAGE.md`](USAGE.md)_

## Features

- GitHub OAuth Sign-In
- User Profile Viewing and Editing
- Post a Question
- Post an Answer
- Voting on Content
- Commenting
- Dark Mode Toggle

## Architecture

Everything runs out of the box: a Scala codebase (106 files). `./install.sh` gets you from a fresh clone to a running instance with sample data in a single step. Top-level layout: `app/`, `conf/`, `data/`, `project/`, `public/`. Full setup details: [`INSTALL.md`](INSTALL.md).

## FAQ

### How do I get Vertex running locally?

It runs entirely on your own machine. Clone, run `./install.sh`, and follow [`INSTALL.md`](INSTALL.md) — the whole stack is in this repo, no external dependencies required.

### What license does Vertex use?

Yes — it ships under the Apache-2.0 license, which permits commercial use, modification and redistribution. The full text is in [LICENSE](LICENSE).

### How do I make Vertex my own brand?

Rebranding is straightforward under the MIT license — change what you want in the source. Or [open it on cenius.ai](https://cenius.ai/marketplace/p/vertex?ref=gh&utm_campaign=vertex-scala): the platform handles the changes and grants full rebrand rights on the result.

### Is Vertex editable without a developer?

The easiest route: [visit the project on cenius.ai](https://cenius.ai/marketplace/p/vertex?ref=gh&utm_campaign=vertex-scala), tell the platform what to change, and collect the updated build. No source-editing needed.

### What is Vertex built with?

The app is built with Scala. What you see in this repo is the full production source, demo data included. Highlights include voting on Content.

## License & rebranding

Released under the [Apache License 2.0](LICENSE) (© 2026 Cenius AI) — free for personal and commercial use. The Cenius name/logo are trademarks (see NOTICE).

**Need a customized version?** [Remix this app on cenius.ai](https://cenius.ai/marketplace/p/vertex?ref=gh&utm_campaign=vertex-scala) — modifications made on the platform come with **full rebrand & relicense rights** over your derivative.

## Built with cenius.ai

This entire application — code, design, seeded demo data — was generated on **[cenius.ai](https://cenius.ai)** from a plain-English description.

- 🚀 [Build your own app on cenius.ai](https://cenius.ai)
- 🎛️ [Remix Vertex on the marketplace](https://cenius.ai/marketplace/p/vertex?ref=gh&utm_campaign=vertex-scala) — open it in a workspace, prompt for changes, and ship your own version.

More open-source apps: [the Cenius-ai catalog](https://github.com/Cenius-ai) · [showcase index](https://github.com/Cenius-ai/showcase)
