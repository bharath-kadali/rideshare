# 🚗 RideShare Backend (Spring Boot + MongoDB + JWT)

A simple ride-sharing backend built using **Spring Boot**, **MongoDB**, **JWT authentication**, and clean layered architecture.

## 📦 Tech Stack
- Spring Boot (Web, Security)
- MongoDB (Spring Data)
- JWT (io.jsonwebtoken)
- Jakarta Validation

## 📁 Project Structure
- `model/` – Mongo entities  
- `dto/` – Request & response models  
- `repository/` – Mongo repositories  
- `service/` – Business logic  
- `controller/` – REST endpoints  
- `config/` – JWT + Security  
- `exception/` – Global error handling  

## 🔐 Authentication
### Register  
POST `/api/auth/register`  
```json
{ "username": "john", "password": "1234", "role": "ROLE_USER" }
```

### Login  
POST `/api/auth/login`  
Returns:  
```json
{ "token": "<jwt-token>" }
```
Use for all requests:  
`Authorization: Bearer <token>`

## 🚕 User Endpoints (ROLE_USER)
- POST `/api/v1/rides` → Request ride  
- GET `/api/v1/user/rides` → View my rides  
- POST `/api/v1/rides/{id}/complete` → Complete ride  

## 🚗 Driver Endpoints (ROLE_DRIVER)
- GET `/api/v1/driver/rides/requests` → Pending requests  
- POST `/api/v1/driver/rides/{id}/accept` → Accept ride  

## 🗄 MongoDB
Database: `rideshare`  
Collections: `users`, `rides`

## ▶️ Running the Project
1. Start MongoDB (`localhost:27017`)
2. Run:
```
mvn spring-boot:run
```

## ⚙️ application.properties
```
server.port=8081
spring.data.mongodb.uri=mongodb://localhost:27017/rideshare
jwt.secret = your secret key
jwt.expiration=3600000
```
