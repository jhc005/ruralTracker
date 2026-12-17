# RuralTracker

Panel para propietarios de casas en alquiler: reservas, facturación y gastos.

## Stack

- **backend/**: Java 21, Spring Boot 4.1, Spring Security (valida los JWT de Supabase), JPA, Flyway
- **frontend/**: React, TypeScript, Vite, Tailwind CSS, supabase-js
- **Base de datos y login**: Supabase

## Requisitos

- JDK 21 o superior
- Node 22 o superior
- Un `.env` en esta carpeta (no se sube a Git) con:

```
VITE_SUPABASE_URL=
VITE_SUPABASE_PUBLISHABLE_KEY=
SUPABASE_URL=
DB_URL=
DB_USER=
DB_PASSWORD=
```

## Arrancar

Hacen falta dos terminales, las dos desde la carpeta `ruralTracker`.

Backend (http://localhost:8080):

```powershell
cd backend; .\mvnw.cmd spring-boot:run
```

Frontend (http://localhost:5173):

```powershell
cd frontend; npm install; npm run dev
```

## Tests

Usan un PostgreSQL temporal, no tocan Supabase.

```powershell
cd backend; .\mvnw.cmd test
```

## Cambios en la base de datos

Las migraciones están en `backend/src/main/resources/db/migration/` y Flyway las aplica al arrancar.
No se edita una migración ya aplicada: se crea otra nueva (`V2__lo_que_sea.sql`).
