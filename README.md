Email Authentication API

A Spring Boot REST API for user authentication with email verification and JWT based security.

Features :

1) User registration with email verification
2) Login with JWT token generation
3) Email verification system
4) Password reset functionality
5) Secure password encryption
6) SQLite database integration

Technologies :

- Spring Boot 
- Spring Security
- JWT (JSON Web Tokens)
- SQLite Database
- JavaMail for email sending
- Maven

API Endpoints

 Authentication
 "POST /api/auth/signup" - Register new user
 "POST /api/auth/login" - User login
 "POST /api/auth/verify-email" - Verify email with token
 "POST /api/auth/resend-verification" - Resend verification email
 "POST /api/auth/reset-password" - Request password reset
 "POST /api/auth/reset-password/confirm" - Confirm password reset

## Setup

Configure email settings in application.properties:
spring.mail.username=youremail@gmail.com
spring.mail.password=your app password

Run the application:
The API will be available at http://localhost:8080

Configuration
Update src/main/resources/application.properties with your:

Email credentials
JWT secret key
Database settings (if needed)
