# AI-Driven Dynamic Underwriting Using Alternative Data

A full-stack underwriting platform: customers register, log in, and apply for a
loan; a rule-based risk engine scores the application using alternative data
(employment, education, work experience) alongside traditional credit data,
explains every point of the score, flags suspicious applications, and an
admin dashboard shows all of it.

```
AI-Dynamic-Underwriting/
├── backend/     Spring Boot 3 + Java 17 + MySQL + JWT auth REST API
├── frontend/    React (Vite) single-page app
├── database/    Reference MySQL schema
├── docs/        API reference
└── README.md
```

> **Note on this build:** the backend was written to standard Spring Boot 3 /
> Java 17 conventions but could not be compiled in the environment that
> generated it (no Maven, no access to Maven Central). Run `mvn clean install`
> as your first step below — if anything doesn't compile, it'll be a small,
> localized fix, not a structural problem. The frontend was built, installed,
> and compiled successfully.

---

## 1. Prerequisites

- **Java 17+** and **Maven 3.9+**
- **Node.js 18+** and npm
- **MySQL 8+** running locally (or update the connection settings to point elsewhere)

## 2. Set up the database

MySQL just needs to be running — the backend creates the database and tables
itself on first startup (`createDatabaseIfNotExist=true` +
`spring.jpa.hibernate.ddl-auto=update`). You don't need to run anything by hand.

If you'd rather see the schema up front or manage migrations yourself, run:

```bash
mysql -u root -p < database/schema.sql
```

and then set `spring.jpa.hibernate.ddl-auto=validate` (or `none`) in
`backend/src/main/resources/application.yml` once the schema exists.

## 3. Run the backend

```bash
cd backend
```

Set your MySQL credentials and a real JWT secret as environment variables
(all have local-dev defaults if you skip this, see `application.yml`):

```bash
export DB_USERNAME=root
export DB_PASSWORD=yourpassword
export JWT_SECRET=$(openssl rand -base64 48)
```

Then build and run:

```bash
mvn clean install
mvn spring-boot:run
```

The API starts on **http://localhost:8080**. On first startup it seeds one
admin account so the dashboard is reachable immediately:

- **Email:** `admin@ledgerline.com`
- **Password:** `Admin@123`

Override these via `ADMIN_EMAIL` / `ADMIN_PASSWORD` env vars before you deploy
anywhere real, and change the password on first login.

## 4. Run the frontend

```bash
cd frontend
npm install
cp .env.example .env   # points at http://localhost:8080/api by default
npm run dev
```

Open **http://localhost:5173**. Register a customer account to apply for a
loan, or log in with the seeded admin account to see the dashboard.

## 5. Build for production

```bash
# backend — produces backend/target/underwriting.jar
cd backend && mvn clean package
java -jar target/underwriting.jar

# frontend — produces frontend/dist, a static site you can deploy anywhere
cd frontend && npm run build
```

---

## How scoring works

`RiskAssessmentService` (backend) is the single source of truth for every
score — the frontend only renders what the API returns. It starts from a base
score of 620 and applies signed deltas for:

| Factor | Signal |
|---|---|
| Employment status | Salaried/Business Owner/Self-Employed score higher than Unemployed/Student |
| Education level | Higher degrees add a small positive weight |
| Work experience | Longer tenure adds more; under 2 years is a negative |
| Credit history | Standard credit-score bands; no credit file is a small penalty, not a rejection |
| Debt-to-income | Requested loan amount as a share of annual income |

Fraud detection runs alongside scoring and looks for inconsistencies (e.g. a
requested loan wildly out of proportion to income, high income claimed while
"Unemployed"). Any flag forces the decision to **Declined** regardless of
score, and the flags are shown to the applicant and the admin.

This logic is intentionally simple and rule-based, matching the README's
"Rule-Based Risk Assessment (Current)" status — swapping in a trained ML
model later just means replacing the internals of `RiskAssessmentService`;
nothing in the controllers, frontend, or database schema needs to change.

## Security notes before going further

- Change `JWT_SECRET` and the seeded admin password before deploying anywhere
  reachable by anyone else.
- `CORS_ALLOWED_ORIGINS` in `application.yml` defaults to `http://localhost:5173`
  — update it to your real frontend origin in production.
- Passwords are hashed with BCrypt; nothing is ever stored in plaintext.
- There's no email verification or rate limiting on `/api/auth/*` yet — add
  both before this handles real applicants.
