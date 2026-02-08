# Closed Questions (Spring Boot + Angular)

Recreation of the ClosedQuestionsTest app using a Spring Boot 4 REST API and an Angular frontend. The app supports:
- Student login via test password.
- Randomized question order and multi-select answers.
- Scoring with per-question breakdown and warnings.
- Admin management for tests, questions, and results.
- Optional question images with file upload.

## Quick Start (Docker)

1) From this folder, run:

```bash
docker compose up --build
```

2) Open the app:
- Frontend: http://localhost:5173
- Backend: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html

## Default Admin

- Username: `admin`
- Password: `admin`

The password hash is configured in [backend/src/main/resources/application.yml](backend/src/main/resources/application.yml). Replace it with your own SHA-256 hash if needed.

## Sample Test

A sample test is seeded by Flyway with:
- Name: `Klasa 3L`
- Pass code: `3ltest`
- Email: `mail@mail.pl`

## Architecture

### API
- Spring Boot REST API on port 8080.
- OpenAPI docs at `/api-docs`, Swagger UI at `/swagger-ui.html`.
- Public endpoints for student login and test submission; admin endpoints for test and result management.

### Database
- MariaDB is the primary database.
- Flyway manages schema migrations in [backend/src/main/resources/db/migration](backend/src/main/resources/db/migration).
- In tests, H2 is used as an in-memory database.

### Storage Layout
- Question images are stored on disk under `app.storage.imageDir`.
- Default paths:
	- Docker: `/data/images` (volume-backed).
	- Local: `./data/images` relative to backend working directory.

### Auth Flow
- Admin auth uses username + SHA-256 password hash configured in [backend/src/main/resources/application.yml](backend/src/main/resources/application.yml).
- Student access uses a test pass code; sessions are time-limited with `app.session.ttlMinutes`.

## Local Development

## Local Dev Setup (No Docker)

### Database Setup (MariaDB)
1) Install MariaDB and start it locally.
2) Create the database and user:

```sql
CREATE DATABASE testdb;
CREATE USER 'testuser'@'localhost' IDENTIFIED BY 'testpassword';
GRANT ALL PRIVILEGES ON testdb.* TO 'testuser'@'localhost';
FLUSH PRIVILEGES;
```

3) If you use different credentials, update `spring.datasource.*` in
[backend/src/main/resources/application.yml](backend/src/main/resources/application.yml)
or set `DB_URL`, `DB_USER`, `DB_PASSWORD` env vars.

### Backend

```bash
cd backend
mvn spring-boot:run
```

### Frontend

```bash
cd frontend
npm install
npm start
```

Open the app at http://localhost:5173 and the API at http://localhost:8080.

## Local Development

### Backend

```bash
cd backend
mvn spring-boot:run
```

### Frontend

```bash
cd frontend
npm install
npm start
```

## Running Tests

### Backend

```bash
cd backend
mvn test
```

### Frontend

```bash
cd frontend
npm test
```

### Frontend Linting

```bash
cd frontend
npm run lint
```

### E2E (Playwright)

Start the backend and frontend, then run:

```bash
cd frontend
npx playwright install
npm run e2e
```

## Key API Endpoints

Swagger UI is available at http://localhost:8080/swagger-ui.html with OpenAPI JSON at http://localhost:8080/api-docs.
If you use the index route, open http://localhost:8080/swagger-ui/index.html.

### Public
- `POST /api/public/login`
- `POST /api/public/submit`
- `GET /api/public/questions/{questionId}/image`

### Admin
- `POST /api/admin/login`
- `GET /api/admin/tests`
- `POST /api/admin/tests`
- `PUT /api/admin/tests/{id}`
- `DELETE /api/admin/tests/{id}`
- `GET /api/admin/tests/{testId}/questions`
- `POST /api/admin/tests/{testId}/questions` (multipart)
- `PUT /api/admin/questions/{questionId}` (multipart)
- `DELETE /api/admin/questions/{questionId}`
- `GET /api/admin/results`
- `GET /api/admin/results/{id}`
- `DELETE /api/admin/results/{id}`

## Notes
- The app uses MariaDB in Docker. For local dev, update the `spring.datasource.*` settings in [backend/src/main/resources/application.yml](backend/src/main/resources/application.yml).
- Images are stored on the backend container at `/data/images` and persist using a Docker volume.
- Result emails are optional. Enable by setting `MAIL_ENABLED=true` and configuring `spring.mail.*` properties.
