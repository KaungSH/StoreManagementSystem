# OJT Mini Mart

A full-stack mini-mart management application built as a **Spring Security and JSON Web Token (JWT) presentation project**.

This project was developed by **Kaung Satt Hein** and **Nyi Nyi Lin Thant** as a two-person team for a presentation that had to be completed within **one week**. The project demonstrates how authentication, authorization, and JWT-based security can be applied to a practical store-management system.

---

## Project Team

| Name | Role |
|---|---|
| **Kaung Satt Hein** | Developer & Presenter |
| **Nyi Nyi Lin Thant** | Developer & Presentation Partner |

*Team roles are listed collectively because the supplied project files do not specify an individual division of work.*

## Project Overview

OJT Mini Mart is a web-based store and employee management system. It combines a React/TypeScript frontend with a Java Spring Boot backend. Its central security feature is stateless authentication using signed JWTs, integrated into Spring Security through a custom request filter.

The application also provides a practical setting for demonstrating role-based access control. Different user roles have different permissions for employee administration, store operations, attendance, salary records, and reporting.

## Main Features

### Authentication and account security

- User registration with profile-image upload.
- Email verification using one-time passwords (OTPs).
- Login and logout endpoints.
- JWT creation and validation.
- JWT stored in an **HttpOnly cookie** named `accessToken`.
- A current-user endpoint for retrieving the authenticated account.
- Password-reset flow using email OTP verification and a reset token.
- Passwords encoded with BCrypt before storage.
- Stateless Spring Security configuration.

### Role-based authorization

The application defines the following roles:

| Role | General access |
|---|---|
| `OWNER` | Full administrative access to employee management, salary records, stores, monthly reports, and reports. |
| `MANAGER` | Access to manager-authorized employee activation and operational features. |
| `STAFF` | Access to staff-level operational features such as attendance and item operations. |
| `PENDING` | Account awaiting email verification and/or activation; does not receive normal active-role access. |
| `FIRED` | Employment status for an account that has been deactivated after being fired. |

Access is enforced on the backend using Spring Security request authorization and method-level annotations such as `@PreAuthorize`. Frontend route guards also control which pages are presented to a user, but backend authorization remains the security boundary.

### Employee management

- Registration verification and account activation workflow.
- Pending employee activation by authorized users.
- Employee role and default-pay management.
- Fire and rehire actions.
- Separate retrieval of fired employees.
- Self-service profile viewing and editing, including profile-image upload.

### Store operations

- Store creation, listing, updating, and deletion.
- Item creation, listing, updating, and deactivation.
- Item stock restocking and sales operations.
- Attendance check-in and check-out.
- Attendance record listing and owner-managed record maintenance.

### Salary and reporting

- Salary record creation, listing, editing, and deletion.
- Monthly report management.
- Attendance, salary, and monthly report data.
- PDF report generation using JasperReports.

### User experience

- React-based single-page application.
- Protected routes and role-restricted pages.
- Employee, store, item, attendance, salary, and report screens.
- Profile and account-status screens.
- Toast notifications for user feedback.

---

## Technology Stack

### Backend

- **Java 17**
- **Spring Boot 4.2.1**
- Spring Security
- Spring Data JPA / Hibernate
- Spring Web MVC
- Spring Validation
- **JJWT 0.13.0**
- MySQL Connector/J
- BCrypt password encoder
- Spring Mail
- Springdoc OpenAPI / Swagger UI
- JasperReports 7.0.8
- Maven
- Lombok

### Frontend

- **React 19**
- **TypeScript**
- **Vite 8**
- React Router
- Axios
- Bootstrap 5
- Bootstrap Icons
- Lucide React
- React Hook Form
- Zod
- React Toastify
- Oxlint

### Database

- MySQL
- Database configured in the backend as `jwtstoredb`.
- Spring Data JPA manages persistence and the project currently configures Hibernate with `ddl-auto=update`.

---

## How JWT Authentication Works in This Project

The backend implements the following authentication flow:

