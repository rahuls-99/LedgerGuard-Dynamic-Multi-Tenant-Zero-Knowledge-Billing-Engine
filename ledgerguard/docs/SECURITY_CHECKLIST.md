# Security Checklist (Final)

- [ ] `ProdConfigGuard` active under `prod`; rejects weak/short JWT secrets, default DB/Redis passwords, wildcard CORS `*`, actuator exposure beyond `health`, forbidden profiles, stack traces, and enabled Swagger/API docs.
- [ ] Request signature verification enforced (`security.signature.mode=ENFORCE`) with key rotation and revocation supported.
- [ ] `gitleaks detect` across working tree and git history clean; dependency and `npm audit --omit=dev` high/critical issues triaged.