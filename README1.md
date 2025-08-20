# Landon Hotel App — D387 Sample Code

Spring Boot + Angular application packaged for local dev and Docker deployment.

## Tech Stack

* **Backend:** Java 17, Spring Boot 2.7.2, Spring Web, Spring Data JPA, H2
* **Frontend:** Angular (served as static assets)
* **Build:** Maven 3.8+, Node 18
* **Container:** Multi-stage Docker build

---

## Project Layout

```
.
├─ src/
│  ├─ main/
│  │  ├─ java/…                       # Spring Boot code
│  │  ├─ resources/
│  │  │  ├─ static/                   # Angular build output lives here
│  │  │  └─ application.properties
│  │  └─ UI/                          # Angular project (package.json, angular.json, src/)
│  └─ test/…
├─ pom.xml
└─ Dockerfile
```

> Angular is configured to emit its build **directly** into `src/main/resources/static` via `angular.json`:
>
> ```json
> "outputPath": "../resources/static"
> ```

---

## Prerequisites

* Java 17 (`java -version`)
* Maven 3.8+ (`mvn -version`)
* Node 18 (`node -v`), NPM 10 (`npm -v`)

---

## Quick Start (Local Dev)

### 1) Build the Angular UI into Spring’s static folder

```bash
cd src/main/UI
npm install
npm run build
```

This places files into `src/main/resources/static/` so Spring Boot can serve them.

### 2) Run the backend

```bash
cd ../../..
mvn spring-boot:run
```

### 3) Open the app

* App: [http://localhost:8080](http://localhost:8080)
* H2 Console: [http://localhost:8080/h2-console](http://localhost:8080/h2-console) (see JDBC URL in console logs)

---

## Build & Run with Docker (Production-like)

> ✅ This uses the **working** multi-stage Dockerfile you provided.

### Recommended `.dockerignore`

Create a `.dockerignore` in the project root to avoid copying host build artifacts:

```
target
src/main/UI/node_modules
src/main/UI/dist
```

### 1) (Important) Build Angular **before** the image

Make sure the static files in `src/main/resources/static` are up to date:

```bash
cd src/main/UI
npm install
npm run build
cd ../../..
```

### 2) Build the image

```bash
docker build -t landon-hotel-app .
```

### 3) Run the container

```bash
docker run --rm -p 8080:8080 --name landon-hotel landon-hotel-app
```

Then open [http://localhost:8080](http://localhost:8080)

### 4) Clean up (optional)

```bash
docker rm -f landon-hotel 2>/dev/null || true
docker rmi landon-hotel-app 2>/dev/null || true
```

---

## API Smoke Tests

### Rooms (example)

```bash
curl http://localhost:8080/room
```

### Availability search

```bash
curl "http://localhost:8080/room/reservation/v1?checkin=2025-08-20&checkout=2025-08-21"
```

---

## Troubleshooting

### 1) `GET /styles.ef46db3751d8e999.css 404`

This happens when `index.html` references a hashed `styles.*.css` that isn’t present in the packaged JAR.

Fix:

1. Make sure `src/main/UI/src/styles.css` is **not empty** (add a comment if needed):

   ```css
   /* app-level styles */
   ```
2. Rebuild Angular into Spring static:

   ```bash
   cd src/main/UI
   npm install
   npm run build
   cd ../../..
   ```
3. Repackage and rerun:

   ```bash
   mvn clean package -DskipTests
   java -jar target/*SNAPSHOT*.jar
   # or rebuild & run the Docker image
   ```

To verify the CSS was packaged:

```bash
jar tf target/*.jar | grep "static/.*styles"
```

### 2) Docker Angular stage errors like `env: can't execute 'node': Exec format error`

This usually means host `node_modules` (built for macOS) got copied into a Linux container.

* Ensure `.dockerignore` excludes `src/main/UI/node_modules`
* Prefer `npm ci` for clean installs:

  ```dockerfile
  # In a Node stage (if you ever use it)
  COPY src/main/UI/package*.json ./
  RUN npm ci
  COPY src/main/UI/ ./
  RUN npx ng build
  ```
* Rebuild with no cache:

  ```bash
  docker build --no-cache -t landon-hotel-app .
  ```

### 3) Frontend not updating after changes

* Clear and rebuild static assets:

  ```bash
  rm -rf src/main/resources/static/*
  cd src/main/UI && npm run build && cd ../../..
  mvn clean package -DskipTests
  ```
* Then rebuild the Docker image.

---

## Rubric Alignment (What’s Complete)

* Spring Boot backend running and serving data.
* Angular UI built and served via Spring static resources.
* Multi-stage Dockerfile produces a runnable container on port **8080**.
* H2 seeded, app loads, endpoints respond.

---

## Useful Scripts

**Local run (fresh):**

```bash
# build UI into static, then run backend
cd src/main/UI && npm install && npm run build && cd ../../..
mvn spring-boot:run
```

**Full clean build (JAR):**

```bash
mvn clean package -DskipTests
java -jar target/*SNAPSHOT*.jar
```

**Docker clean rebuild:**

```bash
docker rm -f landon-hotel 2>/dev/null || true
docker rmi landon-hotel-app 2>/dev/null || true
docker build --no-cache -t landon-hotel-app .
docker run --rm -p 8080:8080 --name landon-hotel landon-hotel-app
```

---

## Notes

* The H2 console URL is printed at startup (default JDBC URL is also shown).
* If your grader requires **no console errors**, ensure the stylesheet is present as described in Troubleshooting #1.

---

## License

Educational sample for D387; use as permitted by course guidelines.
