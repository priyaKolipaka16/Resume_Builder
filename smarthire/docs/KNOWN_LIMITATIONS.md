# Known limitations and decisions

- **Not yet run end to end.** The backend was written without being able to download Maven dependencies, so it has not been compiled or started.
  Only the skill extraction, section extraction and matching logic were compiled and run (all checks passed). The frontend builds with Vite but was not exercised against a live backend.
  See `docs/TEST_PLAN.md` for what to verify.
- **Email OTP** needs SMTP credentials (Gmail app password). Without them, registration returns 503 and no account is created.
- **Phone OTP** uses Twilio Verify and needs an account. A Twilio trial account can only text numbers verified in that account. For India, a paid account may require sender registration (DLT).
- **Live jobs** need an Adzuna app id and key. Without them, or if Adzuna is unreachable, sample listings are shown and labelled as demo data (set `JOBS_ALLOW_SAMPLE=false` to return an error instead).
- **Job descriptions from Adzuna are short snippets**, so matching sees only part of each listing. Scores are estimates.
- **Skill detection** only recognises skills in a fixed dictionary (`SkillExtractor.java`). Scanned (image-only) PDFs are not supported (no OCR).
- Review/correct extracted skills, saved jobs, application tracking, resume builder and admin pages are not implemented.
- No rate limiting beyond OTP attempt limits and resend cooldown.
- JWT is stored in the browser's localStorage; logging out clears it.
- Schema is created by JPA `ddl-auto: update`; `docs/schema.sql` is a reference copy.
