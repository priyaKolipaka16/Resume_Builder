# SmartHire - Resume Screening and Job Recommendation System

Candidates register, confirm their email (OTP) and phone (SMS OTP), upload a PDF/DOCX resume, and get ranked job
recommendations with matched skills, missing skills and an explanation. Jobs come from the Adzuna API when configured;
otherwise clearly labelled **sample data** is shown.

| Part | Technology | Port |
|---|---|---|
| Frontend | React 18 + Vite | 5173 |
| Backend | Spring Boot 3.3, Spring Security + JWT, Spring Data JPA | 8080 |
| Database | MySQL 8 | 3306 |
| Resume parsing | Apache PDFBox (PDF), Apache POI (DOCX), built-in skill dictionary | - |

## Prerequisites
JDK 17+, Maven 3.9+, Node 18+, MySQL 8 running locally.

## 1. Configure the backend
The backend reads configuration from environment variables (see `backend/.env.example`). Nothing secret is stored in the repo.

Minimum to start (Linux/macOS):
```bash
export DB_USERNAME=root
export DB_PASSWORD='your-mysql-password'
export JWT_SECRET='at-least-32-random-characters-long-xxxxxxxx'
```
Windows PowerShell: `$env:DB_PASSWORD="..."` (same names).

To make OTP and live jobs work, also set:
- **Email OTP:** `MAIL_USERNAME`, `MAIL_PASSWORD` (Gmail app password), `MAIL_FROM`.
- **Phone OTP:** `TWILIO_ACCOUNT_SID`, `TWILIO_AUTH_TOKEN`, `TWILIO_VERIFY_SERVICE_SID` (a Twilio Verify service).
- **Live jobs:** `ADZUNA_APP_ID`, `ADZUNA_APP_KEY` (and optionally `ADZUNA_COUNTRY`, default `in`).

Without these, registration returns a clear 503 ("email sending is not configured"), phone verification returns 503, and
recommendations show labelled sample data. Nothing pretends to succeed.

## 2. Run the backend
```bash
cd backend
mvn spring-boot:run
```
The database `smarthire` is created on first start and tables are created by JPA (`ddl-auto: update`). Reference schema: `docs/schema.sql`.
Expected: log line "Started SmartHireApplication" and the server on http://localhost:8080.

Run unit tests: `mvn test`.

## 3. Run the frontend
```bash
cd frontend
npm install
npm run dev
```
Open http://localhost:5173. To point at a different backend, copy `.env.example` to `.env` and set `VITE_API_BASE_URL`.

## Demo flow
1. Create account -> enter the 6-digit code from your email -> log in.
2. Dashboard -> "Send code" -> enter the SMS code -> phone verified.
3. Resume -> upload a text-based PDF or DOCX -> review extracted skills and sections.
4. Job matches -> ranked list with match estimate, matched/missing skills and listing links.

## Documentation
- `docs/API.md` - endpoint contract
- `docs/schema.sql` - reference database schema
- `docs/TEST_PLAN.md` - verification checklist (from BACKEND.md / FRONTEND.md) with a results column to fill in
- `docs/KNOWN_LIMITATIONS.md` - honest list of limits and decisions

## Security notes
BCrypt password hashing, hashed OTPs with expiry, attempt limits and resend cooldown, stateless JWT, CORS limited to the
configured origin, upload validation (extension + magic bytes + 5 MB cap, random server-side file names, no public file URLs),
resume text and passwords/OTPs/tokens are never logged.
