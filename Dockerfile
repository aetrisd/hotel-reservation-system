FROM openjdk

VOLUME /tmp

ADD target/hotel-reservation-system-0.0.2-SNAPSHOT.jar app.jar

RUN touch /app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]

