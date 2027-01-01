# NotePersona

*Turn messy code, voice notes, and screenshots into structured DSA revision decks—tailored to the way you learn.*

![Java 21](https://img.shields.io/badge/Java-21-0F766E?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot 3.5.6](https://img.shields.io/badge/Spring%20Boot-3.5.6-0F766E?style=flat-square&logo=springboot&logoColor=white)
![React + Vite](https://img.shields.io/badge/React%20%2B%20Vite-19%20%2F%206-0F766E?style=flat-square&logo=react&logoColor=white)
![Tailwind CSS](https://img.shields.io/badge/Tailwind%20CSS-v4-0F766E?style=flat-square&logo=tailwindcss&logoColor=white)
![PostgreSQL Neon](https://img.shields.io/badge/PostgreSQL-Neon-0F766E?style=flat-square&logo=postgresql&logoColor=white)
![Google Gemini API](https://img.shields.io/badge/Google%20Gemini-API-0F766E?style=flat-square&logo=googlegemini&logoColor=white)
![JWT Auth](https://img.shields.io/badge/Auth-JWT-0F766E?style=flat-square&logo=jsonwebtokens&logoColor=white)

### Live Demo

- **Live App:** https://note-persona.vercel.app
- **Backend API:** https://notepersona.onrender.com
- **Health Check:** https://notepersona.onrender.com/api/health

> **Note:** The backend is hosted on Render's free tier, so the first request after inactivity may take ~50 seconds to wake up.

---

## The Problem & Solution

**DSA** interview preparation fails at revision time for three predictable reasons:

1. **Too much friction after solving a problem** — After debugging a hard problem, nobody wants to spend 20 minutes formatting clean study docs.
2. **Generic notes don't stick** — Some learners remember visual dry-run flowcharts, others want ultra-dense cheat sheets, and others need edge-case callouts.
3. **Last-week amnesia** — Solving 10–15 problems a week doesn't help if half of them are forgotten before interview day.

**NotePersona fixes all three in seconds:** dump rough code, speak a quick Voice Dump, or upload a whiteboard/problem screenshot, and NotePersona converts it into accurate, style-matched revision cards backed by a 5-minute spaced-repetition deck.

---

## Key Features

- **Zero-Effort Multi-Modal Capture:** Paste raw text or rough code, dictate hands-free via **Voice Dump** (Web Speech API), or upload PNG/JPEG/WEBP screenshots for **Screenshot/Whiteboard OCR** using Google Gemini.
- **Built for DSA:** Every note has a problem summary, the core intuition, the **Brute Force**, **Better**, and **Optimal** solutions with full code (`Java`, `C++`, `Python`), steps, and the reason for the Big-O, a dry run, edge cases, and key takeaways. The Visual style also adds a Mermaid flowchart.
- **Automatic Category Folders:** Gemini puts every note into one of 20 categories (Stack, Graph, Dynamic Programming, ...). My Notes shows them as folders with note counts, and you can change the category of a note at any time.
- **Automatic Notes from Coding Platforms:** Type your username or paste your public profile link for LeetCode, GeeksforGeeks, CodeChef, HackerRank, or Codeforces. The app looks for newly solved problems every hour and writes their notes in the background, starting with the problems of the day you connect. It only reads public data and never asks for a password.
- **Style Profiles & Style Cloning:** Save default coding language and learning style (`Cheat Sheet`, `Visual Trace`, `Exam Traps`, `Beginner`), or paste one of your own past notes to extract reusable custom instructions automatically.
- **Time-Window Practice & Revision Filters:** Filter your folders and notes and launch revision decks by the day a problem was solved for **All Time**, **Last 7 Days**, **Last 30 Days**, or **Last 60 Days** with one click (*Revise This Set* uses the selected category and days).
- **Quick Revise:** Choose a folder and days, then go through one card at a time. First you see only the problem, so you can think, and `Space` shows the full note. Notes you never revised come first (`last_revised_at ASC NULLS FIRST, created_at ASC`), and a progress bar shows how far you are.
- **Multi-User Auth & Isolation:** Stateless JWT authentication (`BCrypt` password hashing + `OncePerRequestFilter`) with every profile, note, and revision query strictly scoped to the authenticated user in PostgreSQL.
- **Editorial Light / Dark Mode:** Clean developer-grade UI with persistent `localStorage` theme preference.

---

## Tech Stack & Architecture

| Layer | Technologies |
| --- | --- |
| **Frontend** | React 19, Vite, Tailwind CSS v4, shadcn/ui (Radix UI), React Router, highlight.js (code colors), Mermaid flowcharts, Lucide Icons |
| **Backend** | Java 21, Spring Boot 3.5.6, Spring Security, JWT (`jjwt`), Spring Data JPA |
| **Database** | PostgreSQL (Neon Serverless) |
| **HTML Parser** | jsoup (reads problem statements and the CodeChef table) |
| **AI** | Google Gemini REST API (`RestClient` + structured JSON `responseSchema`) |
| **Deployment** | Vercel (`/client`), Render + Docker (`/server-spring`) |

```mermaid
flowchart LR
  C["React + Vite (Vercel)"] -->|"HTTPS + JWT Bearer"| S["Spring Boot REST API (Render / Docker)"]
  S -->|"Spring Data JPA"| D["Neon PostgreSQL"]
  S -->|"RestClient JSON Schema"| G["Google Gemini API"]
```

---

## Project Structure

```text
NotePersona/
├── .github/workflows/
│   └── hourly-sync.yml             # Wakes up the backend every hour and starts the sync
├── client/                         # React + Vite frontend (Vercel)
│   ├── src/
│   │   ├── components/
│   │   │   ├── ui/                 # Common parts: Button, Card, Input, Select, Tabs, Badge, Dialog, Toast, PageHeader, ...
│   │   │   ├── layout/             # AppLayout, AuthLayout, MainMenu, MobileBar, Logo, ThemeToggle
│   │   │   ├── landing/            # One file for each section of the start page, and the live demo note
│   │   │   ├── dashboard/          # Numbers, activity, recent problems, topics and platforms
│   │   │   ├── generate/           # The form (text, voice, photo, style, language) and the new note
│   │   │   ├── notes/              # My Notes (filters, folders, list) and the opened note (menu, solution tabs, code box, flowchart)
│   │   │   ├── revise/             # Quick Revise: start, card, buttons and end
│   │   │   ├── problems/           # Solved problems, grouped by day
│   │   │   └── profile/            # Coding platforms, note style (with Clone My Style) and account
│   │   ├── constants/              # Styles, languages, categories, time windows, labels & the sample data of the start page
│   │   ├── context/                # AuthContext (JWT session), ThemeContext (Light/Dark) & AppDataContext (data for several pages)
│   │   ├── hooks/                  # The logic of each screen, for example useDashboard, useNotes, useGenerator, useRevision, useNoteStyle
│   │   ├── pages/                  # LandingPage, LoginPage, RegisterPage, and one page for each /app URL
│   │   ├── services/               # Fetch API client with Bearer token & 401 handling
│   │   ├── utils/                  # Note text, Copy Markdown, note filters, code colors, flowcharts, dates & "25 minutes ago"
│   │   └── index.css               # All colors, fonts and base styles
│   ├── index.html
│   ├── package.json
│   ├── vercel.json                 # SPA rewrite rules
│   └── vite.config.js              # Local /api proxy to localhost:8080
├── server-spring/                  # Java Spring Boot backend (Render / Docker)
│   ├── src/main/java/com/notepersona/
│   │   ├── client/                 # PlatformClient, LeetCodeClient, GeeksForGeeksClient, CodeChefClient, HackerRankClient, CodeforcesClient
│   │   ├── config/                 # AppProperties, NoteConstants, IndiaTime, BackgroundConfig, PlatformHttpConfig
│   │   ├── controller/             # AuthController, ProfileController, NotesController, PlatformController, ProblemController, DashboardController, InternalSyncController, HealthController
│   │   ├── dto/                    # Request & response records
│   │   ├── entity/                 # User, StyleProfile, Note, PlatformAccount, SolvedProblem JPA entities
│   │   ├── enums/                  # Platform, NoteStatus, SolvedDay
│   │   ├── exception/              # GlobalExceptionHandler (@RestControllerAdvice)
│   │   ├── mapper/                 # NoteMapper, PlatformMapper (entity to DTO), HtmlMapper (HTML to text)
│   │   ├── repository/             # Spring Data JPA repositories
│   │   ├── scheduler/              # PlatformSyncScheduler (every hour)
│   │   ├── security/               # SecurityConfig, JwtService, JwtAuthenticationFilter
│   │   └── service/                # AuthService, ProfileService, NoteService, GeminiService, HealthService, PromptBuilder, PlatformService, PlatformSyncService, InternalSyncService, AutoNoteService, ProfileLinkReader, DashboardService
│   ├── src/main/resources/         # application.yml, schema.sql & drop-platform-checks.sql
│   ├── src/test/java/com/notepersona/ # Integration & unit tests (H2 PostgreSQL mode)
│   ├── Dockerfile                  # Multi-stage Eclipse Temurin 21 build/runtime
│   └── pom.xml
├── .gitattributes
├── .gitignore
└── README.md
```

---

## API Endpoints Overview

| Method & Path | Auth | Description |
| --- | --- | --- |
| `GET /api/health` | Public | Service health check (`status`, `geminiConfigured`, `database`) |
| `POST /api/auth/register` | Public | Register user, create a default style profile, return `{ token, user }` |
| `POST /api/auth/login` | Public | Authenticate user credentials and return `{ token, user }` |
| `GET /api/auth/me` | JWT | Return current authenticated user |
| `GET /api/profile` | JWT | Fetch user defaults (`coding_language`, `default_style`) & `custom_instructions` |
| `PUT /api/profile` | JWT | Update user defaults and `custom_instructions` |
| `POST /api/profile/clone-style` | JWT | Analyze a sample note via Gemini and return 2–4 actionable style rules |
| `POST /api/notes/generate` | JWT | Generate a detailed DSA note (brute force, better, optimal, dry run, category) |
| `POST /api/notes/generate-from-media` | JWT | Multimodal note generation from uploaded PNG/JPEG/WEBP image (max 5 MB) |
| `GET /api/notes` | JWT | List user notes with optional `category`, `tag`, `search`, and `days` filters |
| `GET /api/notes/categories` | JWT | Count the notes of each category, with optional `days` |
| `POST /api/notes` | JWT | Save a generated note for the authenticated user |
| `POST /api/notes/{id}/regenerate` | JWT | Regenerate a saved note in another learning style |
| `PATCH /api/notes/{id}/category` | JWT | Move a note to another category |
| `DELETE /api/notes/{id}` | JWT | Delete a user-owned note |
| `GET /api/notes/revision-deck` | JWT | Fetch spaced-repetition deck (`limit`, `category`, `days`) |
| `PATCH /api/notes/{id}/revise` | JWT | Update `last_revised_at` timestamp after reviewing a card |
| `GET /api/platforms` | JWT | One row for each coding platform, connected or not |
| `POST /api/platforms` | JWT | Check a username or profile link, then connect the platform or change its username |
| `DELETE /api/platforms/{id}` | JWT | Remove a coding profile (notes are kept) |
| `POST /api/platforms/sync` | JWT | Look for new solved problems now |
| `GET /api/problems` | JWT | Solved problems of the last 7 days (Indian time) with their note status |
| `POST /api/problems/{id}/note` | JWT | Create or retry the note of a solved problem |
| `GET /api/dashboard` | JWT | All Dashboard numbers: solved problems, notes, streaks, platforms, topics, the last 30 days, and the latest 10 problems |
| `POST /api/internal/sync` | `X-Sync-Secret` header | Start the sync of all users in the background |

---

## Local Setup

### Prerequisites
- **Java 21+** (for `/server-spring`)
- **Node.js 18+** & **npm** (for `/client`)
- **PostgreSQL** (local instance or Neon PostgreSQL connection)
- **Google Gemini API Key**

### 1. Backend (`/server-spring`)

```powershell
cd server-spring
copy .env.example .env
```

Fill in `server-spring/.env` with your local/Neon credentials and secrets:

```env
PORT=8080
DATABASE_URL=jdbc:postgresql://localhost:5432/notepersona
DB_USERNAME=postgres
DB_PASSWORD=your_postgres_password
GEMINI_API_KEY=your_gemini_api_key
GEMINI_MODEL=gemini-3.5-flash-lite
PLATFORM_SYNC_ENABLED=true
PLATFORM_SYNC_INTERVAL=1h
SYNC_SECRET=
JWT_SECRET=replace-with-a-random-text-of-at-least-32-characters
JWT_EXPIRATION_MS=86400000
CORS_ORIGIN=http://localhost:5173
```

Run the backend and test suite:

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

### 2. Frontend (`/client`)

```powershell
cd client
npm install
npm run dev
```

Open `http://localhost:5173`. In local development, Vite automatically proxies `/api/*` requests to `http://localhost:8080`.

---

## Hourly Sync on Render

The backend looks for new solved problems every hour, but Render's free server sleeps when nobody uses it. The GitHub workflow `hourly-sync.yml` wakes it up and starts the sync at minute 17 of every hour.

1. Create a long random secret, for example in PowerShell with `[guid]::NewGuid().ToString("N") + [guid]::NewGuid().ToString("N")`.
2. In Render, add the environment variable `SYNC_SECRET` with this value.
3. In GitHub, open **Settings → Secrets and variables → Actions** and add two secrets: `BACKEND_URL` (for example `https://notepersona.onrender.com`) and `SYNC_SECRET` with the same value.
4. Open **Actions → Hourly sync → Run workflow** to test it.

If `SYNC_SECRET` is empty on the server, `/api/internal/sync` always answers 401.

### Databases from the first platform version

A database that was already used when the app only knew LeetCode, GeeksforGeeks, and CodeChef refuses the new platforms. Run `server-spring/src/main/resources/drop-platform-checks.sql` once on it. It only removes these three old rules, never deletes data, and is safe to run twice. New databases do not need it.

---

## Author

**Purna Sai Koppadi**  
GitHub: https://github.com/purnakoppadi
