FROM eclipse-temurin:17-jdk AS build

WORKDIR /app

COPY gradlew gradlew
COPY gradle gradle
COPY build.gradle.kts settings.gradle.kts ./
RUN chmod +x gradlew

COPY src src
RUN ./gradlew bootJar --no-daemon

FROM eclipse-temurin:17-jre

WORKDIR /app

COPY --from=build /app/build/libs/*.jar /app/

CMD ["sh", "-c", "java ${JAVA_OPTS} -jar $(find /app -maxdepth 1 -name '*.jar' ! -name '*-plain.jar' | head -n 1)"]
