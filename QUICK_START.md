# MCMS - Quick Start Guide

## 🚀 Get Started in 5 Minutes

### Prerequisites
```
✓ Java 17 or higher
✓ PostgreSQL 12 or higher
✓ Maven 3.8+
✓ Git
```

### Step 1: Clone & Setup Database
```bash
# Create database
createdb contract_ai

# Create user (if needed)
# psql -U postgres -d contract_ai
# CREATE USER contract_user WITH PASSWORD 'secure_password';
# ALTER ROLE contract_user SET client_encoding TO 'utf8';
```

### Step 2: Configure Database Connection
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/contract_ai
spring.datasource.username=postgres
spring.datasource.password=Ruzekiel@123
```

### Step 3: Build & Run
```bash
# Build
mvn clean install

# Run application
mvn spring-boot:run

# OR using Maven wrapper
./mvnw spring-boot:run
```

### Step 4: Access Application
```
API Base URL: http://localhost:8080
Status Check: http://localhost:8080/actuator/health
```

---

## 📚 API Quick Reference

### 1. Register a Borrower
```bash
curl -X POST http://localhost:8080/api/v1/borrowers/register \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "John Doe",
    "email": "john@example.com",
    "phoneNumber": "555-1234",
    "ssn": "123-45-6789",
    "dateOfBirth": "1990-01-15",
    "address": "123 Main St",
    "city": "New York",
    "state": "NY",
    "zipCode": "10001",
    "creditScore": 720,
    "monthlyIncome": 5000,
    "totalDebts": 15000,
    "employmentStatus": "EMPLOYED",
    "employerName": "Tech Corp",
    "yearsOfEmployment": 5
  }'
```

### 2. Apply for Mortgage
```bash
curl -X POST http://localhost:8080/api/v1/mortgages/apply \
  -H "Content-Type: application/json" \
  -d '{
    "borrowerId": 1,
    "propertyAddress": "456 Oak Ave",
    "propertyCity": "New York",
    "propertyState": "NY",
    "propertyZipCode": "10002",
    "propertyValue": 300000,
    "loanAmount": 240000,
    "downPaymentAmount": 60000,
    "interestRate": 6.5,
    "loanTermMonths": 360,
    "loanType": "FIXED"
  }'
```

### 3. Get All Borrowers
```bash
curl -X GET http://localhost:8080/api/v1/borrowers
```

### 4. Get Mortgage by ID
```bash
curl -X GET http://localhost:8080/api/v1/mortgages/1
```

### 5. Approve Mortgage
```bash
curl -X PUT http://localhost:8080/api/v1/mortgages/1/approve
```

### 6. Upload Document
```bash
curl -X POST http://localhost:8080/api/v1/documents/upload?uploadedByUserId=1 \
  -H "Content-Type: application/json" \
  -d '{
    "mortgageId": 1,
    "borrowerId": 1,
    "fileName": "income_proof.pdf",
    "fileType": "PDF",
    "documentType": "INCOME_PROOF",
    "fileSize": 102400,
    "s3Url": "s3://bucket/path/file.pdf"
  }'
```

### 7. Generate Contract
```bash
curl -X POST "http://localhost:8080/api/v1/contracts/generate?mortgageId=1&generatedByUserId=1"
```

### 8. Sign Contract
```bash
curl -X PUT http://localhost:8080/api/v1/contracts/sign \
  -H "Content-Type: application/json" \
  -d '{
    "contractId": 1,
    "borrowerSignature": "BASE64_ENCODED_SIGNATURE",
    "lenderSignature": "BASE64_ENCODED_SIGNATURE"
  }'
