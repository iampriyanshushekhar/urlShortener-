# URL Shortener (React + Supabase + Spring Boot)

This app uses React (Vite) and Tailwind for the frontend, Supabase for Auth and Storage, and a Spring Boot backend for URL creation, listing, resolving, and click tracking.

## Run locally

1) Backend (Spring Boot)

```
cd spring-backend/url-service
mvn spring-boot:run
```

API: `http://localhost:8080`

Or with Docker (no Maven needed):

```
docker build -t url-service .
docker run -p 8080:8080 url-service
```

2) Frontend (Vite)

```
npm install
npm run dev
```

Frontend: `http://localhost:5173`

## Configuration

- Supabase credentials: configure in `src/db/supabase.js` as before (Auth + Storage).
- Backend base URL: `src/db/config.js` (defaults to `http://localhost:8080`).
- CORS: update `app.cors.allowed-origins` in `spring-backend/url-service/src/main/resources/application.yml` if needed.

## Notes

- Redirects go through the backend at `/{code}`, which records a click then issues a 302 to the long URL.
- Frontend still uploads QR images to Supabase Storage.
