# API Reference

Base URL: `http://localhost:8080/api`

All authenticated endpoints require `Authorization: Bearer <token>`, where
`<token>` comes from `/auth/login` or `/auth/register`.

---

### `POST /auth/register`
Public. Creates a customer account (role `CUSTOMER`) and returns a token.

**Body**
```json
{ "name": "Ravi Kumar", "email": "ravi@example.com", "password": "secret123", "phone": "9876543210" }
```

**Response `200`**
```json
{ "token": "...", "customerId": 4, "name": "Ravi Kumar", "email": "ravi@example.com", "role": "CUSTOMER" }
```

### `POST /auth/login`
Public.

**Body**: `{ "email": "...", "password": "..." }`
**Response**: same shape as register.

---

### `POST /loans/apply`
Auth required. Submits a loan application and returns the full assessment.

**Body**
```json
{
  "customerName": "Ravi Kumar",
  "loanAmount": 250000,
  "monthlyIncome": 45000,
  "employmentStatus": "Salaried",
  "education": "Bachelor's",
  "workExperience": 6,
  "creditScore": 712
}
```
`creditScore` is optional — omit or send `null` for no credit history.

**Response `200`** — a `LoanApplicationResponse` (see below).

### `GET /loans/my`
Auth required. Returns the logged-in customer's own applications, newest first.

### `GET /loans/{applicationCode}`
Auth required. Returns one application. Customers can only fetch their own;
admins can fetch any.

**`LoanApplicationResponse` shape**
```json
{
  "id": "APP-1045",
  "customerName": "Ravi Kumar",
  "loanAmount": 250000,
  "monthlyIncome": 45000,
  "employmentStatus": "Salaried",
  "education": "Bachelor's",
  "workExperience": 6,
  "creditScore": 712,
  "riskScore": 822,
  "baseScore": 620,
  "decision": "APPROVE",
  "decisionSummary": "The applicant's alternative and financial data indicate low default risk.",
  "riskFactors": [
    { "name": "Employment status", "delta": 45, "note": "Stable salaried income" }
  ],
  "fraudFlags": [],
  "createdAt": "2026-08-08T10:15:00"
}
```

---

### `GET /admin/loans`
Requires role `ADMIN`. All applications, newest first.

### `GET /admin/stats`
Requires role `ADMIN`.
```json
{ "totalApplications": 12, "approved": 6, "review": 3, "rejected": 3, "fraudAlerts": 2, "averageRiskScore": 641.3 }
```

---

### Errors

Every non-2xx response has the shape:
```json
{ "message": "Human-readable summary", "details": ["field: reason", "..."], "timestamp": "..." }
```
`details` is populated for `400` validation errors and empty otherwise.
