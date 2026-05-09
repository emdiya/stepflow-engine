# StepFlow Engine

StepFlow Engine is a lightweight Spring Boot sample workflow engine for running configurable service steps from database records.

## Why This Project Exists

This project was built to demonstrate how workflow-driven backend systems work internally without hiding everything inside one large controller or service method.

The goal is educational:

- show database-driven workflow processing
- show how service actions map to Java handlers
- show dynamic step execution
- show validation, orchestration, and audit as separate concerns
- show how workflow execution history can be tracked

It is not intended to be a full production banking system.

The core idea is:

1. store workflow steps in the database
2. map each `service_action` to a handler
3. execute steps dynamically in order
4. capture execution results and audit history

For example, a workflow can contain steps such as:

- `VALIDATE_EMAIL`
- `VERIFY_OTP`
- `CREATE_USER_RECORD`
- `SAVE_AUDIT_LOG`

Each step is executed through the same handler contract:

```java
public interface WorkflowStepHandler {
    String getServiceAction();
    WorkflowStepResult execute(WorkflowContext context);
}
```

This structure helps explain how larger enterprise systems separate:

- business process
- workflow orchestration
- validation logic
- execution tracking
- audit handling

instead of hardcoding everything into one service method.

## Example Scenario

This repository uses user onboarding as the sample scenario for demonstrating the engine.

The current sample workflows are:

1. `REQUEST_OTP` - send OTP to a new email
2. `VERIFY_OTP` - verify the OTP for that email
3. `CREATE_USER` - create the user account and save basic customer information after OTP has already been verified

## Current Scope

This sample scenario is intentionally limited to user-information onboarding. It does **not** yet include:

- KYC verification
- AML / blacklist screening
- banking profile creation
- wallet / account creation
- security configuration beyond OTP
- service activation

## User Onboarding Workflow Example

For one user creating an account, the current implemented workflow example is:

### 1. Request OTP

- Validate request payload
- Validate email format
- Check duplicate email
- Generate OTP
- Send OTP
- Save audit log

### 2. Verify OTP

- Validate email format
- Verify OTP
- Save audit log

### 3. Create User Account

- Register basic user profile
- Create user login credentials
- Set initial user status: `PENDING_VERIFICATION`

### 4. Save Customer Information

- Full name
- Phone number
- Date of birth
- Gender
- Address
- Occupation
- Customer type: `INDIVIDUAL` / `BUSINESS`

### 5. Finalize Account Setup

- Assign default role
- Save audit log

## Future Workflow Example

If this project is expanded later, the broader banking onboarding flow can become:

1. Create User Account
   - Register basic user profile
   - Validate phone number / email
   - Check duplicate user
   - Create user login credentials
   - Set initial user status: `PENDING_VERIFICATION`

2. Create Customer Information
   - Personal information
   - National ID / Passport information
   - Date of birth
   - Address
   - Occupation
   - Customer type: `INDIVIDUAL` / `BUSINESS`

3. KYC Verification
   - Upload ID document
   - Face verification / selfie
   - Validate customer identity
   - AML / blacklist screening
   - Update status: `VERIFIED` / `REJECTED`

4. Create Banking Profile
   - Generate customer number
   - Assign branch / relationship officer
   - Set customer risk level
   - Set banking limits

5. Create Wallet / Account
   - Create main wallet
   - Generate wallet/account number
   - Set currency: `KHR` / `USD`
   - Set wallet status: `ACTIVE` / `INACTIVE`

6. Configure Security
   - Set PIN
   - Enable OTP
   - Device binding
   - Transaction password if required

7. Enable Services
   - Transfer
   - Bill payment
   - KHQR payment
   - Top-up
   - Card service
   - Loan service if available

8. Notification & Audit
   - Send SMS / email notification
   - Save audit log
   - Save device info
   - Save created-by user/admin

# Quick Start

## 1. Clone Project

```bash
git clone <your-repository-url>
cd stepflow-engine
```

## 2. Create `.env`

```env
SERVER_PORT=8080

DB_HOST=localhost
DB_PORT=5432
DB_NAME=stepflow_db
DB_USERNAME=postgres
DB_PASSWORD=password

JPA_DDL_AUTO=update
```

## 3. Create PostgreSQL Database

```bash
createdb -U postgres stepflow_db
```

Or using SQL:

```sql
CREATE DATABASE stepflow_db;
```

## 4. Run Application