1. **Registration:** A user submits registration details. The backend encodes the password with BCrypt, stores the account, and requests an email verification OTP.
2. **Email verification:** The user submits the OTP. The backend checks the OTP challenge and marks the email as verified.
3. **Login:** The login endpoint authenticates the submitted email and password through Spring Security's `AuthenticationManager`.
4. **Token generation:** After successful authentication, `JwtService` creates a signed JWT. The email address is used as the token subject, and the token includes its issue and expiration times.
5. **Cookie delivery:** The backend returns the JWT in an HttpOnly cookie named `accessToken`.
6. **Request authentication:** On later requests, `JwtAuthFilter` reads the cookie, extracts the subject, loads the corresponding `UserDetails`, validates the token, and places an authenticated principal in the Spring Security context.
7. **Authorization:** Spring Security checks the user's granted authorities and endpoint/method restrictions before allowing protected operations.
8. **Logout:** The logout endpoint expires the `accessToken` cookie.

The configured token lifetime is **604,800,000 milliseconds (7 days)**.

### Security components worth exploring

| File | Responsibility |
|---|---|
| `config/SecurityConfig.java` | Configures the security filter chain, stateless sessions, public routes, role restrictions, CORS, and BCrypt. |
| `filter/JwtAuthFilter.java` | Reads the JWT cookie and authenticates requests. |
| `services/JwtService.java` | Generates, parses, and validates signed JWTs. |
| `services/UsersInfoService.java` | Implements `UserDetailsService` and account-related authentication support. |
| `models/UserInfoDetails.java` | Adapts the application user entity to Spring Security's `UserDetails`. |
| `services/OtpService.java` | Generates and verifies OTP challenges and password-reset tokens. |
| `controllers/AuthController.java` | Exposes registration, login, logout, verification, password-reset, and current-user endpoints. |

---

## Project Structure

```text
OJT Mini Mart/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/store/
│   │   │   │   ├── common/
│   │   │   │   ├── config/
│   │   │   │   ├── controllers/
│   │   │   │   ├── entities/
│   │   │   │   ├── exceptions/
│   │   │   │   ├── filter/
│   │   │   │   ├── mappers/
│   │   │   │   ├── models/
│   │   │   │   ├── repositories/
│   │   │   │   ├── response/
│   │   │   │   ├── services/
│   │   │   │   ├── utils/
│   │   │   │   └── StoreApplication.java
│   │   │   └── resources/
│   │   │       ├── db/
│   │   │       ├── reports/
│   │   │       └── application.properties
│   │   └── test/
│   ├── pom.xml
│   └── mvnw
│
├── frontend/
│   ├── src/
│   │   ├── components/
│   │   ├── context/
│   │   ├── pages/
│   │   ├── routes/
│   │   ├── services/
│   │   ├── types/
│   │   ├── App.tsx
│   │   └── main.tsx
│   ├── package.json
│   └── vite.config.ts
│
└── README.md
```

---

## Getting Started

### Prerequisites

Install the following before running the project:

- Java 17
- Maven (or use the included Maven wrapper)
- Node.js and npm
- MySQL Server

An email account with SMTP access is also needed for registration verification and password-reset emails.

### 1. Clone the repository

```bash
git clone <your-repository-url>
cd <repository-folder>
```

### 2. Create the MySQL database

Create the database used by the backend:

```sql
CREATE DATABASE jwtstoredb;
```

### 3. Configure backend environment variables

The backend reads sensitive values from environment variables. Configure these before starting Spring Boot:

| Variable | Purpose |
|---|---|
| `JWT_SECRET` | Base64-encoded signing key used by JJWT. Use a sufficiently strong key compatible with the configured HMAC algorithm. |
| `OTP_HMAC_SECRET` | Secret used to HMAC-hash OTP values; the application requires at least 32 bytes. |
| `MAIL_USERNAME` | SMTP email account username/address. |
| `MAIL_PASSWORD` | SMTP credential or app password. |

The current `application.properties` uses MySQL at `localhost:3306`, database `jwtstoredb`, and username `root`. Update the datasource username and password for your own local MySQL setup. **Do not commit real database credentials, JWT secrets, OTP secrets, or email credentials.**

Example environment setup (replace the example values with your own secure values):

