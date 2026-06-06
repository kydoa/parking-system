# Parking System (Estacionamento)

![Java](https://img.shields.io/badge/Java-21-blue)
![Maven](https://img.shields.io/badge/Maven-3.x-C71A36)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-6DB33F)
![Vaadin](https://img.shields.io/badge/Vaadin-24.x-00B4F0)

This repository contains a Java-based parking management application used as a course project and demonstration. The main application is located in the [EstacionamentoPUCRS](EstacionamentoPUCRS) module and provides a Vaadin web UI, parking business rules, and basic financial reporting.

## What The Project Does

 - Manages vehicle entry and exit in the parking lot.
 - Tracks parking occupancy and availability.
 - Registers and updates customers by profile (role-based billing and permissions).
 - Applies billing rules and generates simple financial summaries.
 - Stores usage history for reporting and auditing.

## Why This Project Is Useful

 - Foundation for Java + Vaadin course projects and demonstrations.
 - Modular layout separating backend, frontend, and generated resources.
 - Example of domain modeling and simple persistence appropriate for classroom use.

## Repository Structure

- [EstacionamentoPUCRS](EstacionamentoPUCRS): main application (Spring Boot + Vaadin).
- [create-project.sh](create-project.sh): script to generate a basic Maven/Java project.
- [create-vaadin-project.sh](create-vaadin-project.sh): script to generate a Maven/Spring Boot/Vaadin project.

## How To Get Started

### Prerequisites

- Java 21
- Maven 3.9+

### 1) Clone And Enter The Main Project

```bash
git clone https://github.com/kydoa/parking-system.git
cd parking-system/EstacionamentoPUCRS
```

### 2) Build

```bash
mvn clean install
```

### 3) Run

```bash
mvn spring-boot:run
```

Application available at:

- http://localhost:8080

### Quick Usage Example

1. Open the Home screen and go to Clientes to register a customer.
2. Go to Estacionamento to register a vehicle entry or exit.
3. Check Financeiro and Gerencial for revenue and reporting views.

## Scripts To Create New Projects

### Basic Java Project

```bash
chmod +x create-project.sh
./create-project.sh com.example my-project
```

### Vaadin + Spring Boot Project

```bash
chmod +x create-vaadin-project.sh
./create-vaadin-project.sh com.example my-project
```

## Where To Get Help

- Read the main module guide: [EstacionamentoPUCRS/README.md](EstacionamentoPUCRS/README.md).
- Check the official documentation:
	- Spring Boot: https://docs.spring.io/spring-boot/docs/current/reference/html/
	- Vaadin: https://vaadin.com/docs

## Maintainers And Contributions

Maintainer:

- [@kydoa](https://github.com/kydoa)
