# Simple Bank Demo Application With Spring Boot

Demo banking application built with Spring Boot (REST API + JWT) and a React (Vite) frontend.

## Features

- Authentication (register/login) with JWT
- Roles: `ROLE_USER` and `ROLE_SUPER_ADMIN`
- Accounts: create + list + transfer + deposit (top-up)
- Cards: create (max 2 per user) + list + top-up (credit) + payment (debit) + delete
- Transactions history (user + admin global view)
- Super Admin dashboard: overview + users + roles + user activity details

## Tech Stack

- Backend: Spring Boot, Spring Security, JPA/Hibernate, PostgreSQL
- Frontend: React, Vite, Tailwind CSS, Axios

## Run (Backend)

Set your DB + JWT secret using environment variables:

- `DB_URL` (default: `jdbc:postgresql://localhost:5432/bank_db`)
- `DB_USERNAME` (default: `postgres`)
- `DB_PASSWORD` (default: `root`)
- `JWT_SECRET` (required)
- `SERVER_PORT` (default: `8586`)

Run:

```bash
mvn spring-boot:run
```

API base:

- `http://localhost:8586/api/v1`

## Run (Frontend)

```bash
cd frontend
npm install
npm run dev
```

Frontend:

- `http://localhost:5173`

## Super Admin

Default credentials (change via env vars):

- Username: `superadmin` (`SUPER_ADMIN_USERNAME`)
- Password: `Admin@123456` (`SUPER_ADMIN_PASSWORD`)

## Notes

- Do not commit real secrets. Use environment variables for `JWT_SECRET`.
