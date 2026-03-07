# EmailAuth - Spring Boot Authentication API

EmailAuth is a secure RESTful API backend built with Spring Boot that handles complete user authentication — from registration and email verification to JWT-based login and password reset workflows.

---

## 🚀 Features

* **User Registration:** Register new users with email and password
* **Email Verification:** Account activation via tokenized email link
* **JWT Authentication:** Stateless, token-based login with JSON Web Tokens
* **Password Reset:** Request and confirm password reset via email
* **Secure Password Storage:** Passwords encrypted using BCrypt
* **Resend Verification:** Re-trigger verification emails for unverified accounts
* **SQLite Integration:** Lightweight, file-based database — no external DB setup needed

---

## 🛠️ Tech Stack

* Java
* Spring Boot
* Spring Security — Authentication and authorization framework
* JWT (JSON Web Tokens) — Stateless token-based auth
* SQLite — Embedded database
* JavaMail (Jakarta Mail) — Email sending via SMTP
* Maven — Dependency management
* Lombok — Reduce boilerplate code

---

## 📂 Project Structure

```
src/
└── main/
    ├── java/
    │   └── com/example/emailauth/
    │       ├── controller/        # REST controllers (AuthController)
    │       ├── service/           # Business logic (UserService, EmailService, JwtService)
    │       ├── model/             # Entities (User, VerificationToken)
    │       ├── repository/        # JPA Repositories
    │       ├── config/            # Security & JWT configuration
    │       └── dto/               # Request/Response DTOs
    └── resources/
        └── application.properties
```

---

## ⚙️ Setup & Configuration

### 1. Clone the Repository

```bash
git clone https://github.com/ZahiqIbrahim/Email_Authentication_SpringBoot_Application.git
cd Email_Authentication_SpringBoot_Application
```

### 2. Configure Application Properties

Update `src/main/resources/application.properties` with your credentials:

```properties
# Email Configuration (Gmail)
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=youremail@gmail.com
spring.mail.password=your_app_password
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true

# JWT Configuration
jwt.secret=your_jwt_secret_key

# SQLite Database
spring.datasource.url=jdbc:sqlite:emailauth.db
spring.jpa.database-platform=org.hibernate.community.dialect.SQLiteDialect
```

> **Note:** Use a [Gmail App Password](https://support.google.com/accounts/answer/185833), not your regular Gmail password. 2-Step Verification must be enabled on your Google account.

### 3. Run the Application

```bash
./mvnw spring-boot:run
```

The API will be available at `http://localhost:8080`

---

## 📖 API Endpoints

**Base URL:** `http://localhost:8080/api/auth`

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| `POST` | `/signup` | Register a new user | ❌ |
| `POST` | `/login` | Login and receive JWT token | ❌ |
| `POST` | `/verify-email` | Verify email using token | ❌ |
| `POST` | `/resend-verification` | Resend verification email | ❌ |
| `POST` | `/reset-password` | Request password reset email | ❌ |
| `POST` | `/reset-password/confirm` | Confirm and set new password | ❌ |

---

## 📬 Examples

### Register a New User

```bash
POST /api/auth/signup
Content-Type: application/json
```

```json
{
  "username": "johndoe",
  "email": "johndoe@example.com",
  "password": "SecurePass@123"
}
```

**Response:**
```json
{
  "message": "Registration successful. Please check your email to verify your account."
}
```

---

### Verify Email

```bash
POST /api/auth/verify-email
Content-Type: application/json
```

```json
{
  "token": "your-verification-token-from-email"
}
```

---

### Login

```bash
POST /api/auth/login
Content-Type: application/json
```

```json
{
  "email": "johndoe@example.com",
  "password": "SecurePass@123"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer"
}
```

---

### Request Password Reset

```bash
POST /api/auth/reset-password
Content-Type: application/json
```

```json
{
  "email": "johndoe@example.com"
}
```

---

### Confirm Password Reset

```bash
POST /api/auth/reset-password/confirm
Content-Type: application/json
```

```json
{
  "token": "your-reset-token-from-email",
  "newPassword": "NewSecurePass@456"
}
```

---

### Resend Verification Email

```bash
POST /api/auth/resend-verification
Content-Type: application/json
```

```json
{
  "email": "johndoe@example.com"
}
```

---

## 🔐 Authentication Flow

```
1. User registers  →  Account created (unverified)
2. Verification email sent  →  User clicks link / submits token
3. Account verified  →  User can now log in
4. Login successful  →  JWT token returned
5. Protected routes  →  Include token in Authorization header
```

For protected routes, include the token in the request header:

```
Authorization: Bearer <your-jwt-token>
```

---

## 📌 TODO

* Add role-based access control (USER / ADMIN)
* Add token refresh endpoint
* Add rate limiting to prevent brute-force attacks
* Migrate to PostgreSQL for production deployments
* Add Swagger / OpenAPI documentation
