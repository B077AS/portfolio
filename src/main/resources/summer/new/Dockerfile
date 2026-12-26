# First: mvn package
FROM eclipse-temurin:25-jre
WORKDIR /app
~if h2
RUN mkdir data && chown 1000 data
VOLUME /app/data
~end
~if sqlite
RUN mkdir data && chown 1000 data
VOLUME /app/data
ENV DB_URL=jdbc:sqlite:data/[[artifact]].db
~end
COPY target/[[artifact]].jar app.jar
USER 1000
EXPOSE [[port]]
ENTRYPOINT ["java", "-jar", "app.jar"]
