# Business Trip Management System

**نظام إدارة الانتدابات**

A Java 21 and Spring Boot REST API that helps administrators track who is away, how many travel days each employee has
left, and which months have overtime records. A separate React frontend provides an Arabic right-to-left interface.

Live application · https://intidabat.rayandev.com (sign-in required)

username: admin

password: admin

### Motivation
A friend of mine needed a better way to manage business trips, track employees’ annual travel allowances, and monitor monthly overtime availability.

I built Intidabat to centralize these operations, reduce manual work, and accommodate evolving business requirements.

## Features

## Features

- **Employee records** — Search employees, review trip history, and deactivate employees while preserving past assignments.
- **Trip management** — Schedule domestic and international trips, assign participants, and record actual departure and return dates.
- **Annual allowance tracking** — Calculate consumed and remaining travel days per employee, including trips spanning multiple calendar years.
- **Conflict prevention** — Reject trip start requests with `409 Conflict` if any participant is already on an ongoing trip.
- **Overtime management** — Configure annual quotas, allocate monthly seats, register multiple months at once, and prevent duplicate registrations and quota overruns.
- **Leave management** — Record domestic and international leaves, detect overlapping leaves, and flag potential overtime conflicts.
- **Employee availability** — View employees currently on leave, upcoming absences, and other employees on leave during a selected period.
- **Dashboard and reports** — View annual statistics, generate Arabic PDF reports for employees, trips, and overtime, and export allowance balances to Excel.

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

### AWS architecture

![AWS_Architecture](aws_arch.png)

### Design decisions

- Amplify hosts the React frontend separately so UI changes can ship independently of the Spring Boot API.
- ECS Fargate runs the API without requiring server management. Route 53 and an Application Load Balancer
  provide a stable HTTPS endpoint as tasks change.
- The task uses a public IP for outbound access to avoid NAT gateway costs. Its security group accepts traffic
  on port 8080 only from the load balancer.
- Amazon RDS manages PostgreSQL. ECS injects database credentials and JWT keys from Secrets Manager at startup
  to keep them out of the Docker image.

