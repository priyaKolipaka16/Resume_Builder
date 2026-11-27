# 5-day plan (8-12 October, submission 13 October)

All code is already written in this zip. The days are now for running, verifying and fixing it. Any change to contracts,
schema, security or dependencies is requested from the owner first and made only after approval.

**Day 1 (8 Oct) - Get it running.** Install JDK 17, Maven, Node, MySQL. Set DB_PASSWORD and JWT_SECRET. Run `mvn spring-boot:run`
and `npm run dev`. Paste any compile or startup errors back for fixing. Confirm B1-B3, F1.

**Day 2 (9 Oct) - Accounts.** Create a Gmail app password and set MAIL_* variables. Test register, email code, login, JWT-protected routes, CORS, profile (B4-B9, B11, B17).

**Day 3 (10 Oct) - Phone, resume and jobs.** Create a Twilio Verify service (or tell us the provider you can use) and an Adzuna key. Test phone OTP, upload (valid and invalid files), parsing and recommendations (B10, B12-B16).

**Day 4 (11 Oct) - Full journey and UI.** Walk register -> recommendations -> job details in the browser. Fix console errors, check phone-width layout and keyboard focus (F2-F10).

**Day 5 (12 Oct) - Freeze.** Regression pass of the whole TEST_PLAN, log check (B18), fill in the Result columns, rehearse the demo, back up the source. No new features.

**13 Oct - Submit.** Start from a clean terminal using README.md, run one smoke test, submit.