```bash
export JWT_SECRET="<base64-encoded-strong-signing-key>"
export OTP_HMAC_SECRET="<at-least-32-character-random-secret>"
export MAIL_USERNAME="<your-smtp-email>"
export MAIL_PASSWORD="<your-smtp-app-password>"
```

On Windows PowerShell, use `$env:VARIABLE_NAME = "value"` for each variable.

> The project configuration currently sets the JWT cookie's `secure` flag to `false` for local HTTP development. For a production HTTPS deployment, configure secure cookies and review the full cookie, CORS, and CSRF strategy before deployment.

### 4. Run the backend

Open a terminal in the `backend` directory:

```bash
cd backend
```

On macOS/Linux:

```bash
./mvnw spring-boot:run
```

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

The backend uses port **8080** by default unless changed in its configuration.

### 5. Run the frontend

Open another terminal in the `frontend` directory:

```bash
cd frontend
npm install
```

Create a `.env` file in the `frontend` directory if the API is not running at the default address:

```env
VITE_API_BASE_URL=http://localhost:8080
```

Start the Vite development server:

```bash
npm run dev
```

The frontend's Vite development server normally runs at:

```text
http://localhost:5173
```

The backend CORS configuration currently allows that origin and credentials.

### 6. Build the frontend

```bash
npm run build
```

To run the frontend linter:

```bash
npm run lint
```

---

## API Overview

The backend exposes REST endpoints under `/api`.

| Area | Base path | Example capabilities |
|---|---|---|
| Authentication | `/api/auth` | Register, login, logout, current user, email verification, password reset, pending users |
| Users | `/api/users` | Employee list, fired employee list, role/pay changes, fire/rehire, profile |
| Attendance | `/api/attendance-records` | Check-in, check-out, list, update, delete |
| Items | `/api/items` | Create, list by store, update, restock, sell, deactivate |
| Stores | `/api/stores` | List, create, update, delete |
| Salary records | `/api/salary-records` | List, create, update, delete |
| Monthly reports | `/api/monthly-reports` | List, create, update, delete |
| Reports | `/api/reports` | Attendance, salary, and monthly summaries, including PDF exports |

Most endpoints require authentication. The backend applies role restrictions to administrative operations; consult the controller classes for the exact permissions and request/response models.

### API documentation

Springdoc OpenAPI is included in the backend dependencies. When the application is running, the Swagger UI is typically available at:

```text
http://localhost:8080/swagger-ui/index.html
```

The OpenAPI document is typically available at:

```text
http://localhost:8080/v3/api-docs
```

---

## Notes and Limitations

- This repository was prepared for a short, one-week, two-person presentation project focused on Spring Security and JWT. It is an educational full-stack application, not a claim of production readiness.
- The backend currently uses `spring.jpa.hibernate.ddl-auto=update`; review database migration and schema-management practices before production use.
- Configure secrets and database/email credentials outside source control.
- The backend's CORS allowlist currently contains the local Vite origin `http://localhost:5173`; update it for other frontend deployment origins.
- The JWT cookie is configured for local development with `secure(false)`. Production deployment should use HTTPS and secure cookie settings.
- The supplied project configuration does not include a complete deployment guide or production infrastructure configuration.

---

## Learning Focus: Spring Security & JWT

For a presentation focused on the security implementation, a useful walkthrough is:

1. Start with `SecurityConfig.java` to explain how Spring Security is configured.
2. Explain why the application uses `SessionCreationPolicy.STATELESS`.
3. Follow a login request through `AuthController.login()` and `JwtService.generateToken()`.
4. Show how the token is stored in an HttpOnly cookie.
5. Trace a later request through `JwtAuthFilter`.
6. Explain how the authenticated principal is added to `SecurityContextHolder`.
7. Demonstrate role-based restrictions using `@PreAuthorize` and the configured request matchers.
8. Finish with logout, OTP verification, and password-reset flows.

This sequence connects the JWT concepts to the actual code in the project.

---

## Acknowledgements

Developed collaboratively by **Kaung Satt Hein** and **Nyi Nyi Lin Thant** for a Spring Security/JWT presentation project completed within one week.

