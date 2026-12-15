# DevConnect – Lab 01 (Group B)

Spring Boot course, SST Batch 2029, Term 6 – **Group B**
Starter: `github.com/ayushsharmasst/DevConnectGroupB`

The Developer and Project modules are complete end to end: HTTP request → controller → service (DTO ↔ entity mapping) → Spring Data JPA repository → PostgreSQL, and back. DTOs are used at every controller boundary. No controller accepts or returns a JPA entity.

## Tech stack
Java 17 · Spring Boot 4.1.2 · Spring Web MVC · Spring Data JPA (Hibernate) · PostgreSQL · Maven

## Setup

### 1. Database (PostgreSQL)
```sql
CREATE USER devconnect_b WITH PASSWORD 'choose-a-password';
CREATE DATABASE "devconnectB" OWNER devconnect_b;
```
Hibernate creates and updates the tables on startup (`ddl-auto=update`).

### 2. Credentials (not committed)
`application.properties` reads the connection details from environment variables:

| Variable | Default | Required |
|---|---|---|
| `DB_PASSWORD` | none | yes |
| `DB_USERNAME` | `devconnect_b` | no |
| `DB_URL` | `jdbc:postgresql://localhost:5432/devconnectB` | no |

```bash
# macOS / Linux
export DB_PASSWORD=choose-a-password
# Windows PowerShell
$env:DB_PASSWORD="choose-a-password"
```
In IntelliJ, set it under Run → Edit Configurations → Environment variables.

### 3. Run
```bash
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```
The app runs on `http://localhost:8080`. `GET /health` should answer.

### 4. Try the API
Import `postman/DevConnect-Lab01.postman_collection.json` into Postman and run the folders in order (0 → 1 → 2) on an empty database. The IDs in the request bodies assume a fresh DB.

## Project structure
```
controller/   DeveloperController, ProjectController, SkillController, HealthController
dto/          developer/, project/, skill/   (request + response DTOs)
service/      interfaces + Impl/ (business rules, DTO <-> entity mapping, @Transactional)
repository/   DeveloperRepository, ProjectRepository, SkillRepository (JpaRepository)
model/        Developer, Project, Skill, ProjectMember, MemberRole, ProjectStatus (entities)
exception/    ResourceNotFoundException (404), ConflictException (409), BadRequestException (400)
```

## Endpoints

### Developers – `/api/v1/developers`
| Method | Path | Body | Success | Errors |
|---|---|---|---|---|
| POST | `/api/v1/developers` | CreateDeveloperRequestDTO | 201 + DeveloperResponseDTO | 400 invalid body / unknown skill ID, 409 duplicate |
| GET | `/api/v1/developers` | none | 200 + list (`[]` if none) | none |
| GET | `/api/v1/developers/{id}` | none | 200 + DeveloperResponseDTO | 404 |
| PUT | `/api/v1/developers/{id}` | ReplaceDeveloperRequestDTO | 200 + DeveloperResponseDTO | 400, 404, 409 |
| PATCH | `/api/v1/developers/{id}` | PatchDeveloperRequestDTO | 200 + DeveloperResponseDTO | 400, 404, 409 |
| GET | `/api/v1/developers/search?skill={name}` | none | 200 + list (`[]` if no match) | none |

### Projects – `/api/v1/projects`
| Method | Path | Body | Success | Errors |
|---|---|---|---|---|
| POST | `/api/v1/projects` | CreateProjectRequestDTO | 201 + ProjectResponseDTO | 400 invalid body / unknown owner or skill, 409 duplicate title |
| GET | `/api/v1/projects` | none | 200 + list | none |
| GET | `/api/v1/projects/{id}` | none | 200 + ProjectResponseDTO | 404 |
| PUT | `/api/v1/projects/{id}` | ReplaceProjectRequestDTO | 200 + ProjectResponseDTO | 400, 404, 409 |
| PATCH | `/api/v1/projects/{id}` | PatchProjectRequestDTO | 200 + ProjectResponseDTO | 400, 404, 409 |
| GET | `/api/v1/projects/search?skill={name}` | none | 200 + list | none |
| GET | `/api/v1/projects/developer/{developerId}` | none | 200 + list | 404 unknown developer |

### Skills – `/api/v1/skills` (helper)
Developers and projects refer to skills **by ID**, so skills have to exist first.
| Method | Path | Body | Success | Errors |
|---|---|---|---|---|
| POST | `/api/v1/skills` | `{ "name", "category" }` | 201 + `{ id, name, category }` | 400, 409 duplicate name |
| GET | `/api/v1/skills` | none | 200 + list | none |

## Request / response fields

### Developer
| Field | Create (POST) | Full update (PUT) | Partial update (PATCH) | Response |
|---|---|---|---|---|
| `id` | server-generated | from the path | from the path | ✓ |
| `name` | required, 2–100 chars | required | optional | ✓ |
| `email` | required, valid email, unique | required, unique | optional, unique | ✓ |
| `phoneNumber` | required, 10–15 digits (optional leading +), unique | required, unique | optional, unique | ✓ |
| `bio` | required, ≤ 2000 chars | required | optional | ✓ |
| `city` | optional | optional (omitted → cleared) | optional | ✓ |
| `yearsOfExperience` | required, 0–60 | required | optional | ✓ |
| `gitHubUrl` | optional GitHub **username**, unique | optional (omitted → cleared) | optional | `githubUrl` |
| `linkedInUrl` | optional, ≤ 255 chars, unique | optional (omitted → cleared) | optional | `linkedinUrl` |
| `skillIds` | optional list of skill IDs | optional (omitted → no skills) | optional, replaces the list | `skills`: sorted list of names |
| `createdAt` / `updatedAt` | server-controlled | server-controlled | server-controlled | ✓ |

