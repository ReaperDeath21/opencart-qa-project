# Test Plan – OpenCart Demo E-Commerce Platform

**Document ID:** TP-OPENCART-001
**Version:** 1.0
**Application Under Test (AUT):** OpenCart Demo Store
**URL:** https://demo.opencart.com/
**Prepared for:** QA Portfolio Project
**Testing Types Covered:** Manual, Automation, API, Database

---

## 1. Introduction

### 1.1 Purpose
This document defines the scope, approach, resources, and schedule of testing activities for the OpenCart Demo e-commerce platform. It serves as the controlling document for all subsequent test analysis, design, implementation, and execution activities on this project, in line with the ISTQB fundamental test process.

### 1.2 Objectives
- Verify that core customer-facing e-commerce workflows function correctly (registration, browsing, cart, checkout).
- Verify that core admin workflows function correctly (product, order, and customer management).
- Validate API-level behavior independent of the UI.
- Validate data integrity between the application layer and the underlying database.
- Produce a portfolio-quality QA artifact set demonstrating manual, automation, API, and DB testing competency.

### 1.3 Application Overview
OpenCart is an open-source e-commerce platform. The public demo instance provides a storefront (catalog, cart, checkout, account) and an administration panel (catalog, sales, customer, and system management), backed by a MySQL database and exposing REST-style APIs (v3+ system API and storefront APIs).

---

## 2. Scope

### 2.1 In Scope

| Module | Description |
|---|---|
| Registration & Login | Account creation, login, logout, password rules |
| Product Catalog & Search | Category browsing, search, filters, sorting, pagination |
| Product Detail Page | Product info, options/variants, add to cart, add to wishlist, reviews |
| Shopping Cart | Add/remove/update items, quantity changes, price/total recalculation, cart persistence |
| Wishlist | Add/remove products, move to cart |
| Checkout | Guest checkout, registered checkout, address entry, shipping method, payment method, order confirmation |
| Account Management | Edit account details, address book, order history, password change |
| Admin – Catalog | Add/edit/delete products, categories, manage stock |
| Admin – Sales | View/manage orders, update order status |
| Admin – Customers | View/manage customer accounts |
| API | Cart, product, customer, and order endpoints |
| Database | Schema/data validation for products, customers, carts, orders |

### 2.2 Out of Scope
- Real payment gateway integration (only test/sandbox flows on the demo site will be used)
- Real transactional email delivery verification
- Load, stress, or performance testing at scale (public shared demo environment)
- Full security penetration testing (only basic negative-input checks, e.g., SQL injection attempts on login/search, will be performed)
- Mobile native app testing (web only)
- Third-party marketplace/module extensions not present on the base demo

### 2.3 Assumptions & Constraints
- The public demo (`demo.opencart.com`) resets its data periodically and is shared with other users worldwide — test data may not persist reliably.
- Direct database access is **not** expected to be available on the public demo. Full DB testing (Section 6.4) requires a local OpenCart instance (e.g., via Docker) using the same schema/version. This will be flagged explicitly wherever DB access is unconfirmed.
- API endpoints are not publicly documented in detail for the demo; endpoints will be discovered via browser DevTools (Network tab) and validated against known OpenCart API documentation.
- Admin panel credentials for the public demo are shared/public — no destructive admin actions (e.g., deleting all products) will be performed.

---

## 3. Test Approach / Strategy

| Testing Type | Approach | Tools |
|---|---|---|
| Manual | Scripted test case execution + exploratory testing, using ISTQB black-box design techniques (Equivalence Partitioning, Boundary Value Analysis, Decision Table Testing, State Transition Testing) | Test case spreadsheet/doc, browser |
| Automation | Page Object Model framework automating smoke + regression paths, starting with P1 happy-path flows | Java, Selenium WebDriver, Cucumber (BDD), JUnit/TestNG |
| API | Endpoint-level functional and negative testing, independent of the UI | Postman (manual/exploratory), RestAssured (automated) |
| Database | Schema and data-integrity validation cross-checked against UI/API actions | MySQL client, SQL scripts (requires local instance if public demo has no DB access) |

