# Usage Guide

Once the Vertex server is running (default: `http://localhost:9000`), you can use the following features via a web browser.

## Home Page

The home page (`/`) displays a paginated list of recently asked questions. Click any question title to view its details and answers.

## User Authentication

- **Register:** Create a new account using the registration form.
- **Login:** Log in with your credentials. An OAuth authorization flow is also available for external authentication providers (see `app/views/oauthAuthorize.scala.html`).

## Asking a Question

Navigate to the "Ask a Question" page (usually accessible from the navigation bar) and fill in the title and body. After submission, the new question will appear on the home page.

## Viewing and Answering Questions

On a question’s detail page (`/questions/:id`), you can:

- Read the full question and its answers.
- Post a new answer using the answer form.
- Add comments to the question or to individual answers.
- Upvote or downvote questions and answers (using the scripts in `public/javascripts/vote.js`).

## User Profiles

Click on a username anywhere in the application to visit that user’s profile. The profile page (`/users/:username`) shows their activity, including questions asked and answers given. You can edit your own profile via the "Edit Profile" link (see `app/views/editProfile.scala.html`).

## Theme Toggle

The UI supports light and dark modes. Click the theme toggle button (implemented in `public/javascripts/theme.js`) to switch between themes. Your preference is saved and applied on subsequent visits.

## Pagination

Long lists of questions or answers are paginated. Use the pagination controls at the bottom of the list (see `app/views/components/pagination.scala.html`).

## Not Found

If you visit a non‑existent page, a custom 404 page is shown (see `app/views/notFound.scala.html`).

## JavaScript Interactivity

Interactive features (voting, commenting) rely on the JavaScript files in `public/javascripts`. Ensure your browser does not block these scripts for full functionality.