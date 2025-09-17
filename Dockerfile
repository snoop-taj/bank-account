FROM maven:3-openjdk-17-slim

RUN addgroup --gid 1000 maven && adduser --system -uid 1000 --gid 1000 maven && chown -R maven:maven /home/maven
USER maven

RUN mkdir -p /home/maven/.m2

WORKDIR /code
COPY pom.xml .
COPY src/ /code/src/
ENV JAVA_OPTS='--add-opens=java.base/sun.nio.ch=ALL-UNNAMED --add-opens=java.base/java.nio=ALL-UNNAMED'

ADD target/data-ingestion-0.0.1-SNAPSHOT.jar /home/maven/app.jar

#CMD ["mvn", "spring-boot:run"]
ENTRYPOINT ["java","--add-opens=java.base/sun.nio.ch=ALL-UNNAMED", "-jar","/home/maven/app.jar"]

