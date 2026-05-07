# Distributed Job Scheduling and Task Processing System

## Objective of the Project
This project aims to develop a Distributed Job Scheduling and Task Processing System that can handle background tasks efficiently. In many modern applications, operations such as sending emails, generating reports, processing files, or performing data analysis are performed in the background. If these tasks are executed directly within the main application, they can slow down the system and affect user experience.

The objective of this project is to design a system where tasks are submitted through an
API and placed into a message queue. Worker services then process these tasks
asynchronously. This approach improves system performance, reliability, and scalability.
The project also demonstrates key distributed system concepts such as asynchronous
processing, load distribution, fault tolerance, and event-driven architecture.

## Deliverables
* REST API for job submission and job status tracking
* Implementation of message queue using RabbitMQ
* Worker service to process tasks asynchronously
* Database integration using PostgreSQL to store job details
* System architecture design and implementation
* Testing and demonstration of job execution workflow

## Tech Stack
* Spring Boot (REST API, Worker nodes)
* RabbitMQ (Message Broker)
* PostgreSQL (Database)
* Docker (Local infrastructure)

## How to Run
1. Start infrastructure services (PostgreSQL, RabbitMQ):
   ```bash
   docker-compose up -d
   ```
2. Build and run the Spring Boot application. The application exposes the API and also acts as a worker consuming the queue.
   Requests to `POST /api/jobs` will queue tasks and they will be executed asynchronously by the worker listener.

## Endpoints
* **Submit Job**: `POST /api/jobs`
  Body:
  ```json
  {
      "taskType": "SEND_EMAIL",
      "payload": "user@example.com"
  }
  ```
* **Track Job Status**: `GET /api/jobs/{id}`
