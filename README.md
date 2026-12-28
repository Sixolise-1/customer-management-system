# Customer Management System

A full-stack customer management web application with an analytics insights dashboard, built with **Java 21 / Spring Boot**, **React (Vite)**, and **PostgreSQL**.

## Live Demo

- **Frontend:** https://customer-management-system-0wsr.netlify.app
- **Backend API:** https://customer-management-system-fmvz.onrender.com/api/v1/customers

> Note: The backend is hosted on Render's free tier and may take 30–60 seconds to wake up after inactivity.

## Features

- Create, read, update, and delete customers
- Server-side pagination, sorting, and last-name search
- Input validation with structured field-level error responses (`400`)
- Duplicate email protection (`409 Conflict`) and consistent not-found handling (`404`)
- **Customer Insights dashboard** with KPI cards, status breakdown chart, and top companies chart
- Automatic demo data seeding on first startup (skipped in `prod` profile)
- Automated tests: Mockito service unit tests and `@WebMvcTest` controller slice tests
- Fully containerized with a multi-stage `Dockerfile` and `docker-compose.yml`

## Tech Stack

| Layer | Technology |
|---|---|
| Backend | Java 21, Spring Boot 4.2, Spring Data JPA, Hibernate, Bean Validation |
| Database | PostgreSQL 18 (Docker locally, Neon in production) |
| Frontend | React, Vite, Bootstrap 5, Bootstrap Icons, Recharts, Axios |
| Testing | JUnit 5, Mockito, MockMvc (`@WebMvcTest`) |
| DevOps | Docker, Docker Compose, Render (backend), Netlify (frontend), GitHub |

## Architecture

```text
Browser (React + Vite on Netlify)
        │  HTTPS / REST JSON
        ▼
Spring Boot REST API (Docker on Render)
        │  JDBC (SSL)
        ▼
PostgreSQL (Neon / Docker Compose)