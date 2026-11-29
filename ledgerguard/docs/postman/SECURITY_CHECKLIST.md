# Day 21 Security Checklist

- [ ] Actuator exposes only `health` without sensitive details
- [ ] CORS explicitly lists allowed origins (no wildcard `*` with credentials)
- [ ] `Cache-Control: no-store` set on all tenant responses
- [ ] `Authorization` header never appears in backend logs after demo run
- [ ] `gitleaks detect` run across repo, `docs/`, and `docs/screenshots`
- [ ] Dependency check executed (`mvn versions:display-dependency-updates` / OWASP check, noting network access if any)