# File Reader - single jar (Spring Boot + React)

One executable jar contains the Java API and the built React UI.
Login -> upload .txt/.csv/.log/.xlsx/.xls -> parsed data is shown in the browser.

## Build and run (needs Java 21 + Maven; Node is downloaded automatically by Maven)
    mvn clean package
    java -jar target/app.jar
    # open http://localhost:8080   (login: admin / admin123)

Set real credentials:
    APP_AUTH_USERNAME=admin APP_AUTH_PASSWORD=secret APP_JWT_SECRET=<32+ random chars> java -jar target/app.jar

## Develop with hot reload
    mvn spring-boot:run          # API on :8080  
    cd frontend && npm install && npm run dev    # UI on :5173, proxies /api to :8080

## Docker
    docker build -t file-reader .
    docker run -p 8080:8080 -e APP_AUTH_PASSWORD=secret -e APP_JWT_SECRET=$(openssl rand -base64 48) file-reader

## Render
Push this folder as the ROOT of a GitHub repo (Dockerfile + pom.xml at the top level), then
New > Web Service > Docker (default Dockerfile path ./Dockerfile), or New > Blueprint (uses render.yaml).
Set env vars APP_AUTH_PASSWORD and APP_JWT_SECRET. Render supplies PORT automatically.

## Notes
- Nothing is stored: files are parsed in memory and returned; no database.
- Limits: 10 MB per file, 10,000 rows per sheet.
- For a WAR instead of a jar, change <packaging> to war and extend SpringBootServletInitializer.
