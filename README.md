# Business Trip Management System

**نظام إدارة الانتدابات**

A Java 21 and Spring Boot REST API that helps administrators track who is away, how many travel days each employee has
left, and which months have overtime records. A separate React frontend provides an Arabic right-to-left interface.

## Features

- **Employee records** — Search employees, review trip history, and deactivate employees while preserving past
  assignments.
- **Trip management** — Schedule domestic and international trips, assign participants, and record actual departure and
  return dates.
- **Conflict prevention** — If any participant is already on a trip in progress, the API rejects the entire start
  request with `409 Conflict`.
- **Overtime** — Register several months at once and prevent duplicate entries for the same employee and month.
- **Dashboard and reports** — View annual statistics, download Arabic PDF reports for employees, trips, and overtime,
  and export allowance balances to Excel.

### Annual allowance

Each employee has a **60-day allowance per calendar year**, shared across domestic and international trips. Only
completed trips count. The calculation includes both travel dates and weekends.

## Tech Stack

| Layer                 | Technologies                                      |
|-----------------------|---------------------------------------------------|
| Backend               | Java 21, Spring Boot, Spring MVC, Maven           |
| Persistence           | PostgreSQL 17, Spring Data JPA, Hibernate, Flyway |
| Security              | Spring Security, RSA-signed JWTs, BCrypt          |
| Mapping and utilities | MapStruct, Lombok                                 |
| Reporting             | OpenPDF, Amiri fonts, Apache POI                  |
| Frontend              | React with Arabic RTL support (separate client)   |
| Containers and CI     | Docker, Docker Compose, GitHub Actions            |

## Architecture

![Architecture](architecture.png)

Spring Security validates the administrator’s JWT before protected requests reach the application. Flyway applies schema
migrations at startup. The API generates reports in memory and returns the resulting files to the client.

## CI and deployment

[GitHub Actions](.github/workflows/ci.yml) compiles pull requests targeting `dev`. Each push to `dev` builds
a [multi-stage Docker image](Dockerfile) tagged with the commit SHA.

**Cloud deployment planning is in progress.** AWS is under evaluation for a demo using synthetic data. The workflow does
not yet publish images or deploy the application.
