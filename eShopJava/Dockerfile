# Builds either Spring Boot service: docker build --build-arg MODULE=catalog-web|catalog-api -t <image> eShopJava
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY pom.xml .
COPY catalog-domain/pom.xml catalog-domain/
COPY catalog-web/pom.xml catalog-web/
COPY catalog-api/pom.xml catalog-api/
ARG MODULE=catalog-web
RUN mvn -B -q -pl ${MODULE} -am dependency:go-offline -DexcludeArtifactIds=catalog-domain || true
COPY . .
RUN mvn -B -q -pl ${MODULE} -am -DskipTests package && cp ${MODULE}/target/${MODULE}.jar /app.jar

FROM eclipse-temurin:21-jre
RUN groupadd --system eshop && useradd --system --gid eshop --home /app eshop
WORKDIR /app
COPY --from=build /app.jar app.jar
USER eshop
ENV PORT=8080 \
    JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=75"
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