### 3.1 Test Levels (ISTQB)
- **Component/Unit level:** Not applicable — AUT is a pre-built third-party application; source-level unit testing is out of scope.
- **Integration level:** UI–API–DB consistency checks (e.g., cart action in UI reflected correctly via API and in DB).
- **System level:** End-to-end functional testing of storefront and admin workflows.
- **Acceptance level:** Not applicable (no formal business stakeholder sign-off process for this portfolio project; test summary report serves as the closure artifact).

### 3.2 Test Design Techniques
- Equivalence Partitioning & Boundary Value Analysis — form fields (email, password, quantity, price), search inputs
- Decision Table Testing — checkout rule combinations (guest vs. registered × shipping method × payment method)
- State Transition Testing — order status lifecycle (Pending → Processing → Shipped → Complete / Cancelled)
- Error Guessing / Exploratory Testing — admin panel and edge-case UI behavior

---

## 4. Item Pass/Fail Criteria

### 4.1 Entry Criteria
- Test Plan reviewed and approved
- Test environment (demo URL and, where applicable, local OpenCart instance) accessible
- Test case design and test data prepared

### 4.2 Exit Criteria
- 100% of planned P1 (critical) test cases executed
- ≥ 95% of P1/P2 test cases passing
- Zero open critical/blocker defects
- All planned automation smoke tests passing in the last execution run
- Test Summary Report completed

### 4.3 Suspension & Resumption Criteria
- **Suspend** testing if the public demo environment becomes unavailable or its data is corrupted beyond usable state for more than 1 day.
- **Resume** once environment/data availability is restored, resuming from the last completed test area.

---

## 5. Test Deliverables

| Deliverable | Status |
|---|---|
| Test Scope & Test Plan (this document) | ✅ In progress |
| Manual Test Case Design document | ⬜ Not started |
| Requirements Traceability Matrix | ⬜ Not started |
| Test Data Sheet | ⬜ Not started |
| Automation Framework (POM + feature files) | ⬜ Not started |
| API Test Collection (Postman + RestAssured suite) | ⬜ Not started |
| DB Validation Scripts | ⬜ Not started |
| Defect Log | ⬜ Not started |
| Test Summary Report | ⬜ Not started |

---

## 6. Environmental Needs

### 6.1 Test Environment
- **Storefront/Admin (primary):** https://demo.opencart.com/ (front) and https://demo.opencart.com/admin/ (back office)
- **Local instance (optional, for API/DB depth):** Dockerized OpenCart + MySQL matching the demo version, used only where public access is insufficient

### 6.2 Browsers
- Chrome (primary), Firefox (secondary) — cross-browser checks on P1 flows only

### 6.3 Test Data
- Synthetic user accounts (unique emails per run, since data may reset)
- Sample product data for admin catalog tests
- Boundary/negative data sets (invalid emails, oversized inputs, special characters)

### 6.4 Database Access
- **Status: To be confirmed.** Public demo DB access is presumed unavailable. If confirmed unavailable, DB testing will be executed against a local Docker-based OpenCart+MySQL instance, and this will be documented as a deviation from testing the live public demo.

---

## 7. Risks & Mitigations

| Risk | Impact | Mitigation |
|---|---|---|
| Public demo data reset/shared by other users | Test data instability, false failures | Use unique/timestamped test data; re-verify before marking a defect |
| No DB access on public instance | Cannot complete DB testing scope | Stand up local Docker OpenCart instance for DB-level work |
| Undocumented/unstable API endpoints | Automation brittleness | Discover endpoints via DevTools first; validate manually in Postman before automating |
| Shared admin credentials | Risk of interference from other testers/users | Avoid destructive actions; scope admin tests to additive/read actions where possible |

---

## 8. Schedule (Suggested Milestones)

| Phase | Deliverable |
|---|---|
| 1 | Test Scope & Test Plan (this document) |
| 2 | Manual test case design (all 5 functional areas) |
| 3 | Confirm DB/API access; stand up local instance if needed |
| 4 | Automation framework (POM, smoke suite) |
| 5 | API test suite (Postman → RestAssured) |
| 6 | DB validation scripts |
| 7 | Test execution across all types + defect logging |
| 8 | Test Summary Report |

---

## 9. Roles & Responsibilities

| Role | Responsibility |
|---|---|
| QA Engineer (self) | Test planning, design, execution, automation, reporting across all four testing types |

---

## 10. Approval

| Name | Role | Date |
|---|---|---|
| _(self-review for portfolio project)_ | QA Engineer | |