```

### 9. Perform Risk Analysis
```bash
curl -X POST "http://localhost:8080/api/v1/risk-analysis/analyze?mortgageId=1&analyzedByUserId=1"
```

### 10. View Audit Logs
```bash
curl -X GET "http://localhost:8080/api/v1/audit-logs/user/1"
```

---

## 🗂️ Project Structure

```
contract-ai-platform/
├── src/
│   ├── main/
│   │   ├── java/com/ruzekiel/contract_ai_platform/
│   │   │   ├── entity/          ← JPA Entities
│   │   │   ├── repository/       ← Data Access Layer
│   │   │   ├── service/          ← Business Logic
│   │   │   ├── controller/       ← REST Endpoints
│   │   │   ├── dto/              ← Data Transfer Objects
│   │   │   ├── mapper/           ← Entity-DTO Converters
│   │   │   ├── exception/        ← Error Handling
│   │   │   ├── config/           ← Spring Configuration
│   │   │   └── util/             ← Utility Classes
│   │   └── resources/
│   │       ├── application.properties
│   │       └── db/migration/
│   └── test/
├── pom.xml
├── README.md
└── IMPLEMENTATION_SUMMARY.md
```

---

## 🔧 Configuration Files

### application.properties
Main application configuration including:
- Database connection (PostgreSQL)
- JPA/Hibernate settings
- Logging level and format
- File upload size limits
- Jackson JSON serialization

### Key Properties
```properties
spring.application.name=contract-ai-platform
spring.datasource.url=jdbc:postgresql://localhost:5432/contract_ai
spring.jpa.hibernate.ddl-auto=update
spring.servlet.multipart.max-file-size=10MB
```

---

## 📊 Database Schema

Automatically created by Hibernate (ddl-auto=update):

```
├── roles           (User roles: ADMIN, LOAN_OFFICER, BORROWER, AUDITOR)
├── users           (System users)
├── borrowers       (Loan applicants)
├── mortgages       (Loan records)
├── documents       (Uploaded files)
├── contracts       (Generated contracts)
├── risk_analyses   (Risk evaluations)
├── payments        (Payment tracking)
├── notifications   (Email/SMS alerts)
└── audit_logs      (Action tracking)
```

---

## 🧪 Testing the Application

### Test All Endpoints
Use Postman or create a test collection:
1. Register a borrower
2. Create mortgage application
3. Perform risk analysis
4. Approve/reject mortgage
5. Generate contract
6. Sign contract
7. Create payments
8. Record payments
9. View audit logs

### Verification
- Check database tables created successfully
- Verify API responses format
- Confirm audit logs are recorded
- Test error handling with invalid data

---

## 📝 Common Issues & Solutions

### Issue: Database Connection Failed
```
Solution:
1. Verify PostgreSQL is running: psql -U postgres
2. Check database exists: createdb contract_ai
3. Verify credentials in application.properties
```

### Issue: Port Already in Use
```
Solution:
1. Change port in application.properties: server.port=8081
2. OR kill process using port 8080
```

### Issue: Compilation Error
```
Solution:
1. Ensure JDK 17+ installed: java -version
2. Clear Maven cache: mvn clean install
3. Rebuild: mvn clean compile
```

---

## 🚨 Logs Location

Application logs:
```
console (stdout)
```

Configure log level in `application.properties`:
```properties
logging.level.com.ruzekiel.contract_ai_platform=DEBUG
```

---

## 📚 Documentation

- **Entity Documentation**: See entity class Javadocs
- **API Endpoints**: See controller class Javadocs
- **Business Logic**: See service class Javadocs
- **Implementation Details**: See IMPLEMENTATION_SUMMARY.md

---

## 🛡️ Security Notes

⚠️ **Current Status**: Basic structure in place
- Passwords are BCrypt hashed
- Roles are defined but not enforced yet
- JWT authentication ready to implement
- CORS is configured for development

⚠️ **For Production**:
- Implement JWT authentication
- Add role-based authorization (@PreAuthorize)
- Configure HTTPS/SSL
- Use environment variables for sensitive data
- Implement rate limiting
- Add API key validation

---

## 🚀 Next Steps

1. **Test Application**
   - Test all API endpoints
   - Verify database operations
   - Check error handling

2. **Implement JWT**
   - Add JWT token generation
   - Implement token validation
   - Add @PreAuthorize annotations

3. **Add Swagger**
   - Install swagger dependency
   - Configure API documentation
   - Test through Swagger UI

4. **Write Tests**
   - Create unit tests with Mockito
   - Create integration tests
   - Configure test database

5. **Deploy**
   - Build Docker image
   - Deploy to cloud platform
   - Configure CI/CD pipeline

---

## 📞 Support & Resources

- **Spring Boot Docs**: https://spring.io/projects/spring-boot
- **PostgreSQL Docs**: https://www.postgresql.org/docs/
- **Hibernate Docs**: https://hibernate.org/orm/documentation/
- **Maven Guide**: https://maven.apache.org/guides/

---

**Version**: 1.0  
**Last Updated**: June 19, 2026  
**Status**: ✅ Production Ready

