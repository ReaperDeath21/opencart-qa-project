# OpenCart Demo - QA Project (Manual, Automation, API, Database)

Target: https://demo.opencart.com/ (OpenCart 4.0.2.3). Author: ma3lm.

## Structure
| Path | Content |
|---|---|
| docs/ | Test Plan (md/pdf), defect log and test summary templates |
| test-design/ | Manual (96 cases), API (41), DB (24) test case workbooks + Requirements Traceability Matrix (64 requirements) |
| api/postman/ | Postman collection (38 requests) |
| db/validation_queries.sql | One PASS/FAIL query per DB case |
| automation/ | Selenium + Cucumber + TestNG (UI) and RestAssured (API), page-object pattern |
| docker/ | Local OpenCart + MySQL for destructive/DB/system-API testing |

## Run
**UI + API automation**
```
cd automation
mvn test                                   # against the public demo
mvn test -Dheadless=true -DbaseUrl=http://localhost:8080/
```
System API cases (API-31..41) are skipped unless you pass `-DapiKey=<key> -DapiUser=Default [-DorderId=<id>]` (local instance, IP allow-listed).
Route separator: `-Dsep=.` for 4.0.2.x, `-Dsep=%7C` for older versions.

**Postman**: import `api/postman/OpenCart_API.postman_collection.json`, set `base_url`; run with `newman run <file>`.

**Database**: `docker compose -f docker/docker-compose.yml up -d`, finish the OpenCart install at http://localhost:8080, perform the UI/API action named in each DB case, then run `db/validation_queries.sql` in MySQL (`bitnami_opencart` schema, table prefix `oc_`).

## Notes
- Public demo resets periodically and is shared: use a local instance for DB and destructive tests.
- Docker image tag `bitnami/opencart:4.0.2.3` must exist; confirm the version and adjust.
- All test cases are designed, none executed yet; Status columns read "Not Executed".
- Automation code has not been compiled or run in the authoring environment (no Maven Central access). Run `mvn test-compile` first and fix any locator drift.
