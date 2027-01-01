<p align="center">
  <a href="https://note-persona.vercel.app"><img src="docs/images/banner.png" alt="NotePersona: Solve it once. Never forget it. Next to the text, the app shows the optimal solution of a note with its steps and Java code." width="100%"></a>
</p>

<p align="center">
  <b>NotePersona finds the DSA problems you solve on LeetCode, CodeChef, GeeksforGeeks and more, and writes a full revision note for each of them.</b>
</p>

<p align="center">
  <a href="https://note-persona.vercel.app"><img src="https://img.shields.io/badge/Live_App-2455E6?style=for-the-badge&logo=vercel&logoColor=white" alt="Live App"></a>
  <a href="#features"><img src="https://img.shields.io/badge/Features-56627A?style=for-the-badge" alt="Features"></a>
  <a href="#architecture"><img src="https://img.shields.io/badge/Architecture-56627A?style=for-the-badge" alt="Architecture"></a>
  <a href="#run-locally"><img src="https://img.shields.io/badge/Run_locally-56627A?style=for-the-badge" alt="Run locally"></a>
</p>

> [!NOTE]
> **Live app:** https://note-persona.vercel.app
>
> The free backend server sleeps when nobody uses it. The first request can take about 50 seconds, sometimes a little longer.

## Why I built it

- After a hard problem, nobody wants to spend 20 more minutes on a clean note.
- Without a note, the idea is often forgotten before the interview.
- So I built an app that writes the note by itself and helps you revise it.

## How it works

1. **Connect your username.** Type your public username for one or more coding platforms. The app never asks for a password.
2. **Solve as usual.** NotePersona looks for new solved problems every hour, and also when you open the app.
3. **Revise.** The note waits in the right topic folder, with the brute force, the optimal solution, a dry run and the edge cases.

## Screenshots

All pictures show demo data.

**Dashboard:** what you solved today, your streak, the last 30 days and the newest notes.

<img src="docs/images/dashboard.png" alt="Dashboard with 3 problems solved today, a streak of 12 days, a chart of the last 30 days, the topics and the recent problems" width="100%">

**Opened note:** every solution has its steps, the code, and the time and space it needs.

<img src="docs/images/note.png" alt="Opened note on the Optimal tab with three steps, the Java code, O(n) time and O(1) space" width="100%">

<table>
  <tr>
    <td width="50%"><img src="docs/images/landing.png" alt="Landing page with the text Solve it once. Never forget it. and a sample note for Two Sum"><br><b>Landing page</b> with a sample note to try</td>
    <td width="50%"><img src="docs/images/folders.png" alt="My Notes with 17 topic folders, a search field and three filters"><br><b>My Notes:</b> one folder for each topic</td>
  </tr>
  <tr>
    <td><img src="docs/images/revise.png" alt="Quick Revise card that shows only the problem, with the button Show answer"><br><b>Quick Revise:</b> think first, then open the answer</td>
    <td><img src="docs/images/dark-mode.png" alt="The opened note Trapping Rain Water in dark mode"><br><b>Dark mode</b></td>
  </tr>
  <tr>
    <td colspan="2"><img src="docs/images/mobile.png" alt="Three phone screens: the dashboard, an opened note and Quick Revise"><br><b>On the phone:</b> dashboard, opened note and Quick Revise</td>
  </tr>
</table>

## Features

- **Automatic notes:** for the problems you solve on LeetCode, GeeksforGeeks, CodeChef, HackerRank and Codeforces, from the day you connect.
- **Full solutions:** from brute force to optimal, with code in Java, C++ or Python, Big-O, a dry run and edge cases.
- **Your own input:** paste rough notes or code, speak, or upload a photo.
- **Your style:** choose one of four note styles, or let the app copy the style of your own notes.
- **Topic folders:** every note goes into one of 20 topics. Search, and filter by days, platform and difficulty.
- **Quick Revise:** notes you never revised come first, then the ones you revised the longest time ago.
- **Dashboard:** solved today, streak, last 30 days, topics and platforms on one page.
- **Every screen:** light and dark mode, on the phone, the tablet and the desktop.

