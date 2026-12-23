# Product

<!-- impeccable:product-schema 1 -->

## Platform

web

## Users

*Inferred from repository documentation and routes — not yet confirmed through an interactive interview.*

- **Primary users:** Individuals tracking daily tasks, recurring habits, personal income/expenses, and non-medical wellness metrics (water, sleep, exercise, steps) in a single private workspace.
- **Portfolio evaluators / visitors:** Developers and reviewers exploring the live app via one-click isolated demo sessions (`POST /api/auth/demo`) pre-seeded with 14 days of synthetic data (`24h` TTL).

## Product Purpose

RisenCore gives people a self-contained, privacy-first personal life and productivity hub with zero external third-party API dependencies. Success means a visitor can immediately evaluate or use tasks, habits, finance, wellness logging, and weekly insights without supplying personal contact details or trusting external AI vendors.

## Positioning

Unlike SaaS productivity apps that require email sign-up and send personal data to third-party APIs or LLMs, RisenCore operates with:
- Zero-PII hybrid access (1-click isolated demo + alias-only sandbox accounts).
- On-server local weekly insights engine computing scores, streaks, budget deltas, and highlights with no external AI calls.
- Self-service JSON data export (`GET /api/v1/users/me/export`) and immediate permanent account deletion (`DELETE /api/v1/users/me`).

## Operating Context

- Desktop and mobile web browsers (responsive sidebar on desktop, fixed top navbar and drawer on mobile `<= 768px`).
- Bilingual daily use in English (`EN`) and Turkish (`TR`) via `i18next`.
- Self-hosted Docker Compose deployment (Java 17 / Spring Boot 3, PostgreSQL 15 with Flyway, React 19 / Vite 7).

## Capabilities and Constraints

- **Core modules:** Dashboard overview, Tasks CRUD, Habits (daily & weekly frequency tracking with completion streaks), Finance (income/expense transactions, balance summary, category breakdown chart), Health/Wellness logging (`WATER`, `SLEEP`, `EXERCISE`, `STEPS`), Weekly Review (local rule-based insights), Profile (details, password change, JSON export, account deletion), and Admin panel.
- **Privacy & security constraints:** No email or real name collected; demo accounts expire after `24h`, inactive sandbox accounts after `14 days`; IP rate limiting and per-user quotas enforced server-side.
- **Localization constraint:** All UI labels, highlights, dates, and aria labels must support both `EN` and `TR`.
- **Technical constraints:** Zero external API dependencies for product features; ECharts renders on canvas (cannot resolve CSS custom properties directly).

## Brand Commitments

- **Name:** RisenCore
- **Existing assets:** Custom geometric chevron/diamond SVG mark (`frontend/public/favicon.svg`, `frontend/src/components/common/BrandLogo.jsx`).
- **Voice:** Clear, grounded, privacy-respecting, concise action labels in both English and Turkish.

## Evidence on Hand

- `README.md`: Product overview, tech stack, zero-PII architecture, deployment setup.
- `frontend/src/locales/en.json` and `frontend/src/locales/tr.json`: Full bilingual UI copy.
- `frontend/src/pages/LoginPage.test.jsx`: Existing Vitest unit tests for authentication entry.
- No customer testimonials, external benchmarks, or third-party press claims are on hand; none should be fabricated.

## Product Principles

1. **Privacy by default:** Collect the minimum data required (alias only) and give users full export and deletion control.
2. **Zero external dependencies:** All analytics, insights, and workflows run locally without third-party AI APIs.
3. **Clarity over novelty:** Standard, scannable productivity patterns let users complete tasks without relearning controls.
4. **Honest states:** Surface real loading, empty, and error states with clear recovery actions.
5. **Bilingual parity:** English and Turkish receive equal layout, glyph, and copy quality.

## Accessibility & Inclusion

- Keyboard-accessible controls with visible focus indicators and focus-trapped dialogs.
- Full `prefers-reduced-motion: reduce` support.
- WCAG AA contrast targets (>= 4.5:1 for normal text, >= 3:1 for large text) across light content surfaces and dark navigation chrome.
- Complete Turkish character support (`ğ, ş, ı, İ, ö, ü, ç`) in all loaded fonts and localized date formatting.