```bash
./mvnw spring-boot:run
```

## 5. Open Swagger UI

After the application starts, open:

```text
http://localhost:8080/swagger-ui.html
```

## 6. Insert Workflow Steps

After the application starts and creates tables, load the workflow definitions into `workflow_detail`.

### Workflow Table Setup

| Workflow | Step | Main Step | Sub Step | Service Action | Required | Active |
|---|---:|---|---|---|---|---|
| `REQUEST_OTP` | 1 | VALIDATION | Validate Request | `VALIDATE_REQUEST` | true | true |
| `REQUEST_OTP` | 2 | VALIDATION | Validate Email | `VALIDATE_EMAIL` | true | true |
| `REQUEST_OTP` | 3 | VALIDATION | Check Duplicate Email | `CHECK_DUPLICATE_EMAIL` | true | true |
| `REQUEST_OTP` | 4 | OTP | Generate OTP | `GENERATE_OTP` | true | true |
| `REQUEST_OTP` | 5 | OTP | Send OTP | `SEND_OTP` | true | true |
| `REQUEST_OTP` | 6 | AUDIT | Save Audit Log | `SAVE_AUDIT_LOG` | true | true |
| `VERIFY_OTP` | 1 | VALIDATION | Validate Email | `VALIDATE_EMAIL` | true | true |
| `VERIFY_OTP` | 2 | OTP | Verify OTP | `VERIFY_OTP` | true | true |
| `VERIFY_OTP` | 3 | AUDIT | Save Audit Log | `SAVE_AUDIT_LOG` | true | true |
| `CREATE_USER` | 1 | VALIDATION | Validate Request | `VALIDATE_REQUEST` | true | true |
| `CREATE_USER` | 2 | VALIDATION | Validate Email | `VALIDATE_EMAIL` | true | true |
| `CREATE_USER` | 3 | VALIDATION | Validate Phone Number | `VALIDATE_PHONE_NUMBER` | true | true |
| `CREATE_USER` | 4 | VALIDATION | Check Duplicate Email | `CHECK_DUPLICATE_EMAIL` | true | true |
| `CREATE_USER` | 5 | VALIDATION | Check Duplicate Phone Number | `CHECK_DUPLICATE_PHONE_NUMBER` | true | true |
| `CREATE_USER` | 6 | OTP | Check Verified OTP | `CHECK_VERIFIED_OTP` | true | true |
| `CREATE_USER` | 7 | SECURITY | Hash Password | `HASH_PASSWORD` | true | true |
| `CREATE_USER` | 8 | USER_CREATION | Create User | `CREATE_USER_RECORD` | true | true |
| `CREATE_USER` | 9 | CUSTOMER | Create Customer Profile | `CREATE_CUSTOMER_PROFILE` | true | true |
| `CREATE_USER` | 10 | USER_CREATION | Assign Default Role | `ASSIGN_DEFAULT_ROLE` | true | true |
| `CREATE_USER` | 11 | AUDIT | Save Audit Log | `SAVE_AUDIT_LOG` | true | true |

