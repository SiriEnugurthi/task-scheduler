#  Enterprise Distributed Job Scheduler
> A high-performance, resilient, and distributed task scheduling system built with **Spring Boot**, **RabbitMQ**, and **PostgreSQL**.

![Java](https://img.shields.io/badge/Java-17-orange.svg) 
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-green.svg) 
![RabbitMQ](https://img.shields.io/badge/RabbitMQ-3.12-orange.svg) 
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue.svg) 
![Docker](https://img.shields.io/badge/Docker-Compatible-blue.svg)

##  Overview
This project is an **Enterprise-Grade Distributed System** designed to handle background job processing at scale. Unlike simple in-memory schedulers, this system completely decouples the **Producer** (API) from the **Consumer** (Worker) using a reliable message broker (RabbitMQ). This allows the system to:
*   Handle spikes in traffic without crashing (Backpressure).
*   Process jobs in parallel across multiple worker nodes (Scalability).
*   Guarantee job execution even if the server restarts (Persistence).
*   Recover gracefully from failures (Resilience).

---

##  Architecture
The system follows a microservices-ready architecture:

1.  **Clients**: Submit jobs via REST API or the Real-Time WebSocket Dashboard.
2.  **API Layer (Producer)**: Validates requests, saves metadata to PostgreSQL (`QUEUED`), and pushes tasks to RabbitMQ.
3.  **Message Broker (RabbitMQ)**: Routes messages to the correct queue based on Priority (`High`, `Medium`, `Low`).
4.  **Worker Layer (Consumer)**: Listens to queues, executes the job logic, updates status to PostgreSQL (`RUNNING` -> `COMPLETED`), and broadcasts real-time events.
5.  **Database (PostgreSQL)**: Serves as the persistent source of truth for job history and state.

---

##  Key Features (The "Secret Sauce")

### 1.  Enterprise Reliability
*   **Idempotency Guard**: Ensures "Exactly-Once" processing. If a client sends the same request twice (same `idempotencyKey`), the system detects the duplicate and returns the existing job without re-running it.
*   **Persistent Storage**: All data is reliable stored in PostgreSQL. Nothing is lost on restart.
*   **Dead Letter Queues (DLQ)**: Jobs that fail repeatedly are not deleted; they are moved to a special "morgue" queue for manual inspection.

### 2.  High-Performance Processing
*   **Priority Queues**: Critical tasks skip the line. Supporting `HIGH`, `MEDIUM`, and `LOW` priority lanes.
*   **Concurrency Tuning**: Configured to process **10+ jobs in parallel** per worker node. Tuned for 1000+ concurrent jobs.
*   **WebSockets (Real-Time)**: The dashboard updates instantly via `STOMP` push events. Zero-latency feedback.

### 3.  Smart Scheduling
*   **Delayed Execution**: Schedule jobs to run in the future (e.g., "Send email in 30 seconds").
*   **Exponential Backoff**: If a job fails, the system waits (2s, 4s, 8s) before retrying, preventing cascading failures.
*   **Zombie Job Killer**: A background monitor automatically detects and fails jobs that hang for >5 minutes (`TimeoutMonitor`).

---

##  Tech Stack & Minutiae

| Component | Technology | Description |
| :--- | :--- | :--- |
| **Language** | Java 17 | Core programming language. |
| **Framework** | Spring Boot 3 | Dependency Injection, Web MVC, AMQP. |
| **Messaging** | RabbitMQ | Advanced Message Queuing Protocol (AMQP) broker. |
| **Database** | PostgreSQL | Relational database for persistent storage. |
| **Real-Time** | WebSocket / STOMP | Full-duplex communication channel for UI updates. |
| **Container** | Docker | Containerization of Database and Broker. |
| **Build Tool** | Maven | Dependency management. |

---

##  Setup & Installation

### Prerequisites
*   **Java 17+** Installed (`java -version`).
*   **Docker Desktop** Installed & Running (`docker -v`).

### Step 1: Start Infrastructure
Use Docker Compose to spin up Postgres and RabbitMQ immediately.
```bash
docker-compose up -d
```
*Wait 30s for the containers to initialize.*

### Step 2: Run the Application
We have a custom script that handles environment setup.
```powershell
.\run.ps1
```
The app will start on `PORT 8080`.

---

##  Detailed Testing Instructions
*How to verify everything works accurately.*

### 1. Open the Dashboard
Go to **[http://localhost:8080](http://localhost:8080)**.
*   You will see the **Real-Time Feed** and **Live Stats**.
*   The "Connection" status should be healthy.

### 2. Test Real-Time Updates (WebSocket)
1.  In the **Email Notification** box, enter `test@example.com`.
2.  Click **Send**.
3.  **Watch the Table**: You will see a row appear instantly with status `QUEUED`.
4.  **Watch the Update**: Without refreshing, it will flip to `RUNNING` (Yellow) -> `COMPLETED` (Green).
*   *Verification*: If the row updates without you pressing F5, WebSockets are working.

### 3. Test Priority Queues
1.  Submit an **Image Upload** (Simulated). This is a `DEFAULT` (Low) priority task.
2.  Immediately submit a **Page Indexer** task. This is `HIGH` priority.
3.  **Observation**: The High priority task should often finish *before* the earlier Low priority task if the system is under load.

### 4. Test Idempotency (The "Duplicate" Guard)
1.  Enter an email `unique@test.com`.
2.  In the **Idempotency Key** field, enter `key-123`.
3.  Click **Send**. Job ID #X is created.
4.  **Click Send AGAIN** (same key `key-123`).
5.  **Observation**: You will **NOT** see a new row. The backend detected the duplicate key and returned the *original* Job ID #X. This proves safety.

### 5. Test Delayed Jobs
1.  Enter an email `future@test.com`.
2.  In the **Delay (s)** field, enter `15`.
3.  Click **Send**.
4.  **Observation**: The job is accepted, but it will **NOT** appear in the `QUEUED` state or the worker logs for exactly 15 seconds. Then, it will suddenly appear and process.

### 6. Test Timeout (Zombie Killer)
*Advanced Test*:
1.  The system is configured to kill jobs running > 5 minutes.
2.  *To test this quickly, you would typically modify `TimeoutMonitor.java` to 10 seconds, but assuming default config:*
3.  If a job stuck in `RUNNING` forever (simulated infinite loop), after 5 minutes, the `TimeoutMonitor` will force-update it to `FAILED` with status `TIMEOUT`.

### 7. Test Scalability
1.  Open 3 browser tabs.
2.  Spam the "Send" button in all tabs.
3.  The system will ingest all of them. RabbitMQ will buffer them. The Consumers will process them 5-at-a-time (as per config).
4.  Check **Metrics API**: Go to `http://localhost:8080/api/metrics` to see the raw counters flying up.

---

##  Project Structure
```
src/
├── main/
│   ├── java/com/example/taskscheduler/
│   │   ├── config/          # RabbitMQ & WebSocket Config
│   │   ├── controller/      # REST APIs (Job, Metrics)
│   │   ├── dto/             # Data Transfer Objects
│   │   ├── model/           # JPA Entities (Job.java)
│   │   ├── processor/       # Job Logic (Email, Image, etc.)
│   │   ├── repository/      # DB Access (JobRepository)
│   │   ├── service/         # Business Logic (JobService)
│   │   └── worker/          # RabbitMQ Consumer (JobWorker)
│   └── resources/
│       ├── static/          # Frontend (index.html, JS, CSS)
│       └── application.properties
├── docker-compose.yml       # Infra Definition
└── pom.xml                  # Dependencies
```
