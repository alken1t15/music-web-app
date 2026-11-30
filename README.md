# musicWebApp

`musicWebApp` is a full-stack music streaming web application. The project contains a Spring Boot REST API and a Vue 3 client application.

## Features

- User registration and JWT authentication.
- Playlist creation, editing, deletion, and search.
- Audio and image upload.
- Audio streaming with HTTP range support.
- Saved playlists and albums.
- User profile data with generated identicon avatars for new users.
- Swagger/OpenAPI documentation.
- CI workflow for backend tests/build and frontend production build.

## Tech Stack

Backend:

- Java 21+
- Spring Boot 3.5.4
- Maven
- PostgreSQL
- Spring Security + JWT
- Spring Data JPA / Hibernate
- Springdoc OpenAPI / Swagger
- Apache Tika for audio metadata

Frontend:

- Node.js 22+
- npm
- Vue 3
- TypeScript
- Vite
- Pinia
- Tailwind CSS
- Axios

## Project Structure

```text
music-web-app/
  backend/          # Spring Boot REST API
  frontend/         # Vue/Vite client application
  README.md
  LICENSE.txt
```

## Prerequisites

Install:

- JDK 21 or newer
- Maven 3.9+
- PostgreSQL 16+ or Docker
- Node.js 22+ and npm

Check versions:

```powershell
java -version
mvn -version
node -v
npm -v
```

## Environment Variables

The backend reads sensitive values from environment variables. Do not commit real secrets to the repository.

Required for local backend startup:

```properties
DB_PASSWORD=<your-local-db-password>
JWT_SECRET=<random-secret-at-least-32-characters>
```

Optional variables:

```properties
DB_URL=jdbc:postgresql://localhost:5432/music_web_app
DB_USERNAME=postgres
JWT_TIME=864000000
FILE_PATH_MUSIC=C:\project_music\music\
FILE_PATH_IMG=C:\project_music\img\
```

There is a template at:

```text
backend/.env.example
```

Real `.env` files are ignored by Git.

PowerShell example:

```powershell
$env:DB_PASSWORD="postgres"
$env:JWT_SECRET="replace-this-with-a-long-random-local-secret"
```

## Database Setup

Create the database:

```powershell
createdb -U postgres music_web_app
```

Flyway applies the schema migrations when the backend starts.

Docker option:

```powershell
$env:POSTGRES_PASSWORD="postgres"

docker run --name music-web-app-postgres `
  -e POSTGRES_DB=music_web_app `
  -e POSTGRES_USER=postgres `
  -e POSTGRES_PASSWORD=$env:POSTGRES_PASSWORD `
  -p 5432:5432 `
  -d postgres:latest

