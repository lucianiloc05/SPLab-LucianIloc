# 🍎 RedApple - Apple Farm Management

## Introduction

**RedApple** is a web application for organizing and tracking apple farm operations in a hierarchical tree structure:

`Apple Farm → Orchard → Section → Apple Tree → [Harvest, Treatment, Maintenance, Quality Grade, Observation Note]`

It allows users to create, browse, edit, and remove elements at any level of the orchard hierarchy, generate aggregated harvest and care summaries for any subtree, export reports, and see live activity updates across open browser tabs.

---

## How to Run

Start both the PostgreSQL database and the RedApple application with Docker Compose:

```bash
docker compose up --build -d
```

Once running, open the web interface at:

- **Web UI & API:** `http://localhost:8080`

To populate sample orchards for testing, click **Load Sample Farms** in the header.

To stop the containers:

```bash
docker compose down
```

---

## Design Patterns Used

- **Composite** - Models 'entities' under a unified `FarmElement` so operations may be performed uniformly while enforcing valid parent-child rules.
- **Visitor** - Separates tree traversal operations from the domain entities so new reports can be added without modifying model classes.
- **Strategy** - Lets summary reports be dynamically formatted as JSON, plain text, or CSV at runtime.
- **Chain of Responsibility** - Intercepts and logs incoming HTTP requests, status codes, and response times before they reach controllers.
- **Command** - Encapsulates each API action into self-contained command objects (can be used for Async or background pool).
- **Observer (with SSE)** - Broadcasts real-time events (`FarmEventSubject` → `SseObserver`) over Server-Sent Events so connected browser clients automatically stay in sync.
- **Others (standard with Spring Boot Development)** - Dependency Injeciton, Inversion of Control, Singleton, Repository etc.

---

## Technologies Used

- **Backend:** Java, Spring Boot, Spring Web MVC, Spring Data JPA, Lombok
- **Database:** PostgreSQL (H2 in-memory for automated tests)
- **Frontend:** TypeScript, HTML, CSS
- **Build & Deployment:** Maven, Docker, Docker Compose
- **Testing:** JUnit, Spring MockMvc
