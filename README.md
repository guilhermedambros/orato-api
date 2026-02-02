# Orato API

REST API built with Spring Boot for the Orato system - an AI-powered conversation practice platform.

## 📋 Prerequisites

- **Docker** and **Docker Compose** (required)
- Java 25 (JDK) - for development
- Maven 3.6+ (or use the included mvnw wrapper)
- OpenAI API Key

## 🚀 Running the Project Locally

> **Important:** This application requires Docker to run. The Spring Boot Docker Compose support automatically manages containerized dependencies.

### 1. Clone the repository

```bash
git clone <repository-url>
cd orato/orato-api
```

### 2. Install Docker

Make sure Docker Desktop is installed and running:
- **Windows/Mac:** [Download Docker Desktop](https://www.docker.com/products/docker-desktop)
- **Linux:** Install Docker Engine and Docker Compose

Verify installation:
```bash
docker --version
docker-compose --version
```

### 3. Configure environment variables

The application requires an OpenAI API key. Set the environment variable:

**Windows (PowerShell):**
```powershell
$env:OPENAI_API_KEY="your-openai-key-here"
```

**Linux/Mac:**
```bash
export OPENAI_API_KEY="your-openai-key-here"
```

**Optional environment variables:**
- `MAIL_USERNAME` - Email for sending notifications
- `MAIL_PASSWORD` - Email password

### 4. Run the project

The application uses Spring Boot Docker Compose support, which automatically starts required containers.

**Using Maven Wrapper (recommended):**

Windows:
```powershell
.\mvnw.cmd spring-boot:run
```

Linux/Mac:
```bash
./mvnw spring-boot:run
```

**Using installed Maven:**
```bash
mvn spring-boot:run
```

Docker Compose will automatically start any required containers defined in `compose.yaml` before the application starts.

### 5. Access the application

- **API Base URL:** http://localhost:8080
- **H2 Console (database):** http://localhost:8080/h2-console
  - JDBC URL: `jdbc:h2:mem:oratodb`
  - Username: `sa`
  - Password: (leave blank)
- **API Documentation (OpenAPI/Swagger):** http://localhost:8080/swagger-ui.html

## 📦 Building the Project

To generate the JAR file:

```bash
.\mvnw.cmd clean package
```

The JAR file will be generated at `target/orato-0.0.2.jar`

## 🧪 Running Tests

```bash
.\mvnw.cmd test
```

## 🛠️ Technologies Used

- **Spring Boot 3.5.9** - Main framework
- **Spring Security** - Authentication and authorization
- **Spring Data JPA** - Data persistence
- **Spring AI** - OpenAI integration
- **Spring Boot Docker Compose** - Container orchestration
- **H2 Database** - In-memory database (development)
- **JWT (JJWT)** - Authentication tokens
- **Lombok** - Boilerplate reduction
- **OpenAPI/Swagger** - API documentation

## 📚 Project Structure

```
src/main/java/com/gd/api/orato/
├── api/              # REST Controllers
├── config/           # Application configuration
├── core/             # Utilities and exceptions
├── domain/           # Entities and business logic
└── infrastructure/   # Infrastructure implementations (AI, Security)
```

## 🔐 Authentication

The API uses JWT for authentication. Available endpoints:

- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login and obtain JWT token
- `POST /api/auth/refresh` - Refresh JWT token

For protected endpoints, include the header:
```
Authorization: Bearer {your-jwt-token}
```

## 📝 Main Endpoints

- `GET /api/conversations` - List user conversations
- `POST /api/conversations` - Create new conversation
- `POST /api/conversations/{id}/messages` - Send message in a conversation
- `GET /api/users/me` - Get authenticated user data

## ⚙️ Configuration

Application settings are in `src/main/resources/application.properties`:

- Default chat model: `gpt-4o-mini`
- Transcription model: `whisper-1`
- Speech model: `tts-1`
- Max file size: 20MB
- JWT token expiration: 24 hours
- Refresh token expiration: 7 days

## 🐛 Troubleshooting

**Error: "OPENAI_API_KEY not configured"**
- Make sure you have set the `OPENAI_API_KEY` environment variable

**Port 8080 already in use:**
- Add `server.port=8081` in `application.properties` to use another port

**Docker not running:**
- Ensure Docker Desktop is running
- Check Docker status: `docker ps`

**Java compilation error:**
- Verify you're using Java 25: `java -version`

## 🐳 Docker Information

This application uses Spring Boot's Docker Compose support to automatically manage containerized dependencies. The `compose.yaml` file defines any required services (databases, message queues, etc.) that will be automatically started when you run the application.
