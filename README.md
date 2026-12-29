# BILLING SYSTEM USING SPRING BOOT

A Billing System developed using Spring Boot to manage billing operations, generate invoices, and maintain customer and transaction records efficiently.

## Quick Start (Run with Docker)

Requires **Docker Desktop** installed and running. No local Java or Maven needed.

If you already have the project locally (e.g. your machine):
```powershell
cd C:\xampp\htdocs\BillingSystem-SpringBoot
docker compose up --build -d
```

Or clone from GitHub first:
```powershell
git clone https://github.com/leevadangol/BILLING-SYSTEM-USING-SPRINGBOOT.git
cd BILLING-SYSTEM-USING-SPRINGBOOT
docker compose up --build -d
```

Open **http://localhost:8080** in your browser.

To stop the app and database:
```powershell
docker compose down
```

## Features
- Login / Logout using Spring Security
- Home Dashboard
- Add Items
- Update Items
- Delete Items with confirmation
- Product Report with total count
- Input validation for product details
- MySQL database integration

## Technologies Used
- Java (JDK 17 or newer)
- Spring Boot
- Spring Security
- Thymeleaf
- MySQL
- Maven
- HTML, CSS

## Requirements
- JDK 17 or newer
- Maven 3.8+
- MySQL 8 (XAMPP MySQL also works)

## Default Login
- Username: `admin`
- Password: `admin123`

## How to Run

1. Start MySQL using XAMPP.
2. Open the project in your IDE.
3. Configure your MySQL credentials in `src/main/resources/application.properties`.
4. Run the application:

```bash
mvn spring-boot:run
```

5. Open your browser and visit:

`http://localhost:8080`

## Run with Docker

### Option 1: App + MySQL together (recommended, one command)

Requires Docker Desktop installed and running:

```powershell
cd C:\xampp\htdocs\BillingSystem-SpringBoot
docker compose up --build -d
```

- App: `http://localhost:8080`
- MySQL runs in its own container (exposed on host port `3307` so it won't clash with XAMPP MySQL on `3306`).
- On first startup MySQL automatically runs `database/billing_system.sql` (creates `admin` / `admin123`), and the app also creates `leeva` / `1234567`.
- To stop: `docker compose down` (add `-v` to also delete database data).

### Option 2: Dockerfile only (standalone container)

Using the built-in H2 in-memory database (no MySQL needed):

```bash
docker build -t billing-system .
docker run -d -p 8080:8080 -e SPRING_PROFILES_ACTIVE=h2 --name billing-app billing-system
```

Using your existing XAMPP MySQL on Windows (XAMPP MySQL must allow root connections):

```bash
docker run -d -p 8080:8080 --name billing-app \
  -e SPRING_DATASOURCE_URL="jdbc:mysql://host.docker.internal:3306/billing_system?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC" \
  -e SPRING_DATASOURCE_USERNAME=root \
  -e SPRING_DATASOURCE_PASSWORD= \
  billing-system
```

(If XAMPP MySQL has a root password, pass it via `-e SPRING_DATASOURCE_PASSWORD=yourpassword`.)

## Project Pages

| URL | Purpose |
|---|---|
| `/login` | Login |
| `/home` | Dashboard |
| `/items/add` | Add Product |
| `/items/update` | Update Product |
| `/items/delete` | Delete Product |
| `/report` | Product Report |

## Project Status
Currently in development.

## Future Improvements
- Invoice generation
- Customer management
- Improved security
- Additional billing reports