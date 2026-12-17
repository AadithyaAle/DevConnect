# DevConnect – Lab 01 (Complete the DevConnect API)

**Group:** A (starter: github.com/ayushsharmasst/DevConnect-2)
**Student:** Aadithya (AadithyaAle)

## Setup

1. PostgreSQL 17 running on `localhost:5433`, with a database named `devconnecta`.
2. Set these environment variables. They are not stored in the repo:
   - `DB_URL=jdbc:postgresql://localhost:5433/devconnecta`
   - `DB_USERNAME=<your user>`
   - `DB_PASSWORD=<your password>`
3. Run `./mvnw spring-boot:run`. Hibernate creates the tables on startup.
4. Skills have no create endpoint. Insert them directly:
   ```sql
   INSERT INTO skills (name, category) VALUES ('Java','Backend'), ('Spring Boot','Backend');
   ```
5. Project memberships have no create endpoint. Insert them directly into `project_members` (see Checks).

## Endpoints

Base path `/api/v1`.

### Developers
| Method | Path | Success | Other statuses |
|---|---|---|---|
| POST | `/developers` | 201 | 409 email or phone exists, 400 validation, 404 unknown skill ID |
| GET | `/developers` | 200 | 404 when empty |
| GET | `/developers/{id}` | 200 | 404 unknown ID |
| GET | `/developers/search?skill=` | 200 | 404 no match (case-insensitive) |
| PUT | `/developers/{id}` | 200 | 404 unknown ID, 409 email or phone used by another developer, 400 validation |
| PATCH | `/developers/{id}` | 200 | 404 unknown ID or skill, 409 duplicate email or phone |

### Projects
| Method | Path | Success | Other statuses |
|---|---|---|---|
| POST | `/projects` | 201 | 409 same title for same owner, 404 unknown owner or skill, 400 validation |
| GET | `/projects` | 200 | 404 when empty |
| GET | `/projects/{id}` | 200 | 404 unknown ID |
| GET | `/projects/search?skill=` | 200 | 404 no match |
| GET | `/projects/developers/{id}` | 200 | 404 unknown developer, or no projects |
| PUT | `/projects/{id}` | 200 | 404 unknown project, owner, or skill; 409 duplicate title |
| PATCH | `/projects/{id}` | 200 | 404 unknown project, owner, or skill; 409 duplicate title |

## Request and response fields

**Create developer** (`POST`, `PUT`): `name`, `email`, `phoneNumber`, `bio`, `githubUrl`, `linkedInUrl`, `yearsOfExperience`, `skillIds` (list of IDs, optional).

**Patch developer** (`PATCH`): the same fields, all optional.

**Developer response:** `id`, `name`, `email`, `bio`, `yearsOfExperience`, `githubUrl`, `linkedinUrl`, `skills` (sorted names), `activeProjectCount`, `createdAt`, `updatedAt`.

**Create project** (`POST`, `PUT`): `projectTitle`, `description`, `githubUrl`, `ownerId`, `skillIds`.

**Patch project** (`PATCH`): the same fields, all optional.

**Project response:** `id`, `projectTitle`, `description`, `githubUrl`, `ownerId`, `skills` (sorted names), `createdAt`.

## Decisions

- Related records are sent as IDs (`skillIds`, `ownerId`), never names.
- Unknown IDs return 404.
- A duplicate developer email or phone returns 409.
- A duplicate project is one with the same title under the same owner. Returns 409.
- PATCH: an omitted field or an explicit `null` leaves the field unchanged. `skillIds: []` clears all skills.
- PUT replaces the full resource. A missing `skillIds` clears skills.
- Projects-by-developer returns projects where the developer is a member, via `project_members`. Projects owned by the developer are not included unless the owner is also a member.
- Empty lists return 404, following the starter's convention.
- `linkedInUrl` is the request field. The response uses `linkedinUrl`.

## Checks performed (Postman)

- Create developer; duplicate email and phone (409); validation (400)
- Get by ID; unknown ID (404); list; search with matching and non-matching skills
- PUT with own email (200) and another developer's email (409)
- PATCH one field; explicit `null`; `skillIds: []`; unknown skill (404); duplicate email (409)
- Create, duplicate, and unknown owner for projects
- Get by ID, search, PUT (skills replaced), PATCH (untouched fields preserved), clearing skills
- Projects by developer: 404 before membership, 200 after
- Restart: data persisted

## Incomplete or out of scope

- No endpoint creates skills or project memberships; these are inserted with SQL.
- Bean Validation runs on request DTOs, but there is no global exception handler, so error bodies use Spring's default format.
- Authentication, pagination, and global exception handling are not implemented, as the lab allows.