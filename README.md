# NotePersona

Multi-user AI study note generator and active-recall revision platform for placement preparation (**DSA**, **Aptitude**, and **Core CS**), featuring text, voice dump, and image OCR inputs, personal style profiles & style cloning, time-window filtering (Last 7 / 30 / 60 days), and 5-minute Spacebar flashcards.

## Architecture

- **`/server-spring`**: Java 21 + Spring Boot 3.x REST API with Spring Security (JWT), Spring Data JPA, PostgreSQL, and direct Gemini REST API integration (`RestClient` + JSON schema).
- **`/client`**: React 19 + Vite + Tailwind CSS v4 + React Router + Lucide React (Light/Dark editorial theme).
- **Database**: Cloud Neon PostgreSQL (or local PostgreSQL).

---

## Local Development

### 1. Backend (`/server-spring`)

```powershell
cd server-spring
copy .env.example .env
# Fill in DATABASE_URL, DB_USERNAME, DB_PASSWORD, GEMINI_API_KEY, and JWT_SECRET in server-spring/.env

$env:JAVA_HOME = "C:\Program Files\Java\jdk-25" # or JDK 21+
.\mvnw.cmd spring-boot:run
```

Run backend tests (uses H2 in PostgreSQL mode):

```powershell
.\mvnw.cmd test
```

### 2. Frontend (`/client`)

```powershell
cd client
npm install
npm run dev
```

Open `http://localhost:5173`. Vite proxies `/api/*` requests to `http://localhost:8080`.

---

## Production Deployment

### 1. Database (Neon PostgreSQL)
1. Create a PostgreSQL database on **Neon**.
2. Convert the JDBC connection string to `jdbc:postgresql://<host>/<db>?sslmode=require` and set `DB_USERNAME` and `DB_PASSWORD`.
3. Hibernate (`spring.jpa.hibernate.ddl-auto=update`) initializes the schema automatically on startup (see [schema.sql](server-spring/src/main/resources/schema.sql) for reference).

### 2. Backend (Render / Railway via Docker)
1. Create a new Web Service with **Root Directory** set to `server-spring` and runtime **Docker** (uses [Dockerfile](server-spring/Dockerfile)).
2. Configure environment variables:
   - `PORT=8080`
   - `DATABASE_URL=jdbc:postgresql://<host>/<db>?sslmode=require`
   - `DB_USERNAME=<neon-user>`
   - `DB_PASSWORD=<neon-password>`
   - `GEMINI_API_KEY=<your-gemini-api-key>`
   - `GEMINI_MODEL=gemini-2.5-flash`
   - `JWT_SECRET=<strong-32+-byte-random-secret>`
   - `JWT_EXPIRATION_MS=86400000`
   - `CORS_ORIGIN=https://your-frontend.vercel.app`

### 3. Frontend (Vercel)
1. Import the repository into **Vercel** with **Root Directory** set to `client` (SPA routing handled by [vercel.json](client/vercel.json)).
2. Build Command: `npm run build` | Output Directory: `dist`.
3. Set environment variable:
   - `VITE_API_BASE_URL=https://your-backend.onrender.com` (no trailing slash)
4. Deploy, then add your Vercel URL to `CORS_ORIGIN` on the backend.
