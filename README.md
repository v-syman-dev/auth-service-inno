# Auth Service

This repository contains the **auth-service** microservice, which is part of a larger platform project. It provides authentication, authorization, and user management for the whole system.

## Features

- User registration and login with JWT (access + refresh tokens)
- Role‑based access control: `ADMIN` and `USER`
- Password hashing with BCrypt (unique salt per password)
- Token validation and refresh endpoints
- User self‑service endpoints
- Full admin panel: manage users (activate/deactivate, view all), CRUD operations on items, and view all orders, cards, payments
- Global exception handling for security errors
- Containerized with Docker

## Technology Stack

- Java 21
- Spring Boot 4.0.6
- Spring Security
- JWT (JJWT)
- Spring Data JPA
- PostgreSQL
- Maven
- Docker

## API Endpoints

### Public endpoints

| Method | Endpoint           | Description                     |
|--------|--------------------|---------------------------------|
| POST   | /auth/signin       | Create a new user account       |
| POST   | /auth/singup       | Authenticate and get tokens     |
| POST   | /auth/refresh      | Get a new access token          |

All protected endpoints expect a `Authorization: Bearer <access_token>` header.

## JWT Configuration

- Access token lifetime: 15 minutes
- Refresh token lifetime: 7 days
- Tokens contain `userId` and `role` claims

## Getting Started

### Prerequisites

- JDK 21
- Docker

### Run locally

```bash
git clone https://github.com/your-org/auth-service.git
cd authentication
docker compose up
