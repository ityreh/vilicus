# Server-side session cookie for authentication

Members log in with email and password and receive an httpOnly, SameSite=Lax
session cookie backed by Spring Session JDBC; state-changing requests carry a
CSRF token. We deliberately do not use JWT in localStorage: a web-only,
self-hosted household app gains nothing from stateless tokens and loses
revocability and XSS resistance. Admins invite members with a one-time link and
the member sets their own password; every member - including children - has a
full email login, and the child role limits what that login can see.
