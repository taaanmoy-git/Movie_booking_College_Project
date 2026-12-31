# Simple Movie Ticket Booking System (Java Spring Boot + MySQL + HTML + CSS + Java Script + Bootstrap)

5 movies, 20 seats each. Users register, log in, pick free seats, book and cancel tickets.
Admin can view all bookings.

## Requirements
- Java 17, Maven, MySQL running on localhost:3306

## Run
1. Open `src/main/resources/application.properties` 
2. MySQL username and password is root.
2. Run: `mvn spring-boot:run`
3. Open http://localhost:8080
4. Admin login: admin@movie.com / admin (created automatically).
5. User1 login: tanmoy@movie.com / tanmoy (created automatically).
6. Register a new account for a normal user.

## REST APIs
| Method | URL | Purpose                                      |
|---|---|----------------------------------------------|
| POST | /api/register | Register user                                |
| POST | /api/login | Login                                        |
| GET | /api/movies | List 5 movies                                |
| GET | /api/movies/{id}| Get movie details by movieId                 |
| GET | /api/movies/{id}/seats | 20 seats with booked/free status             |
| POST | /api/bookings | Book seats `{userId, movieId, seatNos:[..]}` |
| GET | /api/bookings/user/{userId} | My bookings                                  |
| DELETE | /api/bookings/{id}?userId= | Cancel booking                               |
| GET | /api/admin/bookings?adminId= | All bookings (admin)                         |