```sql
DELETE FROM workflow_detail
WHERE workflow_code IN ('REQUEST_OTP', 'VERIFY_OTP', 'CREATE_USER');

INSERT INTO workflow_detail
(workflow_code, step_number, main_step, sub_step, service_action, service_type, is_required, is_active)
VALUES
('REQUEST_OTP', 1, 'VALIDATION', 'Validate Request', 'VALIDATE_REQUEST', 'VALIDATION', true, true),
('REQUEST_OTP', 2, 'VALIDATION', 'Validate Email', 'VALIDATE_EMAIL', 'VALIDATION', true, true),
('REQUEST_OTP', 3, 'VALIDATION', 'Check Duplicate Email', 'CHECK_DUPLICATE_EMAIL', 'VALIDATION', true, true),
('REQUEST_OTP', 4, 'OTP', 'Generate OTP', 'GENERATE_OTP', 'INTERNAL', true, true),
('REQUEST_OTP', 5, 'OTP', 'Send OTP', 'SEND_OTP', 'INTERNAL', true, true),
('REQUEST_OTP', 6, 'AUDIT', 'Save Audit Log', 'SAVE_AUDIT_LOG', 'INTERNAL', true, true);

INSERT INTO workflow_detail
(workflow_code, step_number, main_step, sub_step, service_action, service_type, is_required, is_active)
VALUES
('VERIFY_OTP', 1, 'VALIDATION', 'Validate Email', 'VALIDATE_EMAIL', 'VALIDATION', true, true),
('VERIFY_OTP', 2, 'OTP', 'Verify OTP', 'VERIFY_OTP', 'INTERNAL', true, true),
('VERIFY_OTP', 3, 'AUDIT', 'Save Audit Log', 'SAVE_AUDIT_LOG', 'INTERNAL', true, true);

INSERT INTO workflow_detail
(workflow_code, step_number, main_step, sub_step, service_action, service_type, is_required, is_active)
VALUES
('CREATE_USER', 1, 'VALIDATION', 'Validate Request', 'VALIDATE_REQUEST', 'VALIDATION', true, true),
('CREATE_USER', 2, 'VALIDATION', 'Validate Email', 'VALIDATE_EMAIL', 'VALIDATION', true, true),
('CREATE_USER', 3, 'VALIDATION', 'Validate Phone Number', 'VALIDATE_PHONE_NUMBER', 'VALIDATION', true, true),
('CREATE_USER', 4, 'VALIDATION', 'Check Duplicate Email', 'CHECK_DUPLICATE_EMAIL', 'VALIDATION', true, true),
('CREATE_USER', 5, 'VALIDATION', 'Check Duplicate Phone Number', 'CHECK_DUPLICATE_PHONE_NUMBER', 'VALIDATION', true, true),
('CREATE_USER', 6, 'OTP', 'Check Verified OTP', 'CHECK_VERIFIED_OTP', 'INTERNAL', true, true),
('CREATE_USER', 7, 'SECURITY', 'Hash Password', 'HASH_PASSWORD', 'INTERNAL', true, true),
('CREATE_USER', 8, 'USER_CREATION', 'Create User', 'CREATE_USER_RECORD', 'INTERNAL', true, true),
('CREATE_USER', 9, 'CUSTOMER', 'Create Customer Profile', 'CREATE_CUSTOMER_PROFILE', 'INTERNAL', true, true),
('CREATE_USER', 10, 'USER_CREATION', 'Assign Default Role', 'ASSIGN_DEFAULT_ROLE', 'INTERNAL', true, true),
('CREATE_USER', 11, 'AUDIT', 'Save Audit Log', 'SAVE_AUDIT_LOG', 'INTERNAL', true, true);
```

---

# Swagger Testing

Use Swagger UI to test the current flow:

1. `POST /api/v1/auth/request-otp`
2. `POST /api/v1/auth/verify-otp`
3. `POST /api/v1/users/information`

Swagger UI:

```text
http://localhost:8080/swagger-ui.html
```

OpenAPI docs:

```text
http://localhost:8080/v3/api-docs
```

# Test API With Curl

Execution order:

1. `POST /api/v1/auth/request-otp`
2. `POST /api/v1/auth/verify-otp`
3. `POST /api/v1/users`

## Request OTP

```bash
curl -X POST http://localhost:8080/api/v1/auth/request-otp \
  -H "Content-Type: application/json" \
  -d '{
    "request": {
      "interfaceName": "RequestOtpWorkflow",
      "workflowId": "REQUEST_OTP",
      "appId": "STEPFLOW",
      "userId": "SYSTEM",
      "requestId": "REQ-20260507223000",
      "deviceId": "WEB",
      "channel": "WEB",
      "requestData": {
        "email": "test@example.com"
      },
      "metadata": {
        "ipAddress": "127.0.0.1",
        "platform": "WEB",
        "appVersion": "1.0.0"
      }
    }
  }'
```

## Verify OTP

```bash
curl -X POST http://localhost:8080/api/v1/auth/verify-otp \
  -H "Content-Type: application/json" \
  -d '{
    "request": {
      "interfaceName": "VerifyOtpWorkflow",
      "workflowId": "VERIFY_OTP",
      "appId": "STEPFLOW",
      "userId": "SYSTEM",
      "requestId": "REQ-20260508001000",
      "deviceId": "WEB",
      "channel": "WEB",
      "requestData": {
        "email": "test@example.com",
        "otp": "123456"
      },
      "metadata": {
        "ipAddress": "127.0.0.1",
        "platform": "WEB",
        "appVersion": "1.0.0"
      }
    }
  }'
```

## Create User Success Request

