FROM alpine/java:21-jre
RUN apk add --no-cache tzdata
ENV TZ=Europe/Moscow
WORKDIR /app
COPY build/libs/booking-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]