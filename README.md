# GHRUHA (Java backend)

Backend: Java 21, Spring Boot 4.2, MongoDB. Frontend: unchanged.

## Run locally
    cd Backend
    cp .env.example .env    # then fill in the values (no quotes)
    mvn spring-boot:run

The API listens on http://localhost:10000.

## Deploy on Render
Create the service with the Docker runtime and root directory `Backend`,
then set `MONGO_URI` and `JWT_SECRET`.
