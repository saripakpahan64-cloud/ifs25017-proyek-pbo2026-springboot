# ============ Tahap 1: build (JDK 21 + Maven + Node otomatis oleh Vaadin) ============
FROM maven:3-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml ./
COPY vite.config.ts ./
COPY src ./src
# -Pproduction => bundle frontend Vaadin dibangun (tanpa ini aplikasi mencoba mode dev & gagal jalan)
RUN mvn -B -DskipTests -Pproduction package

# ============ Tahap 2: runtime ringan ============
FROM eclipse-temurin:21-jre
RUN useradd --system --create-home --uid 1001 kopicraft \
 && mkdir -p /app/uploads && chown -R kopicraft:kopicraft /app
WORKDIR /app
<<<<<<< HEAD
COPY --from=build /build/target/ifs25017-proyek-pbo2026-springboot-kopicraft-0.0.1-SNAPSHOT.jar app.jar
=======
COPY --from=build /build/target/ifs25017-proyek-pbo2026-springboot-0.0.1-SNAPSHOT.jar app.jar
>>>>>>> 7403d15505b585bca0153fbac64f052c29e6d378
USER kopicraft

ENV APP_PORT=8080 \
    UPLOAD_DIR=/app/uploads \
    JAVA_OPTS="-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError"
VOLUME ["/app/uploads"]
EXPOSE 8080

# Cek port benar-benar terbuka (inilah yang membuat nginx 502 bila gagal)
HEALTHCHECK --interval=15s --timeout=5s --start-period=90s --retries=5 \
  CMD bash -c '</dev/tcp/127.0.0.1/${APP_PORT}' || exit 1

<<<<<<< HEAD
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
=======
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]
>>>>>>> 7403d15505b585bca0153fbac64f052c29e6d378
