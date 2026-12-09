FROM maven:3.9.6-eclipse-temurin-21 AS build
WORKDIR /app

COPY common-lib/pom.xml common-lib/pom.xml
COPY common-lib/src common-lib/src
RUN mvn -f common-lib/pom.xml clean install -DskipTests -Dmaven.test.skip=true

COPY notebase-backend/pom.xml notebase-backend/pom.xml
COPY notebase-backend/src notebase-backend/src
RUN mvn -f notebase-backend/pom.xml clean package -DskipTests -Dmaven.test.skip=true

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/notebase-backend/target/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]