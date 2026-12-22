# File Reader App (Spring Boot + React)

Login page -> upload a .txt / .csv / .xlsx / .xls file -> backend parses it -> data shown in the UI
(text as lines, Excel as one tab per sheet with a table).

## Run

Backend (Java 21, Maven):
    cd backend
    mvn spring-boot:run          # http://localhost:8080

Frontend (Node 18+):
    cd frontend
    npm install
    npm run dev                  # http://localhost:5173

Default login: admin / admin123   (backend/src/main/resources/application.properties)

## API
- POST /api/auth/login        {username, password} -> {token, username}
- POST /api/files/upload      multipart "file", header Authorization: Bearer <token>
    -> {fileName, type: "text"|"excel", lines | sheets:[{name, headers, rows}]}

## Before production
- Set APP_JWT_SECRET (32+ chars) and change app.auth.username / password.
- Replace the single configured user with a users table (JPA + BCrypt hashes).
- Set app.cors.allowed-origin to your real frontend URL; set VITE_API_URL in frontend/.env.
- Limits: 10 MB per file, 10,000 rows per sheet (FileParserService.MAX_ROWS_PER_SHEET).
