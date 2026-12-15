FROM maven:3.9-eclipse-temurin-17 AS build

WORKDIR /build

COPY pom.xml ./
COPY src ./src

RUN mvn -B package -DskipTests

FROM tomcat:10.1-jdk17-temurin

RUN rm -rf /usr/local/tomcat/webapps/* \
    && sed -i 's/port="8080"/port="${port.http}"/' \
       /usr/local/tomcat/conf/server.xml

COPY --from=build /build/target/excercise_chap13.war \
    /usr/local/tomcat/webapps/ROOT.war

CMD ["sh", "-c", "export CATALINA_OPTS=\"$CATALINA_OPTS -Dport.http=${PORT:-8080}\"; exec catalina.sh run"]