```bash
curl -X POST http://localhost:8080/api/v1/users \
  -H "Content-Type: application/json" \
  -d '{
    "request": {
      "interfaceName": "CreateUserWorkflow",
      "workflowId": "CREATE_USER",
      "appId": "STEPFLOW",
      "userId": "SYSTEM",
      "requestId": "REQ-20260507185000",
      "deviceId": "WEB",
      "channel": "WEB",
      "requestData": {
        "email": "test@example.com",
        "fullName": "Kai Dara",
        "phoneNumber": "012345678",
        "dateOfBirth": "1995-08-21",
        "gender": "MALE",
        "address": "Phnom Penh",
        "occupation": "Engineer",
        "customerType": "INDIVIDUAL",
        "password": "Password123"
      },
      "metadata": {
        "ipAddress": "127.0.0.1",
        "platform": "WEB",
        "appVersion": "1.0.0"
      }
    }
  }'
```

## Create User Failed Request When OTP Was Not Verified

```bash
curl -X POST http://localhost:8080/api/v1/users \
  -H "Content-Type: application/json" \
  -d '{
    "request": {
      "interfaceName": "CreateUserWorkflow",
      "workflowId": "CREATE_USER",
      "appId": "STEPFLOW",
      "userId": "SYSTEM",
      "requestId": "REQ-20260507185001",
      "deviceId": "WEB",
      "channel": "WEB",
      "requestData": {
        "email": "test@example.com",
        "fullName": "Kai Dara",
        "phoneNumber": "012345678",
        "dateOfBirth": "1995-08-21",
        "gender": "MALE",
        "address": "Phnom Penh",
        "occupation": "Engineer",
        "customerType": "INDIVIDUAL",
        "password": "Password123"
      },
      "metadata": {
        "ipAddress": "127.0.0.1",
        "platform": "WEB",
        "appVersion": "1.0.0"
      }
    }
  }'
```

Expected failed step:

```text
CHECK_VERIFIED_OTP
```

---

# Workflow Status Meaning

| Status | Meaning |
|---|---|
| PROCESSING | Workflow or step is currently running |
| SUCCESS | Workflow or step completed successfully |
| FAILED | Workflow or step failed |
| SKIPPED | Optional step was skipped |
| RETRYING | Step is being retried |
| CANCELLED | Workflow was cancelled |

---

# How StepFlow Works

```text
1. API receives request
2. Controller sends request data to WorkflowEngineService
3. WorkflowEngineService loads active steps from workflow_detail
4. Engine finds matching WorkflowStepHandler by service_action
5. Handler executes business logic
6. Engine saves each step result into workflow_execution_detail
7. If any step fails, workflow_execution is marked as FAILED
8. If all steps succeed, workflow_execution is marked as SUCCESS
```

---

# Handler Naming Rule

The database `service_action` value must match the Java handler `getServiceAction()` result.

Example database value:

```text
CHECK_DUPLICATE_EMAIL
```

Java handler:

```java
@Override
public String getServiceAction() {
    return "CHECK_DUPLICATE_EMAIL";
}
```

If they do not match, the workflow will fail with:

```text
HANDLER_NOT_FOUND
```

---

# Add New Workflow Step

Example: add welcome email after user creation.

## 1. Create Handler

```java
@Service
public class SendWelcomeEmailHandler implements WorkflowStepHandler {

    @Override
    public String getServiceAction() {
        return "SEND_WELCOME_EMAIL";
    }

    @Override
    public WorkflowStepResult execute(WorkflowContext context) {
        String email = (String) context.getRuntimeData().get("email");

        System.out.println("Send welcome email to: " + email);

        return WorkflowStepResult.success();
    }
}
```

## 2. Insert Workflow Step

```sql
INSERT INTO workflow_detail
(workflow_code, step_number, main_step, sub_step, service_action, service_type, is_required, is_active)
VALUES
(
 'CREATE_USER',
 9,
 'NOTIFICATION',
 'Send Welcome Email',
 'SEND_WELCOME_EMAIL',
 'INTERNAL',
 false,
 true
);
```

No workflow engine changes required.

---

# Development Notes

- Use `JPA_DDL_AUTO=update` for local development only.
- For production, use Flyway or Liquibase instead of Hibernate auto update.
- Keep workflow tables separate from business tables.
- Use stable `service_action` names because they are linked to Java handlers.
- Store runtime result in `WorkflowContext.runtimeData` when the next step needs the previous step output.
- Store request input in `WorkflowContext.requestData`.

---
