# 🏠 StayEasy — Simple PG Rental App

> Full-stack PG Rental platform built with **Spring Boot + PostgreSQL + HTML/CSS/JS**.  
> **No Spring Security** — uses a simple in-memory session token (UUID) instead.

---

## 📁 Project Structure

```
stayeasy-simple/
│
├── backend/
│   ├── pom.xml
│   └── src/main/java/com/stayeasy/
│       ├── StayEasyApplication.java
│       ├── entity/
│       │   ├── User.java
│       │   ├── PgListing.java
│       │   └── Booking.java
│       ├── repository/
│       │   ├── UserRepository.java
│       │   ├── PgListingRepository.java
│       │   └── BookingRepository.java
│       ├── service/
│       │   ├── AuthService.java
│       │   ├── PgService.java
│       │   └── BookingService.java
│       ├── controller/
│       │   ├── AuthController.java
│       │   ├── PgController.java
│       │   ├── AdminController.java
│       │   └── BookingController.java
│       ├── dto/
│       │   └── ApiResponse.java
│       └── util/
│           ├── SessionStore.java   ← simple in-memory auth (no Spring Security)
│           └── WebConfig.java      ← CORS + static files + admin seed
│
└── frontend/
    ├── index.html          ← Browse PGs + search
    ├── css/style.css
    ├── js/app.js           ← Auth, Http, Toast, helpers
    └── pages/
        ├── login.html
        ├── register.html
        ├── user.html       ← Customer dashboard
        ├── owner.html      ← Owner dashboard
        └── admin.html      ← Admin dashboard
```

---

## 🔐 How Authentication Works (No Spring Security)

1. User logs in → `AuthService.login()` verifies password with BCrypt
2. Server creates a random UUID token and stores it in `SessionStore` (a `ConcurrentHashMap`)
3. Token is returned to the browser and saved in `localStorage`
4. Every protected API call includes the header: `X-Auth-Token: <token>`
5. Each controller checks `sessionStore.getUser(token)` and verifies the role manually

**That's it — no filters, no SecurityContext, no annotations needed!**

---

## 🚀 Setup & Run

### Step 1 — Create the Database

```bash
psql -U postgres
CREATE DATABASE stayeasy_db;
\c stayeasy_db
\i /path/to/schema.sql
```

### Step 2 — Configure the Backend

Edit `backend/src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/stayeasy_db
spring.datasource.username=postgres
spring.datasource.password=YOUR_PASSWORD
```

### Step 3 — Run the Backend

```bash
cd backend
mvn clean install
mvn spring-boot:run
```

✅ Backend runs on **http://localhost:8080**  
✅ Admin auto-created: `admin@stayeasy.com` / `admin123`

### Step 4 — Open the Frontend

You must serve frontend files via a local HTTP server (not `file://` directly):

**Option A — VS Code Live Server** (easiest):
- Install "Live Server" extension → right-click `index.html` → Open with Live Server

**Option B — Python**:
```bash
cd frontend
python3 -m http.server 3000
# Open: http://localhost:3000
```

**Option C — npx serve**:
```bash
npx serve frontend
```

---

## 👥 Test Accounts

| Role  | Email                  | Password  |
|-------|------------------------|-----------|
| Admin | admin@stayeasy.com     | admin123  |
| Owner | owner@stayeasy.com     | owner123  |
| User  | user@stayeasy.com      | user123   |

---

## 🌐 API Endpoints

### Auth (Public — no token needed)
| Method | URL                  | Body                              |
|--------|----------------------|-----------------------------------|
| POST   | `/api/auth/register` | `{name, email, password, role, phone}` |
| POST   | `/api/auth/login`    | `{email, password}`              |
| POST   | `/api/auth/logout`   | Header: `X-Auth-Token`           |

### PG Listings (Public)
| Method | URL                  | Description               |
|--------|----------------------|---------------------------|
| GET    | `/api/pg/all`        | All approved PGs          |
| GET    | `/api/pg/{id}`       | Single PG details         |
| GET    | `/api/pg/search`     | Search with filters       |

**Search params**: `city`, `minRent`, `maxRent`, `roomType`, `facility`

### PG Listings (Owner — needs `X-Auth-Token`)
| Method | URL              | Description           |
|--------|------------------|-----------------------|
| POST   | `/api/pg/add`    | Add new PG (multipart)|
| PUT    | `/api/pg/{id}`   | Update own PG         |
| DELETE | `/api/pg/{id}`   | Delete own PG         |
| GET    | `/api/pg/my-listings` | My listings + status |

### Admin (needs `X-Auth-Token`)
| Method | URL                          | Description         |
|--------|------------------------------|---------------------|
| GET    | `/api/admin/dashboard`       | Stats               |
| GET    | `/api/admin/pending`         | Pending PGs         |
| PUT    | `/api/admin/approve/{id}`    | Approve PG          |
| PUT    | `/api/admin/reject/{id}`     | Reject PG           |
| GET    | `/api/admin/all-listings`    | All PGs             |
| GET    | `/api/admin/users`           | All customers       |
| GET    | `/api/admin/owners`          | All owners          |
| PUT    | `/api/admin/users/{id}/toggle` | Block/Unblock     |
| DELETE | `/api/admin/users/{id}`      | Delete user         |

### Bookings
| Method | URL                    | Role  | Description      |
|--------|------------------------|-------|------------------|
| POST   | `/api/booking/create`  | USER  | Create booking   |
| GET    | `/api/booking/my-bookings` | USER | My bookings  |
| PUT    | `/api/booking/cancel/{id}` | USER | Cancel        |
| GET    | `/api/booking/all`     | ADMIN | All bookings     |

---

## 🧪 Quick Postman Test

**Login:**
```
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{ "email": "admin@stayeasy.com", "password": "admin123" }
```

Copy the `token` from the response and use it as:
```
X-Auth-Token: <token>
```

**Approve a PG:**
```
PUT http://localhost:8080/api/admin/approve/1
X-Auth-Token: <admin-token>
```

---

## ⚙️ Tech Stack

| Layer     | Technology                        |
|-----------|-----------------------------------|
| Backend   | Java 17, Spring Boot 3.2          |
| Auth      | BCrypt + UUID session (no Spring Security) |
| ORM       | Spring Data JPA + Hibernate       |
| Database  | PostgreSQL                        |
| Frontend  | HTML5, CSS3, Vanilla JavaScript   |
| Build     | Maven                             |

---

## ✅ Features

- Role-based access: USER, OWNER, ADMIN
- PG listing workflow: PENDING → APPROVED / REJECTED
- Image upload (stored locally in `/uploads/`)
- Search PGs by city, rent range, room type, facility
- Admin can approve/reject PGs with remarks
- Admin can block/unblock/delete user accounts
- Booking system for customers
- Toast notifications, loading states, modals
- Responsive UI works on mobile and desktop