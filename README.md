# FinTrack

![Account Creation Page](images/Account_creation_page.png)

A full-stack personal finance management application built with Spring Boot and React. Track transactions, manage budgets, monitor recurring payments, generate financial reports, and store receipts/invoices.

## Tech Stack

### Backend
- **Java 21** / **Spring Boot 4.2.0**
- **MongoDB** with Spring Data MongoDB
- **Spring Security** with JWT authentication
- **MongoDB GridFS** for file storage
- **iText 7** for PDF report generation
- **Apache Commons CSV** for CSV export
- **Springdoc OpenAPI** for API documentation
- **AspectJ** for cross-cutting concerns (logging, auditing, execution time)

### Frontend
- **React 19** with **Vite 8**
- **Redux Toolkit** for state management
- **React Router 7** for navigation
- **React Hook Form** with **Yup**/**Zod** validation
- **Recharts** for data visualization
- **Lucide React** icons
- **Sonner** for toast notifications
- Custom CSS with CSS variables (design system)

## Features

- **Authentication** — JWT-based login/register with refresh tokens
- **Dashboard** — Financial overview with charts and summaries
- **Transactions** — CRUD with filtering, pagination, and search
- **Categories** — Custom income/expense categories
- **Budgets** — Budget tracking with alerts
- **Recurring Payments** — Manage subscriptions and bills
- **Currency** — Multi-currency support with exchange rates
- **Reports** — PDF/CSV reports (custom date range, monthly, yearly)
- **Documents** — Upload receipts/invoices linked to transactions
- **Profile** — Account settings, 2FA toggle, password change, account deletion

## Project Structure

```
fintrack/
├── fintrack/                 # Spring Boot backend
│   ├── src/main/java/com/fintrack/
│   │   ├── auth/             # Authentication & JWT
│   │   ├── user/             # User profile management
│   │   ├── transaction/      # Transaction CRUD
│   │   ├── category/         # Category management
│   │   ├── budget/           # Budget tracking
│   │   ├── recurring/        # Recurring payments
│   │   ├── currency/         # Exchange rates & conversion
│   │   ├── report/           # PDF/CSV report generation
│   │   ├── file/             # GridFS file storage
│   │   ├── dashboard/        # Dashboard aggregates
│   │   ├── config/           # Config classes
│   │   ├── security/         # Security config
│   │   ├── audit/            # Audit logging
│   │   ├── aspect/           # AOP aspects
│   │   ├── validation/       # Custom validators
│   │   └── common/           # Shared utilities
│   └── src/main/resources/
│       ├── application.properties
│       └── rates.txt         # Exchange rate data
│
└── fintrack-frontend/        # React frontend
    ├── src/
    │   ├── components/       # Reusable UI components
    │   ├── contexts/         # React contexts (Auth)
    │   ├── hooks/            # Custom hooks
    │   ├── pages/            # Page components
    │   ├── services/         # API services
    │   ├── styles/           # Global styles & variables
    │   └── utils/            # Utilities
    └── package.json
```

## Getting Started

### Prerequisites
- **Java 21+** and **Maven** (or use `./mvnw`)
- **Node.js 18+** and **npm**
- **MongoDB** running locally or remotely

### Backend
```bash
cd fintrack
./mvnw spring-boot:run
```
Server starts at `http://localhost:8080`

### Frontend
```bash
cd fintrack-frontend
npm install
npm run dev
```
App runs at `http://localhost:5173` (proxies API calls to backend)

## Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `MONGODB_URI` | MongoDB connection string | `mongodb://localhost:27017` |
| `MONGODB_DATABASE` | Database name | `fintrack_db` |
| `JWT_SECRET` | JWT signing key (min 32 chars) | *required* |
| `JWT_ACCESS_EXPIRATION` | Access token TTL (ms) | `900000` (15 min) |
| `JWT_REFRESH_EXPIRATION` | Refresh token TTL (ms) | `604800000` (7 days) |
| `SERVER_PORT` | Backend port | `8080` |

## API Documentation

Swagger UI available at `http://localhost:8080/swagger-ui.html`

## Scripts

### Backend
```bash
./mvnw compile           # Compile
./mvnw test              # Run tests
./mvnw spring-boot:run   # Run dev server
./mvnw clean package     # Build JAR
```

### Frontend
```bash
npm run dev        # Dev server
npm run build      # Production build
npm run lint       # ESLint
npm run lint:fix   # Auto-fix lint
npm run format     # Prettier format
npm run preview    # Preview production build
```

## Key Dependencies

| Purpose | Backend | Frontend |
|---------|---------|----------|
| HTTP Client | Spring Web MVC | Axios |
| Auth | Spring Security + JWT | Custom AuthContext |
| Database | Spring Data MongoDB | — |
| Forms/Validation | Bean Validation | React Hook Form + Yup/Zod |
| Charts | — | Recharts |
| PDF | iText 7 | — |
| CSV | Commons CSV | — |
| Icons | — | Lucide React |
| Notifications | — | Sonner |
| State Management | — | Redux Toolkit |

## Security

- Passwords hashed with BCrypt
- JWT access/refresh token rotation
- CORS configured for frontend origin
- Rate limiting on auth endpoints
- Input validation on all endpoints
- Secure headers (CSP, HSTS, etc.)

## License
