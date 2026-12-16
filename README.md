# Peer Tutoring Exchange

Spring Boot API for a directory of tutors and their tutoring offers.

- Base package: `edu.sst.peertutoringexchange`
- Entry point: `PeerTutoringExchangeApplication`
- Stack: Java 17, Spring Boot 4.2, Spring Data JPA, Bean Validation, H2 (default) / PostgreSQL

## Modules

| Module | Controller | Service | Repository |
|---|---|---|---|
| TutorProfile | `TutorProfileController` | `TutorProfileService` | `TutorProfileRepository` |
| TutoringOffer | `TutoringOfferController` | `TutoringOfferService` | `TutoringOfferRepository` |

### Data model (`edu.sst.peertutoringexchange.entity`)

- **TutorProfile**: `id` (generated), `name`, `contactEmail` (unique), `bio`, `subjectTags`
- **TutoringOffer**: `id` (generated), `title`, `description`, `learnerLevel` (`BEGINNER` / `INTERMEDIATE` / `ADVANCED`, optional), `topicTags`, `tutor` (`@ManyToOne`, non-null FK `tutor_id`)

One profile owns many offers. Every offer must reference an existing profile. Tags are stored lower-case, so tag search ignores case.

## Endpoints

| Method | Path | Purpose |
|---|---|---|
| POST | `/api/tutors` | Create a tutor profile (409 if the email already exists) |
| GET | `/api/tutors?tag=java` | List tutors, optionally by subject tag |
| GET | `/api/tutors/{id}` | Get one tutor |
| GET | `/api/tutors/{id}/offers` | List the offers owned by a tutor |
| POST | `/api/offers` | Create an offer (404 if `tutorId` does not exist) |
| GET | `/api/offers?tag=collections` | List offers, optionally by topic tag |
| GET | `/api/offers/{id}` | Get one offer |

Errors are returned as RFC 9457 problem details (`application/problem+json`). Validation errors include an `errors` map of field to message.

## Run locally

```bash
./mvnw spring-boot:run          # Windows: mvnw.cmd spring-boot:run
```

Starts on http://localhost:8080 with an in-memory H2 database (console at `/h2-console`, JDBC URL `jdbc:h2:mem:peertutoring`).

To use PostgreSQL instead:

```bash
DB_URL=jdbc:postgresql://localhost:5432/peertutoring DB_USERNAME=... DB_PASSWORD=... \
  ./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres
```

## Test

```bash
./mvnw test
```

`SampleWalkthroughIntegrationTest` runs the sample from the brief end to end.

## Sample walkthrough

```bash
curl -X POST localhost:8080/api/tutors -H "Content-Type: application/json" \
  -d '{"name":"Asha Rao","contactEmail":"asha@example.test","bio":"Teaches Java to beginners","subjectTags":["java"]}'

curl -X POST localhost:8080/api/offers -H "Content-Type: application/json" \
  -d '{"title":"Java collections practice","description":"Beginner exercises on lists and maps","topicTags":["collections"],"tutorId":1}'

curl "localhost:8080/api/tutors?tag=java"
curl "localhost:8080/api/offers?tag=collections"
curl localhost:8080/api/tutors/1/offers
```
