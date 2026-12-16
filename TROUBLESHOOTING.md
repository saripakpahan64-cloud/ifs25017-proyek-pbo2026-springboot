# Mengatasi 502 Bad Gateway (nginx) pada KopiCraft

**502 = nginx hidup, tetapi aplikasi Spring Boot di belakangnya tidak menjawab.**
Jadi selalu cek aplikasinya, bukan nginx-nya.

## Penyebab yang ditemukan di proyek ini & perbaikannya

| # | Penyebab | Perbaikan |
|---|----------|-----------|
| 1 | Tidak ada Dockerfile/compose; Jenkinsfile berhenti di `package` (tidak ada deploy) | `Dockerfile`, `docker-compose.yml`, stage **Deploy** di `Jenkinsfile` |
| 2 | `DB_HOST/PORT/DATABASE/USERNAME/PASSWORD` tanpa default -> crash saat startup bila env kosong | Default ditambahkan di `application.yaml` |
| 3 | Tidak ada `forward-headers-strategy` di balik proxy -> URL/WebSocket Vaadin salah | `server.forward-headers-strategy: framework` |
| 4 | Build tanpa `-Pproduction` + `vaadin-dev` ikut -> mode dev gagal di server | `Dockerfile` memakai `-Pproduction`; `vaadin-dev` dipindah ke profile `dev` |
| 5 | nginx: tak ada header WebSocket & `client_max_body_size` 1 MB (upload foto 413) | contoh di `deploy/nginx.conf` |
<<<<<<< HEAD

## Cara men-deploy (di server)
=======
| 6 | Database Delcom lewat PgBouncer (port 6432) -> error `prepared statement does not exist` | `?prepareThreshold=0` pada URL JDBC di `application.yaml` |
| 7 | Build gagal: `RouterLink` diimpor dari package yang salah di `LoginView` dan `RegisterView` | Impor diganti ke `com.vaadin.flow.router.RouterLink` |

## Cara men-deploy (di server dengan Docker)
>>>>>>> 7403d15505b585bca0153fbac64f052c29e6d378

```bash
cp .env.example .env          # isi DB_PASSWORD, ROOT_PASSWORD, OPENAI_*
docker compose up -d --build
docker compose ps             # app harus "healthy"
docker compose logs -f app    # cari "Started App in ... seconds"
curl -I http://127.0.0.1:8080 # harus 200/302, bukan "connection refused"
```

Pastikan `proxy_pass` nginx menunjuk port yang sama dengan port aplikasi (`8080`).

## Diagnosis cepat bila 502 muncul lagi

1. `docker compose ps` / `ss -ltnp | grep 8080` -> apakah ada yang listen di 8080?
2. `docker compose logs --tail=200 app` -> baca error pertama:
   - `Connection refused` / `UnknownHost` ke DB -> `DB_HOST` salah (di Docker harus `db`).
   - `password authentication failed` -> `DB_USERNAME`/`DB_PASSWORD` tidak cocok dengan Postgres.
   - `Port 8080 was already in use` -> ubah `APP_PORT` dan `proxy_pass`.
   - `OutOfMemoryError` / container restart terus -> naikkan RAM atau atur `JAVA_OPTS`.
3. `tail -n 50 /var/log/nginx/error.log` -> `connect() failed (111)` = app mati; `upstream timed out` = app lambat.

## Deploy Delcom gagal: `Command failed: mvn clean package -DskipTests -Pproduction`

<<<<<<< HEAD
Server Delcom menjalankan `mvn` langsung (bukan Docker) memakai JDK bawaan server, bukan JDK 25.
Karena itu `java.version` diturunkan ke **21** (minimum Vaadin 25; kode tidak memakai fitur Java 22+).
Bila masih gagal, jalankan perintah yang sama di komputer sendiri untuk melihat error lengkapnya:

```bash
mvn -v                                  # lihat versi Java yang dipakai Maven
mvn clean package -DskipTests -Pproduction
```
=======
Server Delcom menjalankan `mvn` langsung (bukan Docker). Log Delcom tidak menampilkan output Maven,
jadi jalankan perintah yang sama di komputer sendiri untuk melihat error lengkapnya.

Di Command Prompt (cmd):

```cmd
.\mvnw.cmd clean package -DskipTests -Pproduction > build.log 2>&1
powershell -command "Get-Content build.log -Tail 40"
```

Di PowerShell:

```powershell
java -version
.\mvnw.cmd clean package -DskipTests -Pproduction 2>&1 | Tee-Object build.log
```

Jangan commit `build.log` (sudah ada di `.gitignore`).
>>>>>>> 7403d15505b585bca0153fbac64f052c29e6d378
