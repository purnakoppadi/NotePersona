# API

All addresses of the Spring Boot backend. [Back to the README](../README.md)

| Where | Address |
| --- | --- |
| Live | `https://notepersona.onrender.com` |
| Local | `http://localhost:8080` |
| Health check | https://notepersona.onrender.com/api/health |

- **Login:** register and login return a token. Send it with every request that needs a login: `Authorization: Bearer <token>`.
- **Own data only:** the server takes the user from the token. The id of another user's note, problem or platform gives 404.
- **Errors:** the answer is always JSON with a text for the user, for example `{ "status": 404, "error": "Note not found." }`.

## Health and account

| Method and path | Login | What it does |
| --- | --- | --- |
| `GET /api/health` | No | Service health check (`status`, `geminiConfigured`, `database`) |
| `POST /api/auth/register` | No | Register a user, create a default style profile, return `{ token, user }` |
| `POST /api/auth/login` | No | Check email and password, return `{ token, user }` |
| `GET /api/auth/me` | JWT | Return the logged-in user |
| `GET /api/profile` | JWT | Read the defaults (`coding_language`, `default_style`) and the `custom_instructions` |
| `PUT /api/profile` | JWT | Change the defaults and the `custom_instructions` |
| `POST /api/profile/clone-style` | JWT | Gemini reads a sample note and returns 2 to 4 clear style rules |

## Notes

| Method and path | Login | What it does |
| --- | --- | --- |
| `GET /api/notes/meta` | JWT | The four note styles and the three coding languages |
| `POST /api/notes/generate` | JWT | Generate a detailed DSA note (brute force, better, optimal, dry run, category). It is not saved yet. |
| `POST /api/notes/generate-from-media` | JWT | The same from an uploaded PNG, JPEG or WEBP image (max 5 MB), with or without text |
| `POST /api/notes` | JWT | Save a generated note |
| `GET /api/notes` | JWT | List the notes, with the optional filters `category`, `tag`, `search` and `days` |
| `GET /api/notes/categories` | JWT | Count the notes of each category, with optional `days` |
| `POST /api/notes/{id}/regenerate` | JWT | Write a saved note again in another style |
| `PATCH /api/notes/{id}/category` | JWT | Move a note to another category |
| `DELETE /api/notes/{id}` | JWT | Delete a note |
| `GET /api/notes/revision-deck` | JWT | The notes for Quick Revise: never revised notes first, then the ones revised the longest time ago (`limit` from 1 to 50, `category`, `days`) |
| `PATCH /api/notes/{id}/revise` | JWT | Mark a note as revised now (`last_revised_at`) |

## Coding platforms and dashboard

| Method and path | Login | What it does |
| --- | --- | --- |
| `GET /api/platforms` | JWT | One row for each coding platform, connected or not |
| `POST /api/platforms` | JWT | Check a username or profile link, then connect the platform or change its username |
| `DELETE /api/platforms/{id}` | JWT | Remove a coding profile (the notes are kept) |
| `POST /api/platforms/sync` | JWT | Look for new solved problems now |
| `GET /api/problems` | JWT | Solved problems of the last 7 days (Indian time) with their note status |
| `POST /api/problems/{id}/note` | JWT | Create the note of a solved problem, or try again after an error |
| `GET /api/dashboard` | JWT | All Dashboard numbers: solved problems, notes, streaks, platforms, topics, the last 30 days and the latest 10 problems |

## For the hourly job

| Method and path | Login | What it does |
| --- | --- | --- |
| `POST /api/internal/sync` | `X-Sync-Secret` header | Start the sync of all users in the background. It answers 401 if the secret is wrong, or if `SYNC_SECRET` is empty on the server. |
