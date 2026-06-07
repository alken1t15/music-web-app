# musicWebApp

## Описание

`musicWebApp` - веб-сервис для прослушивания музыки. Проект состоит из двух частей:

- `backend` - REST API на Spring Boot.
- `frontend` - клиентское приложение на Vue 3, TypeScript и Vite.

## Стек

Backend:

- Java 21+
- Spring Boot 3.5.4
- Maven
- PostgreSQL
- Spring Security + JWT
- Spring Data JPA
- Springdoc OpenAPI / Swagger

Frontend:

- Node.js 20+
- npm
- Vue 3
- TypeScript
- Vite
- Pinia
- Tailwind CSS
- Axios

## Структура проекта

```text
music-web-app/
  backend/          # Spring Boot API
  frontend/         # Vue/Vite приложение
  README.md
```

## Что нужно установить

Перед запуском с нуля установите:

- JDK 21 или новее.
- Maven 3.9+.
- PostgreSQL 16+ или Docker.
- Node.js 20+ и npm.

Проверка версий:

```powershell
java -version
mvn -version
node -v
npm -v
```

## Подготовка базы данных

Backend читает параметры подключения из переменных окружения:

```properties
DB_URL=jdbc:postgresql://localhost:5432/music_web_app
DB_USERNAME=postgres
DB_PASSWORD=<your-local-db-password>
JWT_SECRET=<at-least-32-characters-secret>
```

Создайте базу данных `music_web_app`.

Перед запуском backend задайте обязательные переменные:

```powershell
$env:DB_PASSWORD="postgres"
$env:JWT_SECRET="replace-this-with-a-long-random-local-secret"
```

`JWT_SECRET` не должен быть реальным production-секретом в публичном репозитории. Для production используйте секрет из GitHub Secrets, Docker/Kubernetes secrets или переменных окружения сервера.

Шаблон переменных лежит в `backend/.env.example`. Реальные `.env` файлы игнорируются Git и не должны попадать в репозиторий.

Вариант через установленный PostgreSQL:

```powershell
createdb -U postgres music_web_app
psql -U postgres -d music_web_app -f backend\base\query.sql
```

Вариант через Docker:

```powershell
$env:POSTGRES_PASSWORD="postgres"
docker run --name music-web-app-postgres `
  -e POSTGRES_DB=music_web_app `
  -e POSTGRES_USER=postgres `
  -e POSTGRES_PASSWORD=$env:POSTGRES_PASSWORD `
  -p 5432:5432 `
  -d postgres:latest