The developer response has no project list, so the JSON can't recurse. A developer's projects come from `GET /api/v1/projects/developer/{id}`.

### Project
| Field | Create (POST) | Full update (PUT) | Partial update (PATCH) | Response |
|---|---|---|---|---|
| `id` | server-generated | from the path | from the path | ✓ |
| `title` | required, 3–150 chars | required | optional | ✓ |
| `description` | required, ≤ 5000 chars | required | optional | ✓ |
| `status` | optional, defaults to `OPEN` | required | optional | ✓ (`OPEN`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED`) |
| `ownerId` | required, existing developer | can't be changed | can't be changed | `owner`: `{ id, name }` |
| `skillIds` | optional | optional (omitted → no skills) | optional, replaces the list | `skills`: sorted list of names |
| members | owner is added automatically with role `OWNER` | unchanged | unchanged | `members`: `[{ developerId, name, role, joinedAt }]` |
| `createdAt` / `updatedAt` | server-controlled | server-controlled | server-controlled | ✓ |

Related records are always represented by IDs or small summary DTOs (`DeveloperSummaryDTO`, `ProjectMemberSummaryDTO`), never as nested entity graphs.

## Update semantics
- **PUT (full update)**: the body is the complete new state. Every required field must be sent. Optional fields that are omitted or `null` are **cleared**. `id`, `createdAt`, the project owner and the members are kept.
- **PATCH (partial update)**: only fields present in the body are changed. Omitted fields stay as they were.
- **Explicit `null` in PATCH** is treated the same as an omitted field, so the value stays unchanged. That means PATCH can't clear a field; use PUT for that.
- `skillIds` in PUT or PATCH replaces the whole list. `[]` removes every skill.

## Business rules
- Developer `email` (case-insensitive), `phoneNumber`, `gitHubUrl` and `linkedInUrl` must be unique. Breaking this on create or update returns **409**. On update, a developer's own current value doesn't count as a duplicate.
- An owner can't have two projects with the same title (case-insensitive) → **409**.
- An unknown `ownerId` or skill ID in a request body → **400**. An unknown ID in the URL → **404**.
- Every list endpoint returns **200** with `[]` when nothing matches.

## Repository queries
- Standard persistence uses `JpaRepository`'s built-in methods: `save`, `saveAndFlush`, `findById`, `findAll`, `existsById`.
- **Derived queries** handle duplicate checks, e.g. `existsByEmailIgnoreCase`, `existsByEmailIgnoreCaseAndDeveloperIdNot` and `existsByOwnerDeveloperIdAndTitleIgnoreCase`.
- **JPQL** with `@Param` binding is used for:
  - developers by skill: `SELECT DISTINCT d FROM Developer d JOIN d.skills s WHERE LOWER(s.name) = LOWER(:skillName)`
  - projects by skill: `SELECT DISTINCT p FROM Project p JOIN p.techStack s WHERE ...`
  - projects by developer (owner **or** member): `SELECT DISTINCT p FROM Project p LEFT JOIN p.members m WHERE p.owner.developerId = :developerId OR m.developer.developerId = :developerId`

  `DISTINCT` stops the same row appearing twice when joining collections.

## Changes made to the starter
- Added the missing repository methods `findDevelopersBySkill` and the duplicate checks. The starter didn't compile without them.
- Added getters and setters to `Project` and a `techStack` many-to-many relation to `Skill` (join table `project_skills`), which the project skill search needs.
- Fixed `Developer.setSkills`, which used to append to the list instead of replacing it, and removed the buggy `addSkills`.
- Filled in the empty phone-number regex in the create DTO.
- Replaced `getReferenceById` with `findById` so a missing ID gives a proper 404.
- Moved the DB password out of `application.properties` into an environment variable.
- Set `spring.jpa.open-in-view=false`: all lazy relations are mapped to DTOs inside `@Transactional` service methods.

## Checks performed
Tested with the included Postman collection (34 requests) against a local PostgreSQL 16 database, starting from an empty DB. Every request returned its expected status.

- **Create and retrieve**: POST developer/project returns 201 with server-generated `id`, `createdAt` and `updatedAt`. GET by ID returns the same record.
- **List**: `GET /api/v1/developers` and `GET /api/v1/projects` return every record.
- **Full update (PUT)**: changed fields are updated. Omitted optional fields (`city`, `gitHubUrl`, `linkedInUrl`) are cleared. `id` and `createdAt` are kept.
- **Partial update (PATCH)**: sending only `city` changed only `city`; name, bio, skills and experience stayed the same. Sending `"bio": null` left bio unchanged. Sending only `status` on a project left its title and skills unchanged.
- **Skill search**: a matching skill returns the right records, case-insensitively (`java` finds `Java`). A non-matching skill (`Rust`) returns `[]`. No record appears twice.
- **Projects by developer**: returns projects the developer owns and projects they're a member of (checked by adding a `CONTRIBUTOR` row), each listed once. An unknown developer returns 404.
- **Unknown IDs**: GET/PUT on developer 999 and GET on project 999 return 404 with a clear message.
- **Conflicts**: duplicate email on create (409), another developer's email on PUT (409), duplicate project title for the same owner (409), duplicate skill name (409).
- **Bad references**: unknown skill ID (400), unknown project owner (400), missing required fields (400).
- **Persistence**: restarted the application; the developers, projects, skills and memberships were all still there and readable.
- **JSON shape**: responses follow the DTOs. No entity fields leak, no recursive relationships (owner and members are `{id, name}` summaries, skills are names).

## Incomplete work
None for the Lab 01 scope. As the lab allows, pagination, authentication and global exception handling are not included. Errors use Spring's default error JSON with the status from each exception's `@ResponseStatus`.
