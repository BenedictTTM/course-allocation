# Quick Start Guide - Student Course Allocation System

## 🚀 5-Minute Setup

### Prerequisites

- Java 17 installed
- Maven installed

### Steps

1. **Build the project**

   ```bash
   mvn clean install
   ```

2. **Run the application**

   ```bash
   mvn spring-boot:run
   ```

3. **Application is running at**: http://localhost:8080

4. **Access H2 Console** (optional): http://localhost:8080/h2-console
   - JDBC URL: `jdbc:h2:mem:courseallocation`
   - Username: `sa`
   - Password: (leave empty)

## 📝 Try the Sample Data

The application loads sample data automatically. Try these commands:

### View all students

```bash
curl http://localhost:8080/api/students
```

### View all courses

```bash
curl http://localhost:8080/api/courses
```

### Enroll student 5 in course 1

```bash
curl -X POST http://localhost:8080/api/enrollments \
  -H "Content-Type: application/json" \
  -d '{"studentId": 5, "courseId": 1}'
```

### Check student's enrolled courses

```bash
curl http://localhost:8080/api/enrollments/students/1/courses
```

## 🧪 Test the Waitlist Feature

### 1. Create a small-capacity course

```bash
curl -X POST http://localhost:8080/api/courses \
  -H "Content-Type: application/json" \
  -d '{
    "code": "TEST101",
    "title": "Test Course",
    "credits": 3,
    "capacity": 2
  }'
```

### 2. Enroll first student (should be ENROLLED)

```bash
curl -X POST http://localhost:8080/api/enrollments \
  -H "Content-Type: application/json" \
  -d '{"studentId": 1, "courseId": 9}'
```

### 3. Enroll second student (should be ENROLLED)

```bash
curl -X POST http://localhost:8080/api/enrollments \
  -H "Content-Type: application/json" \
  -d '{"studentId": 2, "courseId": 9}'
```

### 4. Enroll third student (should be WAITLISTED)

```bash
curl -X POST http://localhost:8080/api/enrollments \
  -H "Content-Type: application/json" \
  -d '{"studentId": 3, "courseId": 9}'
```

### 5. Drop first student's enrollment

```bash
curl -X DELETE http://localhost:8080/api/enrollments/11
```

### 6. Check third student's status (should now be ENROLLED)

```bash
curl http://localhost:8080/api/enrollments/13
```

## 🐳 Docker Quick Start

```bash
# Build and start with Docker Compose
docker-compose up --build

# Application available at: http://localhost:8080
```

## 📚 Import Postman Collection

Import `postman_collection.json` into Postman for easy API testing with pre-configured requests.

## 🧪 Run Tests

```bash
mvn test
```

## 📖 Full Documentation

See [README.md](README.md) for complete documentation.
