# NotePersona

*Turn messy code, voice notes, and screenshots into structured placement revision decks—tailored to the way you learn.*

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

Placement preparation across **DSA**, **Aptitude**, and **Core CS** fails at revision time for three predictable reasons:

1. **Too much friction after solving a problem** — After debugging a hard problem or finishing a mock test, nobody wants to spend 20 minutes formatting clean study docs.
2. **Generic notes don't stick** — Some learners remember visual dry-run flowcharts, others want ultra-dense cheat sheets, and others need exam-trap callouts.
3. **Last-week amnesia** — Solving 10–15 problems a week doesn't help if half of them are forgotten before interview day.

**NotePersona fixes all three in seconds:** dump rough code, speak a quick Voice Dump, or upload a whiteboard/problem screenshot, and NotePersona converts it into subject-accurate, style-matched revision cards backed by a 5-minute spaced-repetition deck.

---

## Key Features

- **Zero-Effort Multi-Modal Capture:** Paste raw text or rough code, dictate hands-free via **Voice Dump** (Web Speech API), or upload PNG/JPEG/WEBP screenshots for **Screenshot/Whiteboard OCR** using Google Gemini.
- **Strict Subject Separation:** Dedicated input fields, card labels, and AI system prompts for:
  - **DSA:** Algorithmic patterns, clean multi-line indented code (`Java`, `C++`, `Python`), edge cases, Big-O complexity, and Mermaid dry-run flowcharts.
  - **Aptitude:** Pure math formulas, speed shortcuts, common exam traps, and step-by-step arithmetic solved examples—with zero stray programming code.
  - **Core CS:** OS, DBMS, Computer Networks, and OOPs definitions, key differences, real-world analogies, SQL snippets (when relevant), and interview gotchas.
- **Style Profiles & Style Cloning:** Save default coding language and learning style (`Cheat Sheet`, `Visual Trace`, `Exam Traps`, `Beginner`), or paste one of your own past notes to extract reusable custom instructions automatically.
- **Time-Window Practice & Revision Filters:** Filter your saved library and launch revision decks for **All Time**, **Last 7 Days**, **Last 30 Days**, or **Last 60 Days** with one click (*Revise This Set*).
- **5-Minute Quick Revise:** Spaced-repetition flashcards prioritized by `last_revised_at ASC NULLS FIRST, created_at ASC`, with `Space` to reveal, `Got It (Mark Revised)`, `Skip for Now`, and a live progress bar.
- **Multi-User Auth & Isolation:** Stateless JWT authentication (`BCrypt` password hashing + `OncePerRequestFilter`) with every profile, note, and revision query strictly scoped to the authenticated user in PostgreSQL.
- **Editorial Light / Dark Mode:** Clean developer-grade UI with persistent `localStorage` theme preference.

---

## Tech Stack & Architecture

| Layer | Technologies |
| --- | --- |
| **Frontend** | React 19, Vite, Tailwind CSS v4, React Router, Mermaid flowcharts, Lucide Icons |
| **Backend** | Java 21, Spring Boot 3.5.6, Spring Security, JWT (`jjwt`), Spring Data JPA |
| **Database** | PostgreSQL (Neon Serverless) |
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
├── client/                         # React + Vite frontend (Vercel)
│   ├── public/
│   ├── src/
│   │   ├── components/             # NoteForm, NotePreview, NotesDashboard, QuickReviseView, StyleProfileView
│   │   ├── constants/              # Subject options, styles, time windows, card labels
│   │   ├── context/                # AuthContext (JWT session) & ThemeContext (Light/Dark)
│   │   ├── pages/                  # LandingPage, LoginPage, RegisterPage, AppPage
│   │   └── services/               # Fetch API client with Bearer token & 401 handling
│   ├── index.html
│   ├── package.json
│   ├── vercel.json                 # SPA rewrite rules
│   └── vite.config.js              # Local /api proxy to localhost:8080
├── server-spring/                  # Java Spring Boot backend (Render / Docker)
│   ├── src/main/java/com/notepersona/
│   │   ├── config/                 # AppProperties, NoteConstants, RestClientConfig
│   │   ├── controller/             # AuthController, ProfileController, NotesController, HealthController
│   │   ├── dto/                    # Request & response records
│   │   ├── entity/                 # User, StyleProfile, Note JPA entities
│   │   ├── exception/              # GlobalExceptionHandler (@RestControllerAdvice)
│   │   ├── repository/             # Spring Data JPA repositories
│   │   ├── security/               # SecurityConfig, JwtService, JwtAuthenticationFilter
│   │   └── service/                # AuthService, ProfileService, NoteService, GeminiService, PromptBuilder
│   ├── src/main/resources/         # application.yml & schema.sql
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
| `POST /api/auth/register` | Public | Register user, create 3 default subject style profiles, return `{ token, user }` |
| `POST /api/auth/login` | Public | Authenticate user credentials and return `{ token, user }` |
| `GET /api/auth/me` | JWT | Return current authenticated user |
| `GET /api/profile` | JWT | Fetch user defaults (`coding_language`, `default_style`) & subject `style_profiles` |
| `PUT /api/profile` | JWT | Update user defaults and per-subject `custom_instructions` |
| `POST /api/profile/clone-style` | JWT | Analyze a sample note via Gemini and return 2–4 actionable style rules |
| `POST /api/notes/generate` | JWT | Generate a structured 9-field study note (`DSA`, `Aptitude`, or `Core CS`) |
| `POST /api/notes/generate-from-media` | JWT | Multimodal note generation from uploaded PNG/JPEG/WEBP image (max 5 MB) |
| `GET /api/notes` | JWT | List user notes with optional `subject`, `tag`, `search`, and `days` filters |
| `POST /api/notes` | JWT | Save a generated note for the authenticated user |
| `POST /api/notes/{id}/regenerate` | JWT | Regenerate a saved note in another learning style |
| `DELETE /api/notes/{id}` | JWT | Delete a user-owned note |
| `GET /api/notes/revision-deck` | JWT | Fetch spaced-repetition deck (`limit`, `subject`, `days`) |
| `PATCH /api/notes/{id}/revise` | JWT | Update `last_revised_at` timestamp after reviewing a card |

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
GEMINI_MODEL=gemini-2.5-flash
JWT_SECRET=replace-with-a-32-plus-byte-random-secret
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

## Author

**Purna Sai Koppadi**  
GitHub: https://github.com/purnakoppadi
