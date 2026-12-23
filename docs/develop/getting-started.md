# Getting Started

_This page describes the steps required to set up and run the project locally._

## Prerequisites

_Install the required software before starting development._

- Java
- Node.js
- Maven
- Podman or Docker
- Git
-

## Clone the Repository

```bash
git clone https://github.com/it-at-m/foerdermittel.git
cd foerdermittel
```

## Install Dependencies

_Install all required project dependencies._

### Backend

```bash
mvn clean install
```

### Frontend

```bash
npm install
```
## Start the local development stack

**The local development stack consists of.**

- Keycloak
- PostgreSQL
- pgAdmin
- API Gateway

**Start the stack from the `stack` directory:**

```bash
podman compose up -d
```

## Run the Application

_Describe how to start the applications for local development._

### Backend

Compile the backend:
```bash
mvn clean compile
```
Start the FoerdermittelBackendApplication main class from your IDE.
Start FoerdermittelBackendApplication

Generate the OpenAPI specification:
```bash
mvn sprindoc-openapi:generate
```

### Frontend

Download the OpenAPI JAR:
```bash
./download-openapi-jar.sh 
```
Run the frontend pre-build:
```bash
npm run pre-build
```
Start the frontend development server:
```bash
npm run dev
```

### Local services and ports

| Service               | Default port |
| --------------------- | :----------: |
| \<Frontend(Link)\>    |  \<Port-1\>  |
| \<API Gateway(Link)\> |  :8083  |
| \<Backend (Link)\>    |  :8086  |
| \<Keykloak (http://keycloak:8100)\>   |  :8100 |
| \<pgAdmin (http://localhost:5432/postgres)\>    |  :5050  |

## Application Profiles

| Profilename | Description          |
| ----------- | -------------------- |
| local       | _<\Provides a local development configuration with PostgreSQL integration, Flyway migrations, Keycloak authentication, enabled Swagger UI, detailed logging, and health monitoring._ |

## Default User

| Profilename | Password      | Description         |
| ----------- | ------------- | ------------------- |
| fmad        | foerdermittel | _Admin - Role, write/read/edit |
| fmsb        | foerdermittel | _Role Sachbearbeitung, read_ |

