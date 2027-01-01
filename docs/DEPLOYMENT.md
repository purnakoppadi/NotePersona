# Deployment

How NotePersona runs online, and how to set up your own copy. [Back to the README](../README.md)

| Part | Runs on | Folder |
| --- | --- | --- |
| Website: https://note-persona.vercel.app | Vercel | `client` |
| Backend: `https://notepersona.onrender.com` ([health check](https://notepersona.onrender.com/api/health)) | Render, with Docker | `server-spring` |
| Database | Neon (PostgreSQL) | |
| Hourly job | GitHub Actions | `.github/workflows` |

Vercel and Render are connected to this repository. A push to `main` updates both.

## 1. Database on Neon

Create an empty PostgreSQL database. The backend creates the tables at its first start. Later it only adds new tables and columns, and it never deletes any.

## 2. Backend on Render

1. Create a **Web Service** from this repository, with the root directory `server-spring` and the language **Docker**. Java and Maven are already in the [Dockerfile](../server-spring/Dockerfile).
2. Set the health check path to `/api/health`.
3. Add these environment variables:

| Variable | Needed | Value |
| --- | --- | --- |
| `DATABASE_URL` | Yes | `jdbc:postgresql://<host>/<database>?sslmode=require` |
| `DB_USERNAME`, `DB_PASSWORD` | Yes | The login of the database |
| `GEMINI_API_KEY` | Yes | The key from Google AI Studio |
| `JWT_SECRET` | Yes | A random text with at least 32 characters. Without it, the server does not start. |
| `CORS_ORIGIN` | Yes | The address of the website, for example `https://note-persona.vercel.app`. Use commas for more than one. |
| `SYNC_SECRET` | For the hourly job | See below |
| `GEMINI_MODEL` | No | Default: `gemini-3.5-flash-lite` |
| `JWT_EXPIRATION_MS` | No | How long a login is valid. Default: `86400000` (24 hours) |
| `PLATFORM_SYNC_ENABLED`, `PLATFORM_SYNC_INTERVAL` | No | The sync inside the server. Default: `true` and `1h` |

Render sets `PORT` by itself.

The free server sleeps when nobody uses it. The next request wakes it up, which can take about 50 seconds or a little longer.

## 3. Website on Vercel

1. Import this repository with the root directory `client`.
2. Add the environment variable `VITE_API_BASE_URL` with the address of the backend, without a slash at the end.

[vercel.json](../client/vercel.json) sends every address to `index.html`, so a page like `/app/notes` also opens after a reload.

## Hourly sync

The backend looks for new solved problems every hour, but Render's free server sleeps when nobody uses it. The GitHub workflow [hourly-sync.yml](../.github/workflows/hourly-sync.yml) wakes it up and starts the sync at minute 17 of every hour.

1. Create a long random secret, for example in PowerShell with `[guid]::NewGuid().ToString("N") + [guid]::NewGuid().ToString("N")`.
2. In Render, add the environment variable `SYNC_SECRET` with this value.
3. In GitHub, open **Settings → Secrets and variables → Actions** and add two secrets: `BACKEND_URL` (for example `https://notepersona.onrender.com`) and `SYNC_SECRET` with the same value.
4. Open **Actions → Hourly sync → Run workflow** to test it.

If `SYNC_SECRET` is empty on the server, `/api/internal/sync` always answers 401.

GitHub can start a planned job late, or leave one out. This is no problem: every sync reads the newest solved problems again, so it also finds the ones from before. The app also starts a sync when it is opened.

## Databases from the first platform version

A database that was already used when the app only knew LeetCode, GeeksforGeeks and CodeChef refuses the new platforms. Run [drop-platform-checks.sql](../server-spring/src/main/resources/drop-platform-checks.sql) once on it. It only removes these three old rules, never deletes data, and is safe to run twice. New databases do not need it.
