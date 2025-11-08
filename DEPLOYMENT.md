# Deployment Checklist

## ✅ Pre-Deployment Verification

### 1. Build Verification

- [ ] Run `mvn clean install` - should complete successfully
- [ ] No compilation errors
- [ ] All dependencies resolved

### 2. Test Verification

- [ ] Run `mvn test` - all tests should pass
- [ ] Unit tests: EnrollmentServiceTest (7 tests)
- [ ] Integration tests: CourseAllocationIntegrationTest (4 tests)

### 3. Local Development Testing

- [ ] Start application: `mvn spring-boot:run`
- [ ] Application starts on port 8080
- [ ] H2 console accessible at http://localhost:8080/h2-console
- [ ] Sample data loaded successfully
- [ ] Test at least one endpoint from each category:
  - [ ] GET http://localhost:8080/api/students
  - [ ] GET http://localhost:8080/api/courses
  - [ ] GET http://localhost:8080/api/enrollments

### 4. Business Logic Testing

- [ ] Create a student
- [ ] Create a course
- [ ] Enroll student in course (should succeed)
- [ ] Try to enroll same student again (should fail with 409)
- [ ] Test waitlist functionality
- [ ] Test drop and auto-promotion

## 🐳 Docker Deployment

### Development/Testing

```bash
# Build and run with Docker Compose
docker-compose up --build

# Verify services
docker-compose ps

# Check logs
docker-compose logs app

# Test endpoints
curl http://localhost:8080/api/students

# Stop services
docker-compose down
```

### Production Deployment

#### 1. Database Setup

- [ ] PostgreSQL 15+ installed or container running
- [ ] Database created: `courseallocation`
- [ ] User created with appropriate permissions
- [ ] Connection tested

#### 2. Application Configuration

- [ ] Update `application-prod.yml` with production database credentials
- [ ] Set environment variables if needed:
  ```bash
  SPRING_DATASOURCE_URL=jdbc:postgresql://your-db-host:5432/courseallocation
  SPRING_DATASOURCE_USERNAME=your-username
  SPRING_DATASOURCE_PASSWORD=your-password
  ```

#### 3. Build Production Image

```bash
# Build JAR
mvn clean package -DskipTests

# Build Docker image
docker build -t course-allocation:1.0.0 .

# Tag for registry (if using)
docker tag course-allocation:1.0.0 your-registry/course-allocation:1.0.0

# Push to registry
docker push your-registry/course-allocation:1.0.0
```

#### 4. Deploy

```bash
# Using Docker Compose with production profile
SPRING_PROFILES_ACTIVE=prod docker-compose up -d

# Or run standalone
docker run -d \
  --name course-allocation \
  -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=prod \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/courseallocation \
  -e SPRING_DATASOURCE_USERNAME=postgres \
  -e SPRING_DATASOURCE_PASSWORD=postgres \
  --network your-network \
  course-allocation:1.0.0
```

#### 5. Post-Deployment Verification

- [ ] Application container running: `docker ps`
- [ ] Health check passing
- [ ] Logs show no errors: `docker logs course-allocation`
- [ ] Database connection established
- [ ] API endpoints responding
- [ ] Test CRUD operations

## 🔍 Production Testing

### Smoke Tests

```bash
# Test student creation
curl -X POST http://your-domain:8080/api/students \
  -H "Content-Type: application/json" \
  -d '{
    "studentNumber": "PROD001",
    "firstName": "Production",
    "lastName": "Test",
    "email": "prod.test@university.edu",
    "maxCredits": 18
  }'

# Test course creation
curl -X POST http://your-domain:8080/api/courses \
  -H "Content-Type: application/json" \
  -d '{
    "code": "PROD101",
    "title": "Production Test",
    "credits": 3,
    "capacity": 30
  }'

# Test enrollment
curl -X POST http://your-domain:8080/api/enrollments \
  -H "Content-Type: application/json" \
  -d '{"studentId": 1, "courseId": 1}'
```

### Performance Checks

- [ ] Response times acceptable (< 500ms for simple queries)
- [ ] No memory leaks
- [ ] Database connection pool healthy
- [ ] No excessive logging

## 📊 Monitoring Setup (Optional but Recommended)

### Application Metrics

- [ ] Add Spring Boot Actuator endpoints
- [ ] Monitor `/actuator/health`
- [ ] Monitor `/actuator/metrics`

### Database Monitoring

- [ ] Monitor PostgreSQL connections
- [ ] Monitor query performance
- [ ] Set up automated backups

### Logging

- [ ] Configure log aggregation (if needed)
- [ ] Set appropriate log levels (INFO for production)
- [ ] Monitor error logs

## 🔐 Security Checklist (if needed)

- [ ] Change default database credentials
- [ ] Use environment variables for sensitive data
- [ ] Enable HTTPS/TLS
- [ ] Implement authentication (if required)
- [ ] Set up rate limiting (if public-facing)
- [ ] Regular security updates

## 📝 Documentation Verification

- [ ] README.md is complete and accurate
- [ ] QUICKSTART.md tested
- [ ] API documentation matches implementation
- [ ] Sample curl commands work
- [ ] Postman collection imported and tested

## 🎯 Success Criteria

Application is ready for delivery when:

- ✅ All tests pass
- ✅ Application builds without errors
- ✅ All endpoints accessible and functional
- ✅ Business rules enforced correctly
- ✅ Error handling works as expected
- ✅ Documentation is complete
- ✅ Docker deployment works
- ✅ Sample data loads correctly

## 📞 Support Information

For issues or questions:

1. Check README.md for common setup issues
2. Review PROJECT_SUMMARY.md for architecture details
3. Check application logs: `docker logs course-allocation`
4. Verify database connectivity
5. Review error responses for business rule violations

---

**Deployment Status Template**

Date: ******\_\_\_******
Environment: [ ] Development [ ] Staging [ ] Production
Deployed By: ******\_\_\_******
Version: 1.0.0

Checklist Completed: [ ] Yes [ ] No
Issues Found: ******\_\_\_******
Notes: ******\_\_\_******
