# ifs25017-proyek-pbo2026-springboot-kopicraft

KopiCraft: Latihan (Roastery) + Studi Kasus (KopiCraft AI: resep seduh + Generate AI).
Spring Boot 4.1.2 · Vaadin 25.3.4 · JDBC PostgreSQL · Java 21+ · Clean Architecture.

## Menjalankan
1. `CREATE DATABASE pbo2026_kopicraft;` (psql / pgAdmin / DBeaver)
2. Salin `.env.example` ke `.env`, sesuaikan `DB_*`, `OPENAI_*`. Bila `OPENAI_*` kosong, AI palsu (InMemory) dipakai.
3. `./mvnw spring-boot:run` atau di Windows `.\dev.ps1 run` → http://localhost:8080
4. Login admin dari `ROOT_USERNAME` / `ROOT_PASSWORD` (default admin/admin).

**Maven Wrapper**: `mvnw`/`mvnw.cmd` di sini sederhana (mengunduh Maven 3.9.11 sekali). Boleh ditimpa dengan `mvnw`, `mvnw.cmd`, dan `.mvn/` resmi dari proyek lain.

## Deploy (Docker)
```bash
cp .env.example .env && docker compose up -d --build
```
App di port 8080; contoh vhost nginx ada di `deploy/nginx.conf`. Jika muncul **502 Bad Gateway**, lihat `TROUBLESHOOTING.md`.

## Tes
`./mvnw clean verify` → unit test + H2 + Jacoco (view/auth/App dikecualikan).

## Peta fitur
| Fitur | File |
|---|---|
| Resep seduh (entity, rasio 1:16.00) | `domain/entity/BrewRecipe`, `BrewMethod`, `BrewMethodFilter`, `AiGeneratedRecipe` |
| Port | `IBrewRecipeRepository`, `IBrewAiService` |
| Use case | `BrewUseCase`, `BrewAiUseCase`, ringkasan di `RoastUseCase.summary` |
| Adapter | `JdbcBrewRecipeRepository`, `BrewRecipeRepository`, `OpenAiBrewService`, `InMemoryBrewAiService`, `BrewPresenter` |
| UI | `RecipesView`, `RoasteryView` (kartu ringkasan), `UserBatchesView`, `MainLayout` |
