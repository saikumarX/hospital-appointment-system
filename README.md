# 🏥 CareConnect: Hospital Appointment Booking System

A **microservices** project where patients register, log in, see doctors and book 30-minute appointment slots.
An admin manages doctors and sees every appointment.

Built with **Spring Boot, Spring Cloud (Eureka, Gateway, OpenFeign, LoadBalancer), JWT, MySQL, React, Zipkin, Spring Boot Admin and Docker**.

---

## 1. Architecture

```
                      React Frontend (localhost:3000)
                                 │   /api/...  (Vite proxy)
                                 ▼
                     ┌───────────────────────┐
                     │   API Gateway :8080    │  ← JWT check, role rules, CORS
                     └───────────┬───────────┘
            ┌────────────────────┼─────────────────────┐
            ▼                    ▼                     ▼
   auth-service :8083   doctor-service :8081   appointment-service :8082
   (register / login)   (doctors)              (book / cancel)
            │                    │                     │
            ▼                    ▼                     │  OpenFeign
      hospital_auth_db    hospital_doctor_db           └──────────► doctor-service
                                               hospital_appointment_db

   Supporting:  Eureka :8761  ·  Admin Server :1111  ·  Zipkin :9411  ·  MySQL :3306
```

```mermaid
flowchart LR
    UI[React :3000] --> GW[API Gateway :8080]
    GW --> AUTH[auth-service :8083]
    GW --> DOC[doctor-service :8081]
    GW --> APP[appointment-service :8082]
    APP -- OpenFeign --> DOC
    AUTH --> DB1[(hospital_auth_db)]
    DOC --> DB2[(hospital_doctor_db)]
    APP --> DB3[(hospital_appointment_db)]
    EUR[Eureka :8761] -.registry.- GW & AUTH & DOC & APP
```

**Each service has its own database** (database-per-service pattern).

---

## 2. Tech stack

| Area | Technologies |
|---|---|
| Backend | Java 17+, Spring Boot 3.5, REST APIs, Spring Data JPA (Hibernate), Bean Validation, Maven |
| Database | MySQL 8 (one database per service) |
| Security | JWT (jjwt), BCrypt password hashing, Gateway web filter, roles ADMIN / PATIENT |
| Microservices | Eureka Server, Spring Cloud Gateway, OpenFeign, Spring Cloud LoadBalancer |
| Monitoring | Spring Boot Actuator, Spring Boot Admin, Zipkin + Micrometer Tracing |
| Frontend | React 18, React Router, Vite, HTML, CSS |
| Tools | Docker Compose, Git, GitHub, Postman, STS |

---

## 3. Projects and ports

| Project | Port | Job |
|---|---|---|
| `service-registry` | 8761 | Eureka Server: phonebook of all services |
| `admin-server` | 1111 | Spring Boot Admin dashboard |
| `api-gateway` | 8080 | Single entry point: routing + JWT filter + CORS |
| `auth-service` | 8083 | Register, login, create JWT |
| `doctor-service` | 8081 | Add / list / delete doctors |
| `appointment-service` | 8082 | Book, list, cancel appointments (calls doctor-service with OpenFeign) |
| `frontend` | 3000 | React UI |
| Zipkin | 9411 | Request tracing UI |
| MySQL | 3306 | Databases |

---

## 4. How to run (step by step)

### Step 0: what you need
- **JDK 17 or higher** (21 is fine)
- **STS / Eclipse** (or IntelliJ)
- **MySQL 8** (local install **or** Docker)
- **Node.js 18+** (for the React app)

### Step 1: start MySQL and Zipkin
**With Docker** (easiest):
```bash
docker compose up -d
```
This starts MySQL (user `root`, password `root`) and Zipkin.

**Without Docker:** use your own MySQL and run Zipkin with `java -jar zipkin.jar`.
If your MySQL password is not `root`, change `password:` in the `application.yml` of
`auth-service`, `doctor-service` and `appointment-service`
(or set the environment variables `DB_USERNAME` and `DB_PASSWORD`).

> The databases are created automatically (`createDatabaseIfNotExist=true`), and the tables are created by Hibernate (`ddl-auto: update`).

### Step 2: import into STS
`File` → `Import` → `Maven` → `Existing Maven Projects` → **Browse** to this folder → select all 6 projects → `Finish`.
Wait until Maven finishes downloading (bottom-right progress bar).

### Step 3: run the backend **in this order**
Right-click each project → `Run As` → `Spring Boot App`:

1. `service-registry` → open http://localhost:8761
2. `admin-server` → open http://localhost:1111
3. `auth-service`
4. `doctor-service`
5. `appointment-service`
6. `api-gateway`

Wait about 30 seconds and refresh Eureka: you should see **API-GATEWAY, AUTH-SERVICE, DOCTOR-SERVICE, APPOINTMENT-SERVICE** as `UP`.

### Step 4: run the frontend
```bash
cd frontend
npm install
npm run dev
```
Open **http://localhost:3000**

### Step 5: log in
| Role | Email | Password |
|---|---|---|
| Admin (created automatically) | `admin@hospital.com` | `admin123` |
| Patient | Register a new account on the Register page | |

---

## 5. APIs (all through the gateway: `http://localhost:8080`)