Get-Content -Raw backend\base\query.sql | docker exec -i music-web-app-postgres psql -U postgres -d music_web_app
```

Вариант через `backend/compose.yaml`:

```powershell
$env:POSTGRES_PASSWORD="postgres"
docker compose -f backend\compose.yaml up -d
```

## Подготовка файлового хранилища

Backend отдает музыку и изображения из директорий:

```properties
file.path.music=C:\project_music\music\
file.path.img=C:\project_music\img\
```

Создайте эти папки:

```powershell
New-Item -ItemType Directory -Force C:\project_music\music
New-Item -ItemType Directory -Force C:\project_music\img
```

SQL-скрипт `backend/base/query.sql` добавляет демо-записи с именами файлов вроде `favorite.jpg`, `get_lucky.mp3`, `lazarev1.mp3`. Чтобы демо-контент открывался в приложении, положите соответствующие `.mp3` в `C:\project_music\music\`, а `.jpg/.png/.jpeg` в `C:\project_music\img\`. Новые файлы, загруженные через приложение, backend будет сохранять туда автоматически.

Если нужны другие пути, измените `backend/src/main/resources/application.properties` или передайте параметры при запуске:

```powershell
$env:FILE_PATH_MUSIC="D:\music-web-app\music\"
$env:FILE_PATH_IMG="D:\music-web-app\img\"
mvn spring-boot:run
```

## Запуск backend

Перейдите в папку backend:

```powershell
cd backend
```

Запустите приложение:

```powershell
mvn spring-boot:run
```

По умолчанию API поднимается на:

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

Сборка backend:

```powershell
mvn clean package
```

Запуск собранного jar:

```powershell
java -jar target\backend-0.0.1-SNAPSHOT.jar
```

## Запуск frontend

Откройте отдельный терминал и перейдите в папку frontend:

```powershell
cd frontend
```

Установите зависимости:

```powershell
npm install
```

Запустите dev-сервер:

```powershell
npm run dev
```

Vite поднимает приложение на:

```text
http://localhost:5173
```

Frontend отправляет запросы на `/api`. В dev-режиме Vite проксирует их на backend:

```ts
/api -> http://localhost:8080
```

Поэтому для полноценной работы сначала должен быть запущен backend на `localhost:8080`, затем frontend на `localhost:5173`.

## Production-сборка frontend

```powershell
cd frontend
npm run build
```

После успешной сборки статические файлы появятся в:

```text
frontend/dist
```

Локальная проверка production-сборки:

```powershell
npm run preview
```

## Тестовые пользователи из SQL-скрипта

В `backend/base/query.sql` есть демо-пользователи:

| Email | Пароль |
| --- | --- |
| `alex.0410@mail.ru` | `alken1t1` |
| `kramzos@mail.ru` | `kramzos1` |

## Swagger / OpenAPI

В backend подключен `springdoc-openapi-starter-webmvc-ui`. Swagger доступен после запуска backend:

```text
http://localhost:8080/swagger-ui/index.html
```

Сырая OpenAPI-спецификация доступна по адресу:

```text
http://localhost:8080/v3/api-docs
```

Документация настроена в файле `backend/src/main/java/kz/alken1t/backend/swagger/OpenApiConfig.java`:

- название API: `Музыкальный сервис`;
- версия API: `1.0.0`;
- схема авторизации: `JWT`;
- тип авторизации: HTTP Bearer Token.

В Spring Security публично доступны только:

```text
POST /authenticate
POST /register
GET  /v3/**
GET  /swagger-ui/**
```

Остальные методы в Swagger требуют JWT-токен.

Как проверить API через Swagger:

1. Запустите backend:

```powershell
cd backend
mvn spring-boot:run
```

2. Откройте Swagger UI:

```text
http://localhost:8080/swagger-ui/index.html
```

3. Выполните `POST /authenticate` с тестовым пользователем:

```json
{
  "email": "alex.0410@mail.ru",
  "password": "alken1t1"
}
```

4. Скопируйте полученный JWT-токен.
5. Нажмите кнопку `Authorize` в Swagger UI.
6. Вставьте токен в поле авторизации.

Так как в проекте используется схема `bearer`, обычно достаточно вставить сам JWT-токен без префикса `Bearer `. После авторизации можно выполнять защищенные запросы: получение пользователя, плейлистов, альбомов, файлов и добавление треков.

Основные группы endpoint-ов в Swagger:

| Группа | Базовый путь | Назначение |
| --- | --- | --- |
| Авторизация / регистрация | `/authenticate`, `/register` | Получение JWT и создание пользователя |
| Пользователь | `/user` | Получение профиля и текущего пользователя |
| Основной функционал | `/main` | Получение музыки для главной страницы |
| Файлы | `/file` | Получение аудио, изображений и загрузка файлов |
| Артисты | `/artist` | Получение данных артиста |
| Альбомы | `/album` | Получение альбомов и треков альбома |
| Плейлисты | `/playlist` | Создание, получение, редактирование, удаление и поиск в плейлистах |
| Треки плейлиста | `/playlist/tracks` | Добавление треков в плейлист, включая загрузку своей музыки |
| Коллекция | `/collection` | Сохранение чужих плейлистов и альбомов |

Для multipart-запросов в Swagger используйте поля выбора файлов. В проекте такие запросы есть, например, у загрузки файлов `/file/upload`, создания плейлиста `/playlist/create` и добавления своей музыки `/playlist/tracks/custom/add`.

## Полный порядок запуска с нуля

1. Установить JDK 21+, Maven, PostgreSQL или Docker, Node.js 20+.
2. Создать PostgreSQL-базу `music_web_app`.
3. Выполнить `backend/base/query.sql` в базе `music_web_app`.
4. Создать папки `C:\project_music\music\` и `C:\project_music\img\`.
5. При необходимости положить демо-аудио и демо-обложки в эти папки.
6. Запустить backend:

```powershell
cd backend
mvn spring-boot:run
```

7. В отдельном терминале запустить frontend:

```powershell
cd frontend
npm install
npm run dev
```

8. Открыть приложение:

```text
http://localhost:5173
```

## CI/CD

В проект добавлены GitHub Actions workflows:

- `.github/workflows/ci.yml` - запускается при `push` и `pull_request` в ветки `main` и `backend`.
- `.github/workflows/cd.yml` - запускается вручную через `workflow_dispatch` или при push тега вида `v*`.

CI выполняет:

- backend: установка JDK 21, `mvn -B test`, `mvn -B package -DskipTests`, загрузка jar как artifact;
- frontend: установка Node.js 20, `npm ci`, `npm run build`, загрузка `frontend/dist` как artifact при успешной сборке.

Frontend job временно помечен как `continue-on-error: true`, потому что текущая production-сборка frontend падает на TypeScript-проверках. После исправления TypeScript-ошибок можно убрать `continue-on-error: true`, чтобы frontend build стал обязательным.

CD выполняет:

- backend tests;
- сборку backend jar;
- загрузку jar artifact с retention 30 дней.

Для запуска CD вручную: GitHub -> `Actions` -> `CD` -> `Run workflow`.

## Текущие замечания

- В репозитории нет Maven Wrapper (`mvnw`, `mvnw.cmd`), поэтому для backend нужен установленный Maven.
- `backend/compose.yaml` не соответствует текущим настройкам подключения к БД в `application.properties`.
- На текущем состоянии проекта `npm run build` может падать на TypeScript-проверках из-за `noUnusedLocals/noUnusedParameters` и отсутствующих Node-типов в `tsconfig.node.json`. Dev-запуск через `npm run dev` при этом может работать, но production-сборка требует исправить TypeScript-ошибки.