```

Docker Compose option:

```powershell
$env:POSTGRES_PASSWORD="postgres"
docker compose -f backend\compose.yaml up -d
```

For an existing database created with the old `backend/base/query.sql`, back it up and set
`SPRING_FLYWAY_BASELINE_ON_MIGRATE=true` for the first backend startup. This records the
existing schema as version 1 and applies later migrations. Remove the variable after startup.
On a fresh local development database, you can optionally load `backend/base/demo_accounts.sql`
immediately after migration and before creating users or playlists.

## File Storage Setup

By default, the backend serves audio and images from:

```properties
FILE_PATH_MUSIC=C:\project_music\music\
FILE_PATH_IMG=C:\project_music\img\
```

Create these folders:

```powershell
New-Item -ItemType Directory -Force C:\project_music\music
New-Item -ItemType Directory -Force C:\project_music\img
```

The demo SQL script references files such as `favorite.jpg`, `get_lucky.mp3`, and `lazarev1.mp3`. Place matching demo files in the configured storage folders if you want demo content to load correctly.

To use custom storage folders:

```powershell
$env:FILE_PATH_MUSIC="D:\music-web-app\music\"
$env:FILE_PATH_IMG="D:\music-web-app\img\"
```

## Run Backend

```powershell
cd backend
mvn spring-boot:run
```

Default backend URL:

```text
http://localhost:8080
```

Swagger UI:

```text
http://localhost:8080/swagger-ui/index.html
```

OpenAPI JSON:

```text
http://localhost:8080/v3/api-docs
```

Build backend:

```powershell
cd backend
mvn clean package
```

Run packaged jar:

```powershell
java -jar target\backend-0.0.1-SNAPSHOT.jar
```

## Run Frontend

Open another terminal:

```powershell
cd frontend
npm install
npm run dev
```

Default frontend URL:

```text
http://localhost:5173
```

The frontend sends API requests to `/api`. In development mode, Vite proxies `/api` to:

```text
http://localhost:8080
```

For the full application flow, run the backend first, then the frontend.

## Frontend Production Build

```powershell
cd frontend
npm run build
```

Build output:

```text
frontend/dist
```

Preview production build:

```powershell
npm run preview
```

## Demo Users

The SQL seed file contains demo users. These accounts are for local development only.

| Email | Password |
| --- | --- |
| `alex.0410@mail.ru` | `alken1t1` |
| `kramzos@mail.ru` | `kramzos1` |

Do not reuse these credentials in production.

## Swagger / OpenAPI

Swagger is provided by `springdoc-openapi-starter-webmvc-ui`.

Available after backend startup:

```text
http://localhost:8080/swagger-ui/index.html
```

The OpenAPI configuration is located in:

```text
backend/src/main/java/kz/alken1t/backend/swagger/OpenApiConfig.java
```

Public endpoints:

```text
POST /authenticate
POST /register
GET  /v3/**
GET  /swagger-ui/**
```

All other endpoints require a JWT Bearer token.

Authentication through Swagger:

1. Start the backend.
2. Open Swagger UI.
3. Call `POST /authenticate` with a demo user.
4. Copy the returned JWT token.
5. Click `Authorize`.
6. Paste the token into the authorization field.

Main API groups:

| Group | Base path | Purpose |
| --- | --- | --- |
| Authentication | `/authenticate`, `/register` | Login and registration |
| User | `/user` | Profile and current user data |
| Main | `/main` | Main page music data |
| Files | `/file` | Audio/image retrieval and uploads |
| Artists | `/artist` | Artist data |
| Albums | `/album` | Albums and album tracks |
| Playlists | `/playlist` | Playlist CRUD and search |
| Playlist tracks | `/playlist/tracks` | Add existing or uploaded tracks to playlists |
| Collection | `/collection` | Saved playlists and albums |

Multipart requests are used for file upload, playlist cover upload, and custom track upload.

## Run From Scratch

1. Install JDK 21+, Maven, PostgreSQL or Docker, Node.js 22+.
2. Set `DB_PASSWORD` and `JWT_SECRET`.
3. Create the PostgreSQL database `music_web_app`.
4. Start the backend to apply Flyway migrations.
5. Create the audio and image storage folders.
6. Start backend:

```powershell
cd backend
mvn spring-boot:run
```

7. Start frontend in a separate terminal:

```powershell
cd frontend
npm install
npm run dev
```

8. Open:

```text
http://localhost:5173
```

## Tests

Backend:

```powershell
cd backend
mvn test
```

Frontend build check:

```powershell
cd frontend
npm run build
```

## CI/CD

GitHub Actions workflows:

- `.github/workflows/ci.yml`
- `.github/workflows/cd.yml`

CI runs on `push` and `pull_request` to `main` and `backend`.

CI jobs:

- backend: JDK 21, `mvn -B test`, `mvn -B package -DskipTests`, upload jar artifact;
- frontend: Node.js 22, `npm ci`, `npm run build`, upload `frontend/dist` artifact.

CD runs manually through `workflow_dispatch` or on tags matching `v*`.

CD job:

- run backend tests;
- package backend jar;
- upload jar artifact.

## Security Notes

- Real secrets must be provided through environment variables.
- Do not commit real `.env` files.
- `JWT_SECRET` must be unique for every deployment and at least 32 characters long.
- Optional accounts in `backend/base/demo_accounts.sql` are for local development only.
- If an old secret was ever committed to Git history, treat it as compromised and rotate it.

## License

This project is licensed under the MIT License. See [LICENSE.txt](LICENSE.txt).
