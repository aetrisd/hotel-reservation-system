# Hotel Reservation System

A full-stack hotel room reservation application with a Spring Boot REST API, Angular frontend, multithreaded resource loading, internationalization support, and Docker deployment.

## Tech Stack

**Backend**
- Java 17
- Spring Boot 2.7.2
- Spring Data JPA / Hibernate
- H2 Database

**Frontend**
- Angular 14
- TypeScript 4.7
- Node.js 18+

**Infrastructure**
- Docker
- Maven (with Angular build integration)

## Features

- Browse available rooms by check-in and check-out date
- Create reservations via REST API
- Multithreaded welcome message loading using a fixed thread pool (`ExecutorService.newFixedThreadPool(8)`)
- Internationalization: English (`en_US`) and French-Canadian (`fr_CA`) messages loaded asynchronously from properties files
- Timezone-aware meeting time display in EST, MST, and UTC using Java's `ZonedDateTime` API
- Request/response conversion using Spring's `ConversionService` pattern
- Angular frontend served as static assets from the Spring Boot application
- Docker support for containerized deployment

## Prerequisites

- Java 17+
- Maven 3.8+
- Node.js 18+ and Angular CLI (`npm install -g @angular/cli`)

## Getting Started

**Build and run locally**

```bash
./mvnw clean package
./mvnw spring-boot:run
```

The Maven build automatically compiles the Angular frontend and copies static assets into `src/main/resources/static/`.

Application runs at `http://localhost:8080`

**Run with Docker**

```bash
docker build -t hotel-reservation .
docker run -d -p 8080:8080 hotel-reservation
```

## API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/v1/?checkin=YYYY-MM-DD&checkout=YYYY-MM-DD` | List available rooms |
| GET | `/api/v1/{roomId}` | Get room details |
| POST | `/api/v1/` | Create a reservation |
| GET | `/api/v1/welcome` | Welcome message (English) |
| GET | `/api/v1/welcomeFR` | Welcome message (French-Canadian) |
| GET | `/api/v1/meetingTimeEST` | Current meeting time in EST |
| GET | `/api/v1/meetingTimeMST` | Current meeting time in MST |
| GET | `/api/v1/meetingTimeUTC` | Current meeting time in UTC |

## Project Structure

```
src/
├── main/
│   ├── java/com/adepetris/hotelreservation/
│   │   ├── entity/         # JPA entities (Room, Reservation)
│   │   ├── repository/     # Spring Data repositories
│   │   ├── rest/           # REST controllers
│   │   ├── convertor/      # Request/response converters
│   │   ├── model/          # DTOs
│   │   └── config/         # App configuration
│   ├── UI/                 # Angular frontend
│   └── resources/
│       ├── translation_en_US.properties
│       └── translation_fr_CA.properties
Dockerfile
```
