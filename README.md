# Airline Registration System (ARMS)

A comprehensive Spring Boot application for managing airline reservations and passenger registrations. This system demonstrates modern backend development practices with secure authentication, RESTful APIs, and database integration.

## 🌟 Key Features

- **User Authentication & Authorization**: JWT-based authentication with role-based access control
- **Flight Management**: Browse and search available flights
- **Booking System**: Reserve seats and manage bookings
- **Admin Dashboard**: Administrative controls for flight and user management
- **Email Notifications**: Automated booking confirmations and updates
- **Responsive Design**: Modern UI with Thymeleaf templates
- **RESTful APIs**: Clean API design following REST principles

## 🛠️ Tech Stack

- **Backend**: Java 17, Spring Boot 3.0.1
- **Database**: MySQL 8.0+ with JPA/Hibernate
- **Security**: Spring Security with JWT authentication
- **Template Engine**: Thymeleaf
- **Build Tool**: Maven
- **ORM**: Spring Data JPA
- **API Documentation**: RESTful endpoints

## 🏗️ Architecture Overview

The application follows a layered architecture pattern:

```
┌─────────────────────────────────────┐
│         Presentation Layer         │
│      (Controllers, REST APIs)     │
├─────────────────────────────────────┤
│         Business Logic Layer       │
│        (Services, DTOs)          │
├─────────────────────────────────────┤
│         Data Access Layer         │
│      (Repositories, Entities)     │
├─────────────────────────────────────┤
│         Database Layer            │
│           (MySQL)                  │
└─────────────────────────────────────┘
```

## 📁 Project Structure

```
src/
├── main/
│   ├── java/com/krish/arms/
│   │   ├── config/          # Configuration classes (JWT, Security)
│   │   ├── controller/      # REST controllers
│   │   ├── dto/            # Data Transfer Objects
│   │   ├── entity/         # JPA entities
│   │   ├── repo/           # Repository interfaces
│   │   ├── security/       # Security configurations
│   │   ├── service/        # Business logic services
│   │   └── user/           # User-related enums and classes
│   └── resources/
│       ├── application.properties  # Main configuration
│       └── templates/      # Thymeleaf templates
└── test/                   # Unit and integration tests
```

## 🚀 Setup Instructions

### Prerequisites

- Java 17 or higher
- Maven 3.6+
- MySQL 8.0+
- Git

### 1. Clone the Repository

```bash
git clone https://github.com/yourusername/airline-registration-system.git
cd airline-registration-system
```

### 2. Database Setup

```sql
-- Create the database
CREATE DATABASE IF NOT EXISTS airline;

-- Create a dedicated user (recommended)
CREATE USER 'arms_user'@'localhost' IDENTIFIED BY 'your_secure_password';
GRANT ALL PRIVILEGES ON airline.* TO 'arms_user'@'localhost';
FLUSH PRIVILEGES;
```

### 3. Environment Configuration

Create a `.env` file in the project root with your configuration:

```env
# Database Configuration
DB_URL=jdbc:mysql://localhost:3306/airline?createDatabaseIfNotExist=true&allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC
DB_USERNAME=your_db_username
DB_PASSWORD=your_secure_password

# JWT Configuration
JWT_SECRET=your-256-bit-secret-key-here-minimum-32-characters-long
JWT_EXPIRATION=86400000

# Security Configuration
SECURITY_USERNAME=admin
SECURITY_PASSWORD=your_admin_password
ADMIN_PASSWORD=your_admin_password
```

### 4. Build and Run

```bash
# Install dependencies
mvn clean install

# Run the application
mvn spring-boot:run
```

The application will start on `http://localhost:8084`

## 🔐 API Endpoints

### Authentication
- `POST /api/v1/auth/registration` - Register new user
- `POST /api/v1/auth/authenticate` - User login
- `POST /api/v1/auth/login` - Alternative login endpoint

### User Operations
- `GET /user/my-flights` - View user's booked flights (requires authentication)
- `GET /user/bookings/**` - Manage bookings (requires authentication)

### Admin Operations
- `GET /admin/**` - Admin dashboard (requires ADMIN role)

## 🔒 Security & Configuration

### JWT Security
- Uses HS256 algorithm for token signing
- Tokens expire after 24 hours (configurable)
- Secure secret key required (minimum 256 bits)

### Database Security
- Uses connection pooling (HikariCP)
- SSL/TLS support available
- Prepared statements prevent SQL injection

### CORS Configuration
- Configured for cross-origin requests
- Supports all standard HTTP methods
- Credentials handling disabled for security

## ⚠️ Important Security Notes

1. **Never commit sensitive credentials** to version control
2. **Use strong, unique passwords** for database and admin accounts
3. **Enable SSL/TLS** in production environments
4. **Regularly rotate JWT secrets** and database passwords
5. **Configure firewall rules** to restrict database access
6. **Use environment variables** for all sensitive configuration

## 🔧 Environment Variables Reference

| Variable | Description | Default | Required |
|----------|-------------|---------|----------|
| `DB_URL` | MySQL connection URL | `jdbc:mysql://localhost:3306/airline` | Yes |
| `DB_USERNAME` | Database username | `root` | Yes |
| `DB_PASSWORD` | Database password | - | Yes |
| `JWT_SECRET` | JWT signing secret | - | Yes |
| `JWT_EXPIRATION` | Token expiry time (ms) | `86400000` | No |
| `SECURITY_USERNAME` | Basic auth username | `admin` | No |
| `SECURITY_PASSWORD` | Basic auth password | - | Yes |
| `ADMIN_PASSWORD` | Admin user password | - | Yes |

## 📝 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 🤝 Contributing

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📞 Support

For support and questions, please open an issue in the GitHub repository.

---

**Disclaimer**: This is an academic/learning project. Users must provide their own credentials and configure the application according to their security requirements. The default configurations are examples only and should not be used in production without proper security hardening.
