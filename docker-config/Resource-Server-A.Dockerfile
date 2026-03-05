FROM maven:3.9.11-eclipse-temurin-25 AS maven_tool
COPY resource-server-common/src /tmp/resource-server-common/src
COPY resource-server-a/src /tmp/resource-server-a/src/
COPY pom.xml /tmp/pom.xml
COPY company/pom.xml /tmp/company/pom.xml
COPY resource-server-common/pom.xml /tmp/resource-server-common/pom.xml
COPY resource-server-a/pom.xml /tmp/resource-server-a/pom.xml
COPY resource-server-b/pom.xml /tmp/resource-server-b/pom.xml
COPY gui-client/pom.xml /tmp/gui-client/pom.xml
WORKDIR /tmp/
RUN mvn -f pom.xml --projects resource-server-common,resource-server-a install -DskipTests

FROM eclipse-temurin:25
COPY --from=maven_tool /tmp/resource-server-a/target/Study25-resource-server-a-1.0.0-SNAPSHOT.jar application.jar
ENTRYPOINT ["java","-jar","application.jar"]