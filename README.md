# Peer Tutoring Exchange

A Spring Boot REST API for a directory of tutors and their tutoring offers (Lab 02).

## Features
- Create, list, read, replace (PUT) and partially update (PATCH) tutors and offers
- Exact, case-insensitive tag search for both
- List the offers belonging to a tutor
- Request validation, unique emails, and meaningful HTTP status codes
- Data persisted in MySQL through JPA/Hibernate

Booking, authentication, pagination and a global error handler are outside Lab 02.

## Technologies and dependencies
| Item | Use |
|---|---|
| Java 17, Maven 3.6.3+ | Language and build |
| Spring Boot 3.5.16 | Application framework |
| spring-boot-starter-web | REST controllers, JSON |
| spring-boot-starter-data-jpa | Spring Data JPA and Hibernate |
| spring-boot-starter-validation | Bean Validation |
| mysql-connector-j | MySQL driver |
| spring-boot-starter-test, H2 | Automated tests only |

## Project structure
```text
src/main/java/edu/sst/peertutoringexchange/
  PeerTutoringExchangeApplication.java
  controller/  TutorProfileController, TutoringOfferController
  service/     TutorProfileService, TutoringOfferService, TagNormalizer
  repository/  TutorProfileRepository, TutoringOfferRepository
  entity/      TutorProfile, TutoringOffer
  dto/         8 request/response records, ValidationRules
src/main/resources/application.properties
src/test/      API integration tests
postman/       Postman collection
```

A request flows Controller → Service → Repository → MySQL. Entities never leave the service layer.

## Database setup
1. Install MySQL 8 and start the server.
2. The default URL creates the `peer_tutoring` database automatically. If your user lacks permission, run `CREATE DATABASE peer_tutoring CHARACTER SET utf8mb4;` yourself.
3. Supply your credentials in one of two ways.

**Option A (simplest):** create `application-local.properties` next to `pom.xml`. Git ignores it.

```properties
spring.datasource.username=root
spring.datasource.password=your_mysql_password
```

**Option B:** set environment variables.

| Variable | Default |
|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/peer_tutoring?createDatabaseIfNotExist=true` |
| `DB_USERNAME` | `root` |
| `DB_PASSWORD` | empty |
| `SERVER_PORT` | `8080` |

PowerShell: `$env:DB_PASSWORD="your_password"`. macOS/Linux: `export DB_PASSWORD=your_password`.

Tables are created on first start (`ddl-auto=update`) and data survives restarts.

## Run in VS Code
1. Install JDK 17 and Maven. Check with `java -version` and `mvn -version`.
2. Install the **Extension Pack for Java** (the Spring Boot Extension Pack is optional).
3. **File → Open Folder** and pick the folder that contains `pom.xml`. Wait for the Maven import (internet is needed the first time).
4. Do the database setup above.
5. In the terminal run `mvn spring-boot:run`, or open `PeerTutoringExchangeApplication.java` and click **Run**. Start it from the project root so the local properties file is found.
6. The API is at `http://localhost:8080`.

## API endpoints
| Method | Path | Java method | Success |
|---|---|---|---|
| POST | /api/profiles | create | 201 |
| GET | /api/profiles | findAll | 200 |
| GET | /api/profiles/{id} | findById | 200 |
| PUT | /api/profiles/{id} | replace | 200 |
| PATCH | /api/profiles/{id} | patch | 200 |
| GET | /api/profiles/search?tag=java | searchByTag | 200 |
| POST | /api/listings | create | 201 |
| GET | /api/listings | findAll | 200 |
| GET | /api/listings/{id} | findById | 200 |
| PUT | /api/listings/{id} | replace | 200 |
| PATCH | /api/listings/{id} | patch | 200 |
| GET | /api/listings/search?tag=java | searchByTag | 200 |
| GET | /api/listings/by-owner/{ownerId} | findByOwnerId | 200 |

### Example requests and responses
IDs shown assume an empty database.

**Create a tutor:** `POST /api/profiles`

```json
{"name":"Asha Rao","email":"asha@example.test","bio":"Teaches Java to beginners","subjectTags":["java"]}
```

Response `201`:

```json
{"id":1,"name":"Asha Rao","email":"asha@example.test","bio":"Teaches Java to beginners","subjectTags":["java"]}
```

**Create an offer:** `POST /api/listings`

```json
{"title":"Java collections practice","description":"Beginner exercises on lists and maps","topicTags":["collections"],"ownerId":1}
```

Response `201`:

```json
{"id":1,"title":"Java collections practice","description":"Beginner exercises on lists and maps","topicTags":["collections"],"ownerId":1}
```

**Reads**
- `GET /api/profiles/1` returns the profile object above; `GET /api/listings/1` returns the offer object.
- `GET /api/profiles`, `/api/profiles/search?tag=JAVA` return an array of profile objects.
- `GET /api/listings`, `/api/listings/search?tag=Collections`, `/api/listings/by-owner/1` return an array of offer objects.
- A search with no match returns `[]`.

