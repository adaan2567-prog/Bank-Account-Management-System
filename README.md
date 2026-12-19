# 🏦 Bank Account Management System

A full-stack **Spring Boot + PostgreSQL** Bank Account Management System with a responsive web frontend (**ApexLedger UI**) served directly from `/` and complete REST APIs for managing banks, accounts, and addresses.

**Live App:** https://bank-acc-api.onrender.com  
**API Check:** https://bank-acc-api.onrender.com/bank/all

The application provides CRUD operations, account transactions such as deposits, withdrawals, and fund transfers, along with search, filtering, sorting, pagination, validation, and custom exception handling.

---

## 🚀 Features

### 🏦 Bank Management

- Create a bank
- Retrieve all banks
- Retrieve bank by ID
- Delete a bank
- Search bank by IFSC
- Search bank by address
- Search banks by city
- Search bank by contact number
- Pagination and sorting

### 💳 Account Management

- Create an account
- Retrieve all accounts
- Retrieve account by ID
- Delete an account
- Deposit money
- Withdraw money
- Transfer money between accounts
- Search accounts by bank
- Search accounts by account type
- Search accounts by balance
- Search account by account number
- Sort accounts by field

### 📍 Address Management

- Retrieve address by ID
- Update address details
- Search addresses by city
- Search addresses by city and street
- Retrieve address by bank

### 🛡️ Validation & Exception Handling

- Validate transaction amounts
- Prevent zero or negative transaction amounts
- Handle insufficient balance
- Handle account, bank, and address not-found scenarios
- Custom exception classes
- Global exception handling

---

## 🛠️ Tech Stack

- Java 21
- Spring Boot 4.1
- Spring Web
- Spring Data JPA
- Hibernate
- PostgreSQL
- Maven
- HTML5, CSS3, Vanilla JavaScript (served from `src/main/resources/static/`)
- Docker & Render Blueprint (`render.yaml`)

---

## 🏗️ Project Architecture

The application follows a layered architecture:

```text
Controller
    ↓
Service
    ↓
Repository
    ↓
Entity
    ↓
PostgreSQL Database
```

### Package Structure

```text
bank.acc
├── controller
├── dto
├── entity
├── exception
├── repository
└── service
```

---

## 🔗 REST API Endpoints

### 🏦 Bank APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/bank` | Create a bank |
| GET | `/bank/all` | Retrieve all banks |
| GET | `/bank/{id}` | Retrieve bank by ID |
| DELETE | `/bank/{id}` | Delete bank by ID |
| GET | `/bank/ifsc/{ifsc}` | Find bank by IFSC |
| GET | `/bank/address/{addressId}` | Find bank by address |
| GET | `/bank/city/{city}` | Find banks by city |
| GET | `/bank/contact/{contact}` | Find bank by contact |
| GET | `/bank/page/sorted/{fieldname}/{pageNo}/{pageSize}` | Retrieve paginated and sorted banks |

### 💳 Account APIs

| Method | Endpoint | Description |
|---|---|---|
| POST | `/acc` | Create an account |
| GET | `/acc/all` | Retrieve all accounts |
| GET | `/acc/{id}` | Retrieve account by ID |
| DELETE | `/acc/{id}` | Delete an account |
| PATCH | `/acc/id/{id}/deposit/{amount}` | Deposit money |
| PATCH | `/acc/id/{id}/withdraw/{amount}` | Withdraw money |
| PATCH | `/acc/id/{senderId}/transfer/id/{receiverId}/{amount}` | Transfer money |
| GET | `/acc/bank/{id}` | Find accounts by bank |
| GET | `/acc/type/{type}` | Find accounts by account type |
| GET | `/acc/balance/{balance}` | Find accounts with balance greater than the given value |
| GET | `/acc/accountNum/{number}` | Find account by account number |
| GET | `/acc/sort/{fieldName}` | Sort accounts by field |

### 📍 Address APIs

| Method | Endpoint | Description |
|---|---|---|
| GET | `/address/{id}` | Retrieve address by ID |
| PATCH | `/address/{id}` | Update address |
| GET | `/address/city/{city}` | Find addresses by city |
| GET | `/address/city/{city}/{street}` | Find addresses by city and street |
| GET | `/add/bank/{id}` | Find address by bank |

---

## 💰 Account Transactions

### Deposit

```text
PATCH /acc/id/{id}/deposit/{amount}
```

Deposits the specified amount into an account after validating the transaction amount.

### Withdrawal

```text
PATCH /acc/id/{id}/withdraw/{amount}
```

Withdraws the specified amount after checking the available account balance.

### Fund Transfer

```text
PATCH /acc/id/{senderId}/transfer/id/{receiverId}/{amount}
```

Transfers money from one account to another while checking the sender's available balance.

---

## ⚙️ Configuration

The application uses PostgreSQL as its database.

Database configuration is maintained in:

```text
src/main/resources/application.properties
```

Example configuration:

```properties
spring.application.name=bank-acc

spring.datasource.url=jdbc:postgresql://localhost:5432/BankAccountDB
spring.datasource.username=${DB_USERNAME:postgres}
spring.datasource.password=${DB_PASSWORD}

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true

spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
```

> Database credentials should be supplied through environment variables and should not be committed to the repository.

---

## ▶️ How to Run

### 1. Clone the repository

```bash
git clone https://github.com/adaan2567-prog/Bank-Account-Management-System.git
```

### 2. Open the project

Open the project using Eclipse, IntelliJ IDEA, or another Java IDE.

### 3. Configure PostgreSQL

Create a PostgreSQL database named:

```text
BankAccountDB
```

Configure the database username and password using environment variables.

### 4. Run the application

Using Maven:

```bash
./mvnw spring-boot:run
```

On Windows:

```bash
mvnw.cmd spring-boot:run
```

Once running, open **http://localhost:8080** in your browser for the full-stack web UI, or test the REST APIs using Postman or another client.

---

## 🧪 API Testing

The application was tested for:

- CRUD operations
- Deposits
- Withdrawals
- Fund transfers
- Search and filtering
- Sorting
- Pagination
- Invalid transaction amounts
- Insufficient balance
- Resource-not-found scenarios

---

## 🔮 Future Enhancements

- Spring Security and authentication
- Transaction history
- Swagger / OpenAPI documentation
- Docker containerization
- Enhanced request validation
- Improved API response standardization

---

## 👨‍💻 Author

**Mohammed Gouse**

Computer Science Engineering Graduate

**Technologies:** Java | Spring Boot | SQL | REST APIs | Hibernate/JPA
