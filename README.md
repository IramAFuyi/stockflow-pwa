
# StockFlow

**Offline-capable IT Inventory & Asset Management System**

[![Version](https://img.shields.io/badge/version-1.0.0-blue)](https://github.com/IramAFuyi/stockflow-pwa/tree/v1.0.0)
![Java](https://img.shields.io/badge/Java-25-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-green)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue)
![Tests](https://img.shields.io/badge/tests-46%20passed-brightgreen)
[![StockFlow CI](https://github.com/IramAFuyi/stockflow-pwa/actions/workflows/ci.yml/badge.svg?branch=main)](https://github.com/IramAFuyi/stockflow-pwa/actions/workflows/ci.yml)

[Español](README.es.md) | [Live Demo](https://stockflow-pwa-production.up.railway.app/) | [Roadmap](docs/ROADMAP.md)

## Overview

StockFlow is a Progressive Web Application designed to manage IT equipment, consumables, and inventory operations.

It combines server-side rendering, interactive client-side components, persistent offline storage, resilient synchronization, and role-based access control.

The project is evolving toward an enterprise-oriented IT Asset Management system with individual asset tracking, customer installations, location management, QR identification, and historical traceability.

## Current Features

- Inventory dashboard and product catalog.
- Stock entries and withdrawals.
- Minimum stock alerts.
- Movement history and user accountability.
- Administrator and operator roles.
- Installable Progressive Web Application.
- Offline operation through IndexedDB.
- Account-specific local storage.
- FIFO synchronization and conflict management.
- UUID-based idempotency.
- Optional geolocation.
- Web Push notifications.
- Concurrent stock update protection.

## Technology Stack

| Layer | Technologies |
|---|---|
| Backend | Java 25, Spring Boot, Maven |
| Frontend | Thymeleaf, HTML, CSS, JavaScript |
| Database | PostgreSQL, Spring Data JPA, Hibernate |
| Security | Spring Security, BCrypt, CSRF, CSP |
| PWA | Service Worker, IndexedDB, Cache Storage |
| Testing | JUnit, Mockito, MockMvc |
| Infrastructure | Docker Compose, Railway |
| Version Control | Git, GitHub |

## Architecture

```mermaid
flowchart TD
    U[Browser / Installed PWA]
    U --> S[Service Worker]
    S --> C[Cache Storage]
    U --> I[IndexedDB]
    U --> B[Spring Boot]
    B --> A[Spring Security]
    A --> T[Thymeleaf SSR]
    A --> R[REST Controllers]
    R --> L[Service Layer]
    L --> P[Repository Layer]
    P --> D[(PostgreSQL)]
    I -->|Pending operations| R
    L --> W[Web Push Service]
    W --> S
```

## Getting Started

### Requirements

- Java Development Kit 25
- Git
- Docker Desktop
- Docker Compose

### Local Installation

Clone the repository:

```bash
git clone https://github.com/IramAFuyi/stockflow-pwa.git
cd stockflow-pwa
```

Create a local environment configuration:

```powershell
Copy-Item .env.example .env
```

Configure database credentials, initial user passwords, and optional VAPID keys.

Start PostgreSQL:

```bash
docker compose up -d
```

Run the application on Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

On Linux or macOS:

```bash
./mvnw spring-boot:run
```

Open:

http://localhost:8091/

## Automated Testing

The current baseline includes 46 automated unit and web-layer tests covering inventory operations, authentication, authorization, account binding, and push notification services.

Latest verified execution: December 8, 2026.

| Result | Count |
|---|---:|
| Tests executed | 46 |
| Passed | 46 |
| Failures | 0 |
| Errors | 0 |

Database integration and end-to-end testing are planned improvements.

## Security

StockFlow implements:

- BCrypt password hashing.
- Session-based authentication.
- Role-based authorization.
- CSRF protection.
- Content Security Policy.
- Server-side input validation.
- Account-bound offline synchronization.
- Secure session cookie configuration.

Offline storage is not encrypted and local session context does not replace server-side authentication.

Never commit environment credentials or private VAPID keys.

## Roadmap

The following features are planned:

- Continuous integration with GitHub Actions.
- Database migrations with Flyway.
- Integration testing with Testcontainers.
- REST API documentation.
- Customer and location management.
- Individual asset tracking.
- Serial number identification.
- Asset movement timelines.
- QR code generation and scanning.
- Asset installation and return workflows.
- User administration.
- Analytics and exportable reports.
- Incremental offline synchronization.

See the complete [development roadmap](docs/ROADMAP.md).

## Documentation

- [Architecture](docs/ARCHITECTURE.md)
- [Database](docs/DATABASE.md)
- [Testing](docs/TESTING.md)
- [Security](docs/SECURITY.md)
- [Deployment](docs/DEPLOYMENT.md)
- [Architecture Decisions](docs/adr/)
- [Changelog](CHANGELOG.md)

## Author

**Iram Alvarez**

Software Engineering | Full-Stack Development

[GitHub Profile](https://github.com/IramAFuyi)

## Project Status

Version 1.0.0 is the established functional baseline.

Further development focuses on production readiness, maintainability, scalability, and enterprise asset management.
