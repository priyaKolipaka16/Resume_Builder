# Verification checklist (fill in the Result column)

Backend (from BACKEND.md section 8)
| # | Check | How | Result |
|---|---|---|---|
| B1 | Backend starts, no compile errors | `cd backend && mvn spring-boot:run` | |
| B2 | Unit tests pass | `mvn test` | |
| B3 | DB connection, tables created | check `smarthire` schema in MySQL | |
| B4 | Register sends email code; no account if email not configured | POST /api/auth/register | |
| B5 | Wrong email code rejected; 5 wrong attempts lock; expired code rejected | POST /api/auth/verify-email | |
| B6 | Login blocked before email verified (403) | POST /api/auth/login | |
| B7 | Login works after verifying; passwords hashed in DB | login, inspect `users.password_hash` | |
| B8 | Protected endpoint rejects missing/invalid token (401) | GET /api/profile without token | |
| B9 | CORS preflight from http://localhost:5173 passes; other origin blocked | browser / curl -H Origin | |
| B10 | Phone code sent and verified | send-phone-otp, verify-phone | |
| B11 | Profile save and read | PUT/GET /api/profile | |
| B12 | Upload blocked until phone verified (403) | POST /api/resumes | |
| B13 | Valid PDF and DOCX upload parse | POST /api/resumes | |
| B14 | .exe, renamed text file, and >5 MB rejected | POST /api/resumes | |
| B15 | Empty/scanned/corrupt file gives EMPTY/FAILED message | POST /api/resumes | |
| B16 | Recommendations use live data (or labelled sample) with score, matched, missing | GET /api/recommendations | |
| B17 | User A cannot read user B's data | two accounts | |
| B18 | Logs contain no passwords, codes, tokens or resume text | read console output | |

Frontend (from FRONTEND.md section 7)
| # | Check | Result |
|---|---|---|
| F1 | `npm run dev` starts on 5173 | |
| F2 | No console errors on register -> verify -> login -> dashboard -> upload -> matches -> details | |
| F3 | Protected pages redirect to login when logged out | |
| F4 | Registration/login/OTP errors are shown clearly | |
| F5 | Upload sends multipart and shows restrictions, error and progress states | |
| F6 | Wrong type / over 5 MB shows a clear message before upload | |
| F7 | Matches show source, fetched time, sample-data banner when demo | |
| F8 | Job link opens the listing in a new tab only when present | |
| F9 | Layout works at phone width and laptop width | |
| F10 | Keyboard focus is visible on all controls | |
