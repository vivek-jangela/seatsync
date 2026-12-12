# 🎟️ SeatSync: Live Movie Ticket Booking System

A BookMyShow-style booking system where **two users can never book the same seat**, and every seat change shows up **live** on everyone's screen.

![Seat map](docs/screenshots/02-seat-map.png)

## ✨ Features
- JWT login and signup, roles (`USER` / `ADMIN`)
- Movies and shows, with a seat map per show
- **5-minute seat lock** with a live countdown, **Pay now** and **Release**
- **Live seat updates** for all users via WebSocket (no refresh needed)
- Booking confirmation and **cancel booking** (seats become available instantly)
- My Bookings page
- Admin panel to add movies and shows (seats are created automatically)

## 🧠 The interesting part: concurrency
| Problem | Solution |
|---|---|
| Two users click the same seat at the same moment | **Optimistic locking** (`@Version` on `ShowSeat`). One request wins, the other gets `409 Conflict` |
| User locks seats and leaves | Lock has an expiry. A **scheduled job** (every 30s) frees expired locks, and reads treat expired locks as available (lazy expiry) |
| Broadcast before DB commit could show wrong data | `@TransactionalEventListener(AFTER_COMMIT)`: WebSocket messages go out only after the transaction commits |
| Cancelling someone else's booking by guessing the id | Ownership check returns **404** (not 403), so ids can't be probed (IDOR protection) |
| Fake admin in the browser | Role is checked on the **server** from the signed JWT. The frontend check is only for UI |

## 🏗️ Architecture
```
 React (Vite)  ──REST + JWT──►  Spring Boot  ──JPA──►  MySQL
      ▲                              │
      └────── WebSocket (STOMP) ◄────┘   /topic/shows/{id}/seats
```
Layers: `Controller → Service → Repository`, DTOs for responses, a global exception handler.

## 📁 Project structure
```
seatsync/
├── backend/    Spring Boot API (Java 21)
├── frontend/   React + Vite UI
└── docs/       screenshots
```

## 🛠️ Tech stack
**Backend:** Java 21, Spring Boot, Spring Security, JWT (JJWT), JPA/Hibernate, MySQL, WebSocket (STOMP), Lombok, Maven
**Frontend:** React, Vite, React Router, @stomp/stompjs

## 🔌 API overview
| Method | Endpoint | Access |
|---|---|---|
| POST | `/api/auth/signup`, `/api/auth/login` | Public |
| GET | `/api/movies`, `/api/movies/{id}/shows` | Public |
| GET | `/api/shows/{id}` | Logged in |
| GET | `/api/shows/{id}/seats` | Logged in |
| POST | `/api/shows/{id}/seats/lock` | Logged in |
| POST | `/api/shows/{id}/seats/release` | Logged in |
| POST | `/api/bookings` | Logged in |
| GET | `/api/bookings/my` | Logged in |
| POST | `/api/bookings/{id}/cancel` | Owner only |
| POST | `/api/movies`, `/api/shows` | Admin only |

## 📸 Screenshots
| Movies | Locked with timer |
|---|---|
| ![](docs/screenshots/01-movies.png) | ![](docs/screenshots/03-locked-timer.png) |

| My bookings | Admin panel |
|---|---|
| ![](docs/screenshots/05-my-bookings.png) | ![](docs/screenshots/06-admin.png) |

## 🚀 Run locally
**Needs:** Java 21, MySQL 8, Node 20+

1. Create the database and user:
```sql
CREATE DATABASE seatsync;
CREATE USER 'seatsync'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL ON seatsync.* TO 'seatsync'@'localhost';
```
2. Start the backend (secrets come from environment variables, never from code):
```bash
cd backend
export DB_PASSWORD=your_password
export JWT_SECRET=$(openssl rand -hex 32)
./mvnw spring-boot:run
```
3. Start the frontend (new terminal):
```bash
cd frontend
npm install && npm run dev
```
Open http://localhost:5173

## 👤 Author
Vivek Jangela