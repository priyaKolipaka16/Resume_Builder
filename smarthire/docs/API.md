# API contract

Base URL: `http://localhost:8080`. JSON unless noted. Protected endpoints need `Authorization: Bearer <jwt>`.
Every error uses the same shape: `{ "status": 400, "message": "...", "timestamp": "..." }` (no stack traces).

| Method and path | Auth | Request | Success response |
|---|---|---|---|
| POST `/api/auth/register` | no | `{fullName, email, phone, password}` (phone in `+<country><number>` form, password 8-72 chars with a letter and a number) | 201 `{message}`. Account is created only if the email code was sent. |
| POST `/api/auth/verify-email` | no | `{email, code}` (6 digits) | 200 `{message}` |
| POST `/api/auth/resend-email-otp` | no | `{email}` | 200 `{message}` (same message whether or not the email exists) |
| POST `/api/auth/login` | no | `{email, password}` | 200 `{token, user}`; 401 wrong credentials; 403 email not verified |
| GET `/api/auth/me` | yes | - | 200 `user` |
| POST `/api/auth/send-phone-otp` | yes | - | 200 `{message}`; 503 if SMS provider not configured |
| POST `/api/auth/verify-phone` | yes | `{code}` | 200 `user` |
| GET `/api/profile` | yes | - | 200 `{headline, education, experienceSummary, location}` (nulls if empty) |
| PUT `/api/profile` | yes | same fields | 200 same fields |
| POST `/api/resumes` | yes, phone verified | multipart/form-data, field `file` (PDF/DOCX, max 5 MB) | 201 `{id, originalFilename, sizeBytes, parseStatus, message, uploadedAt, skills[], sections{}}` |
| GET `/api/resumes/latest` | yes | - | 200 same shape; 404 if none |
| GET `/api/recommendations` | yes | - | 200 `{source, demo, fetchedAt, message, resumeSkills[], items[]}`; 409 if no usable resume |

`user` = `{id, fullName, email, phone, emailVerified, phoneVerified}`.
`parseStatus` = `PARSED`, `EMPTY` (no text found) or `FAILED` (unreadable).
`sections` keys (only when found): `education`, `experience`, `projects` -> arrays of text lines.

`items[]` = `{id, title, company, location, score, matchedSkills[], missingSkills[], explanation, applyUrl, postedAt, snippet}`
- `score` is an integer 0-100 or `null` when the listing has no recognisable skills. It is an estimate only.
- `applyUrl` is `null` unless the source supplied an https link.
- `demo: true` means sample data (source `"Sample data"`); those are not real openings.

Status codes used: 400 validation, 401 unauthenticated, 403 forbidden / not verified, 404 not found, 409 conflict / precondition,
413 file too large, 415 unsupported file, 429 too many attempts, 502/503 external provider problems.
