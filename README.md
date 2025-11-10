# 💳 Payment Gateway Microservice 

A Spring Boot microservice simulating a simple **Payment Gateway** with:

* Tenant-based isolation
* Idempotent transaction creation
* Asynchronous payment completion

---

## 🏗️ Project Overview

This service simulates payment initiation and completion for dealers in a multi-tenant system.

Each tenant has its own scoped access, enforced via the `X-Tenant-Id` header.
A transaction moves automatically from `PENDING` → `SUCCESS` after ~5 seconds.

---

## ⚙️ Tech Stack

* **Java 17**
* **Spring Boot 3.2**
* **Spring Data JPA**
* **MySQL**
* **Lombok**
* **Maven**

---

## 🗄️ Database

**Schema:** `paymentdb`

**Entity:** `payment_transaction`

| Field      | Type      | Description                |
| ---------- | --------- | -------------------------- |
| id         | UUID      | Primary key                |
| tenant_id  | String    | Tenant identifier          |
| dealer_id  | UUID      | Dealer reference           |
| amount     | Decimal   | Payment amount             |
| method     | Enum      | {UPI, CARD, NET_BANKING}   |
| status     | Enum      | {PENDING, SUCCESS, FAILED} |
| request_id | String    | Idempotency key            |
| created_at | Timestamp | Creation time              |
| updated_at | Timestamp | Last update time           |

---

## 🚀 How to Run

### 1️⃣ Configure MySQL

Create a database:

```sql
CREATE DATABASE paymentdb;
```

### 2️⃣ Update credentials in `application.properties`

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/paymentdb
spring.datasource.username=root
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
server.port=8081
```

### 3️⃣ Run the app

```bash
mvn spring-boot:run
```

---

## 🔐 Security & Tenancy

All endpoints require:

```
X-Tenant-Id: <tenant-name>
```

Missing tenant → `400 Bad Request`
Cross-tenant access → `403 Forbidden`

---

## 📬 API Endpoints

### ▶️ 1. Initiate Payment

`POST /api/payment/initiate`

#### Headers:

```
X-Tenant-Id: tenant1
Idempotency-Key: unique-key-123
Content-Type: application/json
```

#### Body:

```json
{
  "dealerId": "c3e1f1a8-1234-5678-9101-abcdef123456",
  "amount": 1500.75,
  "method": "CARD"
}
```

#### Response:

```json
{
  "id": "b2341fa2-31ae-4a12-bb92-cfe7459a12d1",
  "tenantId": "tenant1",
  "status": "PENDING"
}
```

> 🌀 If you replay with the same **Idempotency-Key**,
> the same transaction will be returned (no duplicates created).

---

### 📊 2. Get Payment Status

`GET /api/payment/{id}`

#### Headers:

```
X-Tenant-Id: tenant1
```

#### Response:

```json
{
  "id": "b2341fa2-31ae-4a12-bb92-cfe7459a12d1",
  "tenantId": "tenant1",
  "dealerId": "c3e1f1a8-1234-5678-9101-abcdef123456",
  "amount": 1500.75,
  "method": "CARD",
  "status": "SUCCESS"
}
```

---

## ⏳ Async Simulation

Each initiated payment starts as `PENDING`.
Within 5 seconds, it auto-updates to `SUCCESS` using an in-memory scheduler.

---

## ✅ Acceptance Checks

| Scenario                   | Expected Result                |
| -------------------------- | ------------------------------ |
| Missing `X-Tenant-Id`      | `400 Bad Request`              |
| Cross-tenant access        | `403 Forbidden`                |
| Repeated `Idempotency-Key` | Returns original transaction   |
| Status auto-update         | `PENDING` → `SUCCESS` after 5s |

---

## 🧪 Example Postman Collection

* `POST /api/payment/initiate` → create payment
* Wait 5 seconds
* `GET /api/payment/{id}` → check `SUCCESS`

---

## 🧰 Author

**Mohamed Anter**
Microservices Developer | Java & Spring Boot Enthusiast 🚀
