 Team Task Manager (Spring Boot + JSP + PostgreSQL)

Full‑stack web app where users can create projects, assign tasks, and track progress with role‑based access (**Admin/Member**).

## Features
- Authentication: Signup/Login (Spring Security form login; BCrypt passwords)
- Project management (Admin): create projects, add members by email
- Task management: create tasks, assign (Admin), update status (Admin or assignee)
- Dashboard: my tasks, status counts, overdue list
- REST APIs: `/api/...` endpoints (secured)

## Tech Stack
- Backend: Spring Boot, Spring MVC, Spring Security
- ORM: Spring Data JPA + Hibernate
- DB: PostgreSQL
- Frontend: JSP + Bootstrap 5 (WebJars) + custom CSS

## Run Locally
Prereqs: Java 17+, PostgreSQL.

1. Create DB (example): `team_task_manager`
2. Configure env vars (or edit `src/main/resources/application.properties`):
   - `SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/team_task_manager`
   - `SPRING_DATASOURCE_USERNAME=postgres`
   - `SPRING_DATASOURCE_PASSWORD=postgres`
3. Start: `./mvnw spring-boot:run`
4. Open: `http://localhost:8080`

If `8080` is busy, run with a different port: `PORT=8085 ./mvnw spring-boot:run`

Notes:
- The **first signed-up user becomes ADMIN** automatically; all later signups become MEMBER.
- To add a member to a project, that user must have signed up first (Admin adds by email).

## REST API (Quick)
All endpoints require authentication (session cookie or Basic Auth).

- `GET /api/projects`
- `POST /api/projects` (Admin) body: `{ "name": "...", "description": "..." }`
- `POST /api/projects/{projectId}/members` (Admin) body: `{ "email": "member@example.com" }`
- `GET /api/projects/{projectId}/tasks`
- `POST /api/projects/{projectId}/tasks` body: `{ "title": "...", "description": "...", "dueDate": "2026-05-01", "assigneeId": 1 }`
- `PATCH /api/tasks/{taskId}/status` body: `{ "status": "DONE" }`

## Deploy to Railway (No Docker)
Railway can build this Maven project with Nixpacks (default) — no Dockerfile needed.

1. Create a new Railway project (from GitHub repo)
2. Add a PostgreSQL database plugin
3. Set service variables (recommended):
   - `SPRING_DATASOURCE_URL=jdbc:postgresql://${{PGHOST}}:${{PGPORT}}/${{PGDATABASE}}`
   - `SPRING_DATASOURCE_USERNAME=${{PGUSER}}`
   - `SPRING_DATASOURCE_PASSWORD=${{PGPASSWORD}}`
   - (optional) `SPRING_JPA_DDL_AUTO=update`
4. Deploy

Spring listens on `PORT` automatically (`server.port=${PORT:8080}`).

## Submission Checklist (fill in)
- Live URL: `<add after Railway deploy>`
- GitHub repo: `<add>`
- Demo video (2–5 min): `<add>`
