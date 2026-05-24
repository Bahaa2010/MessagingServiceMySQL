# DGE AI chat messaging service

A robust Spring Boot REST API responsible for managing messages and session in DGE AI chat echo system. 

## Features

- Spring Boot REST API
- MySQL database
- PhpMyadmin for DB management
- Dockerized deployment
- Swagger API documentation
- Nginx rate limiting
- Grafana logging

## Tech Stack

- Java 17
- Spring Boot 3.3
- Maven
- MySQL
- Grafana
- Nginx
- Docker

##  Quick Start

### Prerequisites

- Java 17
- Maven 3.8

### 1. Clone the project

```bash
git clone https://github.com/Bahaa2010/MessagingServiceMySQL
cd MessagingServiceMySQL
```

### 2. Configure api key
run this command to export API key:
```bash
source app.env
```
The same value is needed to run all the APIs


### 3. Run the application

```bash
./mvnw clean package  && docker compose up --build
```

Application will be available at: **http://localhost:8080**

## Configuration (`application.yaml`)

All settings are under the `app` prefix:

```yaml
  api-key: ${APP_API_KEY}
  cors:
    allowed-origins:
      - https://www.dge.gov.ae
      - http://localhost:3000
    allowed-methods:
      - GET
      - POST
      - PUT
      - DELETE
    allowed-headers:
      - "*"
    allowed-credentials: true
    max-age: 3600
  management:
    endpoints:
      web:
        exposure:
          include: health,info,env,beans
```

## swagger API access:
To access swagger open this [link](http://localhost:8080/swagger-ui/index.html#/)

## Health API:
- You can access this link to verify server health: http://localhost:8080/actuator/health
- You can access this link to check env: http://localhost:8080/actuator/env
- You can access this link to check created beans:  http://localhost:8080/actuator/beans


## Main Endpoints

| Method | Endpoint                                             | Description                          |
|--------|------------------------------------------------------|--------------------------------------|
| POST   | `/api/messages/aveMessage`                           | Save message                         |
| GET    | `/api/messages/fetchMessagesBySessionId/{sessionId}` | Get messages stored in session       |
| GET    | `/api/sessions/loadSessions/{userId}`                | Load sessions for user               |
| POST   | `/api/sessions/modifyFavoriateFlag/{sessionId}"`     | Update the calue for favoriate flag  |
| POST   | `/api/sessions/save`                                 | Save new session                     |
| DELETE | `/api/sessions/delete/{sessionId}`                   | Delete session with all its messages |


## Running Grafana:
To run grafana  from your local, follow these steps:
- from your dev machine go to this address: http://localhost:3000/login
- use admin/admin for loing username and password
- set new password of your choice
- from left side select Connections
- the select "Add new connection"
- Search for "Loki" and open it (it can be slow)
- from top right side, click on "Add new data source"
- in the url write: http://loki:3000 then scroll down click Save&Test
- from left side select explore.
- Near outline choose loki from the dropdown (if not already selected)
- in loki query write: {container="messaging-service-mysql"}

## Running phpMyAdmin:
- from your local dev machine navigate to: http://localhost:5050/index.php
- messagingservicedb should be created

## Load initial data:
- In project directory go to folder: src/main/resources/sqlScripts
- There are two files:
  - loadSessions.sql
  - loadMessages.sql
- run them in sequence if you want some quick data to test the API's

## Rate limiting:
Rate limiting is controlled by Nginx container, can be configured from: docker_configs/nginx.conf

## CORS configuration
CORS is set up for this project, origins can be modified from application config