## Tech stack

| Part | Technologies |
| --- | --- |
| **Frontend** | ![React 19](https://img.shields.io/badge/React_19-61DAFB?style=for-the-badge&logo=react&logoColor=black) ![JavaScript](https://img.shields.io/badge/JavaScript-F7DF1E?style=for-the-badge&logo=javascript&logoColor=black) ![Vite 6](https://img.shields.io/badge/Vite_6-9135FF?style=for-the-badge&logo=vite&logoColor=white) ![Tailwind CSS 4](https://img.shields.io/badge/Tailwind_CSS_4-06B6D4?style=for-the-badge&logo=tailwindcss&logoColor=white) ![React Router 7](https://img.shields.io/badge/React_Router_7-CA4245?style=for-the-badge&logo=reactrouter&logoColor=white) ![Radix UI](https://img.shields.io/badge/Radix_UI-161618?style=for-the-badge&logo=radixui&logoColor=white) ![Mermaid](https://img.shields.io/badge/Mermaid-FF3670?style=for-the-badge&logo=mermaid&logoColor=white) |
| **Backend** | ![Java 21](https://img.shields.io/badge/Java_21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white) ![Spring Boot 3.5](https://img.shields.io/badge/Spring_Boot_3.5-6DB33F?style=for-the-badge&logo=springboot&logoColor=white) ![Spring Security](https://img.shields.io/badge/Spring_Security-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white) ![Hibernate](https://img.shields.io/badge/Hibernate-59666C?style=for-the-badge&logo=hibernate&logoColor=white) ![JWT](https://img.shields.io/badge/JWT-000000?style=for-the-badge&logo=jsonwebtokens&logoColor=white) ![JUnit 5](https://img.shields.io/badge/JUnit_5-25A162?style=for-the-badge&logo=junit5&logoColor=white) |
| **Database** | ![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?style=for-the-badge&logo=postgresql&logoColor=white) ![Neon](https://img.shields.io/badge/Neon-34D59A?style=for-the-badge&logo=neon&logoColor=white) |
| **AI** | ![Google Gemini](https://img.shields.io/badge/Google_Gemini-8E75B2?style=for-the-badge&logo=googlegemini&logoColor=white) |
| **Deployment** | ![Vercel](https://img.shields.io/badge/Vercel-000000?style=for-the-badge&logo=vercel&logoColor=white) ![Render](https://img.shields.io/badge/Render-000000?style=for-the-badge&logo=render&logoColor=white) ![Docker](https://img.shields.io/badge/Docker-6172FF?style=for-the-badge&logo=docker&logoColor=white) ![GitHub Actions](https://img.shields.io/badge/GitHub_Actions-2088FF?style=for-the-badge&logo=githubactions&logoColor=white) |

Also used: Spring Data JPA, jsoup (reads the HTML of the platforms), shadcn/ui, Lucide icons and highlight.js (code colors).

## Architecture

```mermaid
flowchart LR
  web["React website<br/>on Vercel"] -->|"JSON and JWT"| api["Spring Boot API<br/>on Render"]
  job["GitHub Action<br/>every hour"] -->|"start the sync"| api
  api -->|"users, notes, problems"| db[("PostgreSQL<br/>on Neon")]
  api -->|"problem text"| ai["Google Gemini"]
  api -->|"public profiles"| sites["LeetCode, GeeksforGeeks,<br/>CodeChef, HackerRank,<br/>Codeforces"]
```

The website talks only to the backend, so the keys for Gemini and the database stay on the server. All addresses of the backend are in [docs/API.md](docs/API.md).

## How an automatic note is made

```mermaid
sequenceDiagram
  participant A as GitHub Action
  participant S as Spring Boot
  participant P as Coding platform
  participant G as Gemini
  participant D as PostgreSQL
  A->>S: Start the sync
  S->>P: Read the newest solved problems
  S->>D: Save new problems as PENDING
  Note over S,G: One background thread writes one note at a time
  S->>P: Read the problem text
  S->>G: Send the problem, style and language
  G-->>S: Note as JSON
  S->>D: Save the note and set READY
```

Opening the app or pressing "Sync now" starts the same steps. If Gemini is busy, the problem stays PENDING and the next sync tries again.

## Engineering highlights

- **One class for each platform.** All five implement the same `PlatformClient` interface. If a platform changes its website, only one class must be fixed.
- **One background thread for notes.** Writing a note with Gemini takes time, so it happens in the background and nobody waits for it. One note at a time also avoids too many requests to Gemini.
- **No duplicates.** A unique constraint and a row lock in PostgreSQL make sure that a solved problem is saved once and never gets two automatic notes, even if two servers work at the same moment.
- **Users see only their own data.** The user id comes from the JWT, never from the request. The id of another user's note gives 404, as if the note did not exist.
- **Structured JSON from Gemini.** The request has a response schema, and the server refuses a note without code for the brute force or the optimal solution. So the website always knows what it gets.
- **182 backend tests.** They use an in-memory database and fake answers from Gemini and the platforms, so they need no PostgreSQL, no key and no real platform.

## Project structure

```text
client/                  React website
└── src/
    ├── pages/           one file for each screen
    ├── components/      the parts of the screens
    ├── hooks/           the logic of the screens
    ├── services/        calls to the backend
    ├── context/         login, theme and shared data
    ├── constants/       lists and labels
    └── utils/           small helper functions
server-spring/           Spring Boot backend
├── src/main/java/com/notepersona/
│   ├── controller/      receives the requests
│   ├── service/         the logic
│   ├── repository/      database queries
│   ├── entity/          database tables
│   ├── dto/             request and response data
│   ├── mapper/          turns data into another form
│   ├── client/          one class for each coding platform
│   ├── scheduler/       starts the hourly sync
│   ├── security/        login with JWT
│   ├── config/          settings
│   ├── enums/           fixed values
│   └── exception/       error messages for the user
├── src/main/resources/  settings and SQL files
└── src/test/            the tests
docs/                    API, deployment and pictures
.github/workflows/       the hourly job
```

## Run locally

You need Java 21+, Node.js 22+, PostgreSQL and a Gemini API key. First create an empty database with the name `notepersona`. The backend creates the tables by itself.

**1. Backend**

```powershell
git clone https://github.com/purnakoppadi/NotePersona.git
cd NotePersona/server-spring
copy .env.example .env
```

Fill in `server-spring/.env`:

| Variable | Fill in | Value |
| --- | --- | --- |
| `DATABASE_URL` | Yes | `jdbc:postgresql://localhost:5432/notepersona` |
| `DB_USERNAME` | Yes | The user of your PostgreSQL |
| `DB_PASSWORD` | Yes | The password of this user |
| `GEMINI_API_KEY` | Yes | Your key from Google AI Studio |
| `JWT_SECRET` | Yes | A random text with at least 32 characters |
| `SYNC_SECRET` | No | Only for the hourly job on GitHub |
| `PORT` | Ready | `8080` |
| `CORS_ORIGIN` | Ready | Address of the website: `http://localhost:5173` |
| `GEMINI_MODEL` | Ready | `gemini-3.5-flash-lite` |
| `JWT_EXPIRATION_MS` | Ready | How long a login is valid: `86400000` is 24 hours |
| `PLATFORM_SYNC_ENABLED` | Ready | `true`: the server looks for solved problems by itself |
| `PLATFORM_SYNC_INTERVAL` | Ready | How often it looks: `1h` |

Then start it with `.\mvnw.cmd spring-boot:run`. The tests run with `.\mvnw.cmd test`. On Mac or Linux, use `cp` and `sh mvnw`.

**2. Frontend**, in a second terminal

```powershell
cd NotePersona/client
npm install
npm run dev
```

Open http://localhost:5173. To put your own copy online, read [docs/DEPLOYMENT.md](docs/DEPLOYMENT.md).

## Author

**Purna Sai Koppadi** · [github.com/purnakoppadi](https://github.com/purnakoppadi)
