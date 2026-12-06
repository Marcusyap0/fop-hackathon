# Builds and runs the web version (pricehikealert.web.WebServer) on a server such as Render.
# The API key is NOT in the image: set ILMU_API_KEY in the host's environment settings.
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/target/PriceHikeAlert-1.0.jar app.jar
COPY web web
COPY demo-data demo-data
COPY demo-data data
# config.txt is written at start-up from environment variables, so the key never enters GitHub.
CMD sh -c 'printf "%s\n" "apiUrl=https://api.ilmu.ai/v1/chat/completions" "model=${ILMU_MODEL:-ilmu-v3.1}" "key=${ILMU_API_KEY}" "maxCallsPerHour=${AI_MAX_PER_HOUR:-30}" > config.txt && exec java -Xmx300m -cp app.jar pricehikealert.web.WebServer'
