# Campus Equipment Lending

Spring Boot Lab 02: a directory of profiles (`LendingDeskProfile`) and their listings (`EquipmentItem`).
Each module has a REST controller, a service, a JPA repository and DTOs.

- Base package: `edu.sst.campusequipmentlending`
- Entry point: `CampusEquipmentLendingApplication`
- Stack: Java 17, Spring Boot 3.4.5, Spring Data JPA, Bean Validation, H2

## Setup and database

Requirements: JDK 17 or newer. The Maven wrapper is included.

```bash
./mvnw spring-boot:run
./mvnw test
```

On Windows, use `mvnw.cmd` in place of `./mvnw`.
The API runs on **http://localhost:8080** by default. Set `server.port` in
`src/main/resources/application.properties` to change it.

H2 uses a file-backed database at `jdbc:h2:file:./data/campus-equipment-lending`.
The database is created on first run and survives restarts when the app is
started from the same directory. Hibernate updates the schema on startup
(`ddl-auto=update`). The `data/` directory is ignored by Git.
To reset the database, stop the app and delete its local data file.
The integration test uses a separate in-memory H2 database.

## Data model

- **LendingDeskProfile:** `id` (generated), `name`, `email` (unique), `description`, `tags`
- **EquipmentItem:** `id` (generated), `title`, `description`, `tags`, `owner`

`owner` is a JPA `@ManyToOne` to `LendingDeskProfile`, stored through the non-null
`owner_id` foreign key. One profile can own many listings. The service returns
404 when the requested owner does not exist. Tags are stored as element collections.

Repository methods added to the inherited `save`, `findById` and `findAll`:

| Repository | Method | Query |
|---|---|---|
| `LendingDeskProfileRepository` | `findByEmailIgnoreCase` | Derived query |
| `LendingDeskProfileRepository` | `findDistinctByTag` | `select distinct e from LendingDeskProfile e join e.tags t where lower(t) = lower(:tag)` |
| `EquipmentItemRepository` | `findDistinctByTag` | `select distinct e from EquipmentItem e join e.tags t where lower(t) = lower(:tag)` |
| `EquipmentItemRepository` | `findByOwner_Id` | Derived from `owner.id` |

Tag search matches the whole tag, ignores case and returns each record once.

## Endpoints

| HTTP | Path | Method |
|---|---|---|
| POST | `/api/profiles` | `create` |
| GET | `/api/profiles` | `findAll` |
| GET | `/api/profiles/{id}` | `findById` |
| PUT | `/api/profiles/{id}` | `replace` |
| PATCH | `/api/profiles/{id}` | `patch` |
| GET | `/api/profiles/search?tag=` | `searchByTag` |
| POST | `/api/listings` | `create` |
| GET | `/api/listings` | `findAll` |
| GET | `/api/listings/{id}` | `findById` |
| PUT | `/api/listings/{id}` | `replace` |
| PATCH | `/api/listings/{id}` | `patch` |
| GET | `/api/listings/search?tag=` | `searchByTag` |
| GET | `/api/listings/by-owner/{ownerId}` | `findByOwnerId` |

Status codes

- **201** for creation.
- **200** for reads and updates. Lists and searches with no matches return `[]`.
- **400** for invalid input or a missing or blank search tag.
- **404** for a missing record or owner.
- **409** for a duplicate contact email.

Missing records and conflicting emails use Spring's `ResponseStatusException`.

### Examples from the lab brief

Use the IDs returned by the create requests in subsequent calls. The examples
assume the first generated ID is 1.

```bash
curl -X POST http://localhost:8080/api/profiles -H "Content-Type: application/json" \
  -d '{"name":"Media Lab Lending Desk","email":"media-desk@example.test","description":"Camera and audio equipment","tags":["media"]}'

curl -X POST http://localhost:8080/api/listings -H "Content-Type: application/json" \
  -d '{"title":"Camera CAM-014","description":"Mirrorless camera kit with battery and bag","tags":["camera"],"ownerId":1}'

curl "http://localhost:8080/api/profiles/search?tag=media"
curl "http://localhost:8080/api/listings/search?tag=camera"
curl http://localhost:8080/api/listings/by-owner/1

curl -X PUT http://localhost:8080/api/profiles/1 -H "Content-Type: application/json" \
  -d '{"name":"Media Lab Lending Desk","email":"media-desk@example.test","description":"Camera and audio equipment (updated)","tags":["media"]}'
curl -X PATCH http://localhost:8080/api/listings/1 -H "Content-Type: application/json" \
  -d '{"description":"Updated listing"}'
```

## DTO decisions

The DTOs live in `edu.sst.campusequipmentlending.dto`. Create, replace and response DTOs are Java
records. Patch DTOs use setters to reject explicit JSON nulls. Controllers
accept request DTOs and return response DTOs. Services map the entities.

| DTO | Fields | Validation |
|---|---|---|
| `LendingDeskProfileCreateRequest` | `name`, `email`, `description`, `tags` | Required; valid email, nonblank text and nonempty tags |
| `LendingDeskProfileReplaceRequest` | Same | Full editable state required |
| `LendingDeskProfilePatchRequest` | Same | Supplied fields validated after merging |
| `LendingDeskProfileResponse` | `id` and the fields above | Generated ID |
| `EquipmentItemCreateRequest` | `title`, `description`, `tags`, `ownerId` | Required; positive owner ID |
| `EquipmentItemReplaceRequest` | Same | Full editable state required |
| `EquipmentItemPatchRequest` | Same | Supplied fields validated after merging |
| `EquipmentItemResponse` | `id` and the fields above | Owner exposed as `ownerId` |

- Tags must be nonblank and the tag set must contain at least one value.
- Request DTOs omit `id`. The URL supplies the ID for updates.
- **PUT** replaces the full editable state.
- **PATCH** preserves omitted fields. Explicit `null` returns 400. An empty
  patch leaves the record unchanged.
- Email is trimmed and stored in lowercase.

## Verification results

`./mvnw test` runs the API integration test with MockMvc and an in-memory
database. The test passed on 22 December 2026. Maven packaging also passed.

| Check | Result |
|---|---|
| Create, list and retrieve both resources | 201 / 200, DTO fields returned |
| Mixed-case tag search | Matching record returned once |
| Search without a match | `[]` |
| PUT and PATCH | Replacement succeeds; patch preserves other fields |
| Explicit null and invalid input | 400 |
| Duplicate email | 409 |
| Missing record or unknown owner | 404 |
| Existing owner lookup | 200, matching listings |
| File-backed H2 restart | Profile, listing and owner lookup retained |

The restart check used the packaged application with a temporary file-backed
H2 database.

## Postman collection

`postman/campus-equipment-lending.postman_collection.json` contains 15 requests with status assertions.
Import it into Postman and run the collection in order against a fresh database.
The `baseUrl` variable defaults to `http://localhost:8080`. Create requests
save the returned IDs as collection variables. Repeating the profile creation
with the same email returns 409.

The request examples are also available in [requests.http](requests.http).