| Method | URL | Who | What it does |
|---|---|---|---|
| POST | `/auth/register` | Public | Register a patient, returns a JWT |
| POST | `/auth/login` | Public | Login, returns a JWT |
| GET | `/doctors` | Logged in | List doctors |
| GET | `/doctors/{id}` | Logged in | One doctor |
| POST | `/doctors` | **ADMIN** | Add a doctor |
| DELETE | `/doctors/{id}` | **ADMIN** | Delete a doctor |
| GET | `/appointments/available-slots?doctorId=1&date=2026-12-20` | Logged in | Free slots |
| POST | `/appointments` | Logged in | Book |
| GET | `/appointments/my` | Logged in | My appointments |
| GET | `/appointments` | **ADMIN** | All appointments |
| PUT | `/appointments/{id}/cancel` | Owner or ADMIN | Cancel |

Every request except `/auth/**` needs the header: `Authorization: Bearer <token>`

### Postman test flow
1. **POST** `http://localhost:8080/auth/login`
   ```json
   { "email": "admin@hospital.com", "password": "admin123" }
   ```
   Copy the `token` from the response.
2. **GET** `http://localhost:8080/doctors` with header `Authorization: Bearer <token>`
3. Register a patient with **POST** `/auth/register`
   ```json
   { "name": "Saikumar", "email": "sai@test.com", "password": "secret123" }
   ```
4. Book with the patient's token, **POST** `/appointments`
   ```json
   { "doctorId": 1, "appointmentDate": "2026-12-20", "timeSlot": "10:30" }
   ```
5. Send the **same request again** → `409 Conflict: This slot is already booked` ✅ (double booking blocked)

---

## 6. Business rules

1. Only registered users can use the app; `/auth/**` is the only public path.
2. Only **ADMIN** can add/delete doctors and see all appointments (checked in the **gateway**).
3. You can only book with a doctor who **exists** (appointment-service asks doctor-service through **OpenFeign**).
4. **No double booking**: the same doctor + date + time slot cannot be booked twice.
5. You cannot book a date in the **past**.
6. A patient can cancel **only their own** booking; the slot becomes free again.

---

## 7. How security works (JWT)

1. User logs in → `auth-service` checks the password with **BCrypt** → creates a **JWT** with `userId`, `name`, `role`.
2. Frontend stores the token and sends `Authorization: Bearer <token>` on every request.
3. **API Gateway `JwtAuthFilter`** (a global web filter):
   - lets `/auth/**` through
   - checks the token's signature and expiry
   - checks role rules (ADMIN-only APIs)
   - removes any fake `X-User-*` headers from the client, then adds the real
     `X-User-Id`, `X-User-Name`, `X-User-Role` headers for the services
4. Services trust these headers, so they never parse the token themselves.

---

## 8. Monitoring

| Tool | URL | What you see |
|---|---|---|
| Eureka | http://localhost:8761 | Which services are running |
| Spring Boot Admin | http://localhost:1111 | Health, memory, logs of each service |
| Zipkin | http://localhost:9411 | Path of each request, e.g. gateway → appointment-service → doctor-service |
| Actuator | http://localhost:8081/actuator/health | Health of one service |

---

## 9. Project structure (one service)

```
appointment-service
└── src/main/java/com/hospital/appointment
    ├── AppointmentServiceApplication.java   (@EnableFeignClients)
    ├── client/DoctorClient.java             (@FeignClient)
    ├── controller/AppointmentController.java
    ├── service/AppointmentService.java      (business rules)
    ├── repository/AppointmentRepository.java
    ├── entity/Appointment.java
    ├── dto/AppointmentRequest.java, DoctorDto.java
    └── exception/GlobalExceptionHandler.java
```

---

## 10. Common errors

| Error | Fix |
|---|---|
| `Communications link failure` / `Access denied for user 'root'` | MySQL is not running, or the password in `application.yml` is wrong |
| Service not visible in Eureka | Start `service-registry` first, wait 30 seconds, refresh |
| `503 Service Unavailable` through the gateway | That service is not running / not registered in Eureka yet |
| Gateway fails to start with an MVC / WebFlux error | Do not add `spring-boot-starter-web` to `api-gateway` |
| `401 Please login first` | Missing `Authorization: Bearer <token>` header |
| `403 Only ADMIN can do this` | Log in as `admin@hospital.com` |
| No traces in Zipkin | Start Zipkin, call some APIs, then click **Run Query** |
| Port already in use | Another app uses that port. Stop it, or change `server.port` |

---

## 11. Future improvements

- **Resilience4j circuit breaker** on the OpenFeign call (fallback when doctor-service is down)
- **Config Server** to move all `application.yml` settings into a Git repo
- **Kafka** to send an "appointment booked" notification (email/SMS service)
- Database **unique constraint** / locking to fully stop two users booking the same slot at the same millisecond
- **Dockerfiles** for every service + run everything with one `docker compose up`
- Store the JWT in an **HttpOnly cookie** instead of localStorage
- Unit tests with **JUnit + Mockito**

---

## 12. How to explain this project in an interview (1 minute)

> "I built a Hospital Appointment Booking System using microservices. It has three business services:
> **auth-service** for register and login with **JWT** and **BCrypt**, **doctor-service** to manage doctors,
> and **appointment-service** to book and cancel appointments. Each service has its **own MySQL database**.
>
> All requests go through **Spring Cloud Gateway**, where I wrote a **global JWT filter** that validates the token,
> checks roles like ADMIN and PATIENT, and passes the user details to the services as headers.
> Services register in **Eureka**, and appointment-service calls doctor-service using **OpenFeign** with client-side **load balancing**.
>
> The main business rule is **no double booking**: the same doctor, date and time slot cannot be booked twice, so the API returns **409 Conflict**.
> I monitored the services with **Spring Boot Admin** and traced requests with **Zipkin**, and the frontend is built in **React**."
