# 🎬 OnePeace — Movie Ticket Booking System

A full-stack movie booking platform: pick a movie, a showtime, and your seats, then get a printable ticket. Built with **Java 17, Spring Boot 3, MySQL**, and a responsive **JavaScript** frontend.

**▶ Live demo:** https://codebytamil.github.io/BookMyCinema/
**▶ Live API:** https://bookmycinema-tpc6.onrender.com/api/movies

> The backend runs on Render's free tier. The first load can take 30–60 seconds.

---

## Screenshots

| Movies | Seat selection |
|---|---|
| ![Movies](docs/screenshots/home.png) | ![Seats](docs/screenshots/seat-map.png) |

| Ticket | My bookings |
|---|---|
| ![Ticket](docs/screenshots/ticket.png) | ![Bookings](docs/screenshots/bookings.png) |

---

## Highlights

- **No double-booking:** seat rows are locked with `@Lock(PESSIMISTIC_WRITE)` inside a `@Transactional` method, so two users can't book the same seat at the same moment.
- **Per-showtime seats:** the same seat can be sold for different showtimes.
- **Cancellation with rules:** seats are released on cancel. Double cancel and cancelling after the show has started are blocked.
- **Automatic showtimes:** the next 3 days of shows are created daily at midnight (India time) and on each server start. Duplicates are skipped.
- **Consistent error responses:** a `@RestControllerAdvice` returns the same JSON shape for 400, 404, 405, 409, and 500 errors.
- **Logging:** booking requests, confirmations, and conflicts are logged with SLF4J.
- **Security basics:** passwords are hashed with BCrypt and never returned in API responses.
- **Tested:** JUnit 5 and Mockito unit tests cover pricing, double-booking, unknown users, and empty seat lists.
- **Deployed:** Docker on Render, with MySQL hosted on TiDB Cloud.

---

## Features

- Browse movies and filter by date
- Live seat map per showtime, with up to 10 seats per booking
- Booking summary with seats, count, and total
- Printable ticket with booking ID
- My bookings page with cancellation

## Tech stack

| Layer | Technology |
|---|---|
| Backend | Java 17, Spring Boot 3, Spring Data JPA, Spring Security |
| Database | MySQL (TiDB Cloud) |
| Testing | JUnit 5, Mockito |
| Deployment | Docker, Render, GitHub Pages |
| Frontend | HTML, CSS, vanilla JavaScript |

## Architecture

```
Browser (index.html)
      │  REST / JSON
      ▼
Controller  →  Service  →  Repository  →  MySQL
(HTTP)        (business    (Spring Data     (users, movies, theatres,
               rules)       JPA)             screens, seats, shows,
                                             bookings, booking_seats)
```

## API

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/movies` | List movies |
| GET | `/api/shows` | List showtimes |
| GET | `/api/shows/{id}/booked-seats` | Sold seats for one showtime |
| POST | `/api/shows/generate?days=3` | Create upcoming showtimes (skips duplicates) |
| POST | `/api/bookings` | Book seats |
| GET | `/api/bookings/user/{userId}` | A user's booking history |
| PUT | `/api/bookings/{id}/cancel` | Cancel a booking |
| GET | `/api/health` | Server health check |

## Run it locally

1. Create a MySQL database named `bookmycinema`.
2. Set the environment variables `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER`, `DB_PASSWORD` (or edit `application.properties`).
3. Run `BookMyCinemaApplication.java` from your IDE.
4. Run the tests with `./mvnw test`.
5. Open `index.html` in a browser.

## Author

**Tamilarasan Appadurai**: Java Backend Developer
GitHub: [@Codebytamil](https://github.com/Codebytamil)