**Replace:** `PUT /api/profiles/1` takes the same four fields as create. `PUT /api/listings/1` takes the same four fields as create. Both return the updated object with the same ID.

**Partial update:** `PATCH /api/profiles/1` with `{"bio":"Java mentor"}` returns:

```json
{"id":1,"name":"Asha Rao","email":"asha@example.test","bio":"Java mentor","subjectTags":["java"]}
```

`PATCH /api/listings/1` with `{"title":"Java collections workshop"}` changes only the title.

**Errors** use Spring Boot's default body (`timestamp`, `status`, `error`, `message`, `path`). Validation failures also include an `errors` list whose `defaultMessage` explains each problem.

## DTO design decisions
- Each resource has separate create, replace, patch and response DTOs, written as Java records (short and immutable).
- Create and replace currently have the same fields but stay separate, as required, so each can change independently.
- Requests have no `id`: the database generates it and updates take it from the URL. An `id` or unknown property in the body is ignored, so check spelling in PATCH requests.
- Responses expose `ownerId`, not the whole owner, which keeps them small and avoids lazy-loading problems.
- Tags are returned sorted.

### Validation rules
| Field | Rule |
|---|---|
| name | required, max 100 |
| email | required, valid address with a dot in the domain, max 254 |
| bio, description | required, max 1000 |
| title | required, max 150 |
| tags | at least one; each max 50; English letters, digits, spaces, `+ # . _ -` |
| ownerId | required, positive, must exist |

Emails and tags are trimmed and stored in lower case; other text is trimmed. The tag character rule exists because MySQL's default collation treats `java` and `jàva` as equal, which would break exact matching.

## JPA relationship
`TutoringOffer.owner` is `@ManyToOne(optional = false)` with a non-null `owner_id` foreign key, so many offers can point to one tutor and every offer has one. The relationship is one-directional: `TutorProfile` needs no offer list because offers are fetched with `findByOwner_Id`.

Tags use `@ElementCollection`, stored in `tutor_profile_tags` and `tutoring_offer_tags`, one row per tag. Search joins that table and compares the whole value with `lower(t) = lower(:tag)`; `distinct` returns each record once. `:tag` is a bound parameter, which prevents injection.

The service checks for an existing email (ignoring case) before saving, and the unique database column covers simultaneous requests.

## PUT and PATCH behaviour
- **PUT** replaces the whole editable state. All fields are required; a missing one gives 400 and nothing changes.
- **PATCH** changes only supplied fields.
- **Explicit `null` means the same as omitted: the stored value is kept.** Every field is mandatory, so none can be cleared.
- A supplied value must still be valid: `""`, `"   "` or `[]` gives 400.
- Supplied tags replace the whole tag set.

## HTTP status codes
| Status | When |
|---|---|
| 200 | Successful read or update |
| 201 | Successful create |
| 400 | Invalid field, malformed JSON, non-numeric ID, missing or blank `tag` |
| 404 | Unknown profile, offer or owner |
| 409 | Email already used by another tutor |

A service throws `ResponseStatusException` for 404 and 409, so no global error handler is needed.

## Testing and verification

### Automated tests (no MySQL needed)

Run:

```bash
mvn clean test
```

These use H2 in MySQL mode and cover CRUD, updates, search, owner lookup, 400, 404 and 409.

### Postman
1. Start with an empty database (`DROP DATABASE peer_tutoring;` if you ran it before), then start the app.
2. Import `postman/Peer-Tutoring-Exchange.postman_collection.json`.
3. Run folders 1 to 4 in order (Collection Runner).
4. **Restart check:** stop the app, start it again, then run folder 5. Do not drop the database in between.

The collection saves generated IDs in variables automatically.

### Verification results

| Check | Result |
|---|---|
| Main sources compile with JDK 17 | Passed |
| Automated tests (`mvn clean test`) | Passed — 6 tests, 0 failures, 0 errors |
| Application startup with MySQL | Passed |
| Tutor profile creation | Passed |
| Tutor profile retrieval | Passed |
| Case-insensitive tag search | Passed |
| Tutoring offer creation with an existing tutor | Passed |
| Full Postman collection run | Not yet verified |
| Database persistence after application restart | Not yet verified |

Automated tests use an H2 in-memory database. Manual API checks were performed against the local MySQL database.

## Submitting

The project is hosted on GitHub:

[https://github.com/vedikaverma1608/peer-tutoring-exchange](https://github.com/vedikaverma1608/peer-tutoring-exchange)

To check the latest commit hash:

```bash
git rev-parse HEAD
```

Ensure the latest changes are committed and pushed to the `main` branch. Confirm that the instructor can access the repository.