# FinTrack

<p align="center">
  <img src="./images/dashboard-1.png" alt="FinTrack dashboard with income, expense, and category charts" width="100%">
</p>

FinTrack is a full-stack personal finance application for recording income and expenses, tracking budgets and recurring payments, reviewing financial trends, and managing transaction documents.

<p align="center">
  <a href="https://github.com/Chennuhunaysubhash/FinTrack-Full-Stack"><strong>Click here to explore the source code and implementation logic</strong></a>
</p>

<p align="center">
  <a href="./docs/FinTrack-Project-Showcase.pdf"><strong>Download the LinkedIn-ready project showcase (PDF)</strong></a>
  ·
  <a href="./docs/FinTrack-Project-Showcase.html">View the editable HTML source</a>
</p>

## Demo video

Watch a walkthrough of FinTrack's key features — dashboard charts, transactions, budgets, recurring payments, currency conversion, reports, and file uploads:

<p align="center">
  <video src="https://github.com/user-attachments/assets/e27f348b-2862-4373-855b-45a1b2f8511d" controls width="100%" style="border-radius: 8px;">
    Your browser does not support the video tag.
  </video>
</p>

## Features

### Dashboard and financial visualizations

The dashboard combines summary figures, charts, budget progress, and a recent-transaction table:

- **Summary cards** show total income, total expenses, net cash flow, and savings rate for the selected date range.
- **Income vs. expenses bar chart** compares monthly totals.
- **Expenses by category pie chart** shows how expenses are divided between categories.
- **Cash flow line chart** compares monthly income, expenses, and net cash flow.
- **Budget utilization** displays progress bars and status colors for budgets in the current period.
- **Recent transactions table** shows each transaction's date, description, category, type, and amount.
- Select a one-, three-, six-, or twelve-month period to reload the dashboard data.

The charts visualize **aggregated totals**, not individual transaction records. For individual transaction details, use the Recent Transactions table or the Transactions page.

#### How the dashboard charts work

1. The dashboard component requests summary, monthly trend, category expense, budget utilization, and recent transaction data through the frontend dashboard API module.
2. The frontend sends those requests concurrently to the Spring Boot `/api/dashboard` endpoints using Axios. The selected period is passed as date or month parameters.
3. The backend identifies the signed-in user from the JWT, loads that user's transaction and budget data from MongoDB, and computes the totals and groupings returned by the dashboard endpoints.
4. The frontend stores each response in React state and passes the resulting arrays to Recharts:
   - `BarChart` displays monthly income and expense totals.
   - `PieChart` displays expense totals grouped by category.
   - `LineChart` displays monthly income, expenses, and net cash flow.
5. Custom tooltips and currency formatters make chart values readable. Loading, error, and empty-data states are shown when data is being fetched or is unavailable.

The implementation is split across:

- `fintrack-frontend/src/pages/Dashboard.jsx` — period selection, data loading, chart rendering, budget progress, and recent transaction details.
- `fintrack-frontend/src/api/dashboardApi.js` — Axios calls for each dashboard endpoint.
- `fintrack/src/main/java/com/fintrack/dashboard/controller/DashboardController.java` — REST endpoints and request parameters.
- `fintrack/src/main/java/com/fintrack/dashboard/service/DashboardService.java` — user-scoped calculations and response data.

### Transactions

- Create, view, update, and delete income and expense records.
- Record amount, currency, category, description, payment method, and date.
- Search by description and browse results with pagination.
- Filter transactions using available type, category, and date fields.
- Transaction queries are scoped to the authenticated user.

### Categories and budgets

- Create, edit, list, and delete personal categories; built-in system categories are also available.
- Create budgets for a category and period, then update or remove them.
- Review spent amount, remaining amount, and utilization percentage.
- Budget status progresses through on-track, approaching (80%), warning (90%), and exceeded (100%) thresholds.

### Recurring payments

- Create, edit, pause, resume, and delete recurring payment definitions.
- Set an amount, currency, frequency, and next payment date.
- A scheduled backend task checks for due active payments daily. For each due payment it creates an expense transaction, records the occurrence, and advances the next payment date.

### Currency

- View exchange rates and convert an amount between supported currencies.
- The backend seeds its initial exchange-rate data from `fintrack/src/main/resources/rates.txt` when the exchange-rate collection is empty.
- Set a preferred currency in the user profile.

### Reports

- Generate PDF and CSV transaction reports for a custom date range.
- Generate monthly and yearly reports in PDF and CSV formats.
- Reports include financial totals and transaction details; PDF reports also include an expense category breakdown.
- CSV output is generated with Apache Commons CSV.

### Receipt and document files

- Upload, list, download, and delete files, optionally linking a file to one of the user's transactions.
- File content is stored in MongoDB GridFS, with file metadata stored separately.
- The current upload rules allow PDF, JPEG, PNG, GIF, WebP, and plain-text files up to 10 MB.

### Profile and account security

- Update name, preferred currency, and timezone.
- Change password and delete the account.
- The profile includes a two-factor-authentication setting.
- Authentication uses JWT access and refresh tokens. Passwords are hashed with BCrypt.

## Screenshots and sample files

The screenshots below are grouped by feature and can be expanded as needed.

<details>
<summary><strong>Dashboard</strong> — Overview, charts, and recent transactions</summary>
<br>
<table>
  <tr>
    <td align="center" width="50%"><img src="./images/dashboard-1.png" alt="Dashboard summary cards and income and expense charts" width="100%"><br><sub>Summary cards and category breakdown</sub></td>
    <td align="center" width="50%"><img src="./images/dashboard-2.png" alt="Dashboard cash flow trend and recent transaction details" width="100%"><br><sub>Cash flow trend and recent transactions</sub></td>
  </tr>
</table>
</details>

<details>
<summary><strong>Transactions</strong> — Search, filter, and manage entries</summary>
<br>
<p align="center"><img src="./images/transactions.png" alt="Transactions page showing search and filters with transaction rows" width="100%"></p>
</details>

<details>
<summary><strong>Categories</strong> — Built-in and custom categories</summary>
<br>
<table>
  <tr>
    <td align="center" width="50%"><img src="./images/categories.png" alt="Categories page showing system categories" width="100%"><br><sub>System categories</sub></td>
    <td align="center" width="50%"><img src="./images/user-categories.png" alt="Categories page showing custom user categories" width="100%"><br><sub>Your categories</sub></td>
  </tr>
  <tr>
    <td align="center" colspan="2"><img src="./images/edit_categories.png" alt="Edit category dialog" width="70%"><br><sub>Edit a category</sub></td>
  </tr>
</table>
</details>

<details>
<summary><strong>Budgets</strong> — Utilization, creation, and editing</summary>
<br>
<table>
  <tr>
    <td align="center" width="50%"><img src="./images/Budgets.png" alt="Budgets page with spending totals and utilization progress" width="100%"><br><sub>Budget overview</sub></td>
    <td align="center" width="50%"><img src="./images/add_budget.png" alt="Add budget dialog" width="100%"><br><sub>Create a budget</sub></td>
  </tr>
  <tr>
    <td align="center" colspan="2"><img src="./images/edit_budgets.png" alt="Edit budget dialog" width="70%"><br><sub>Edit a budget</sub></td>
  </tr>
</table>
</details>

<details>
<summary><strong>Recurring payments</strong> — Payment schedule management</summary>
<br>
<table>
  <tr>
    <td align="center" width="50%"><img src="./images/recurring-payments.png" alt="Recurring payments list" width="100%"><br><sub>Payment list</sub></td>
    <td align="center" width="50%"><img src="./images/add_recurring_payments.png" alt="Add recurring payment dialog" width="100%"><br><sub>Create a recurring payment</sub></td>
  </tr>
  <tr>
    <td align="center" colspan="2"><img src="./images/edit_recurring_payments.png" alt="Edit recurring payment dialog" width="70%"><br><sub>Edit a recurring payment</sub></td>
  </tr>
</table>
</details>

<details>
<summary><strong>Currency</strong> — Converter and exchange rates</summary>
<br>
<p align="center"><img src="./images/Currency.png" alt="Currency converter and exchange rates table" width="100%"></p>
</details>

<details>
<summary><strong>Reports</strong> — Custom, monthly, and yearly exports</summary>
<br>
<table>
  <tr>
    <td align="center" width="50%"><img src="./images/reports.png" alt="Reports page with custom date range, monthly, and yearly report options" width="100%"><br><sub>Report options</sub></td>
    <td align="center" width="50%"><img src="./images/monthly-custom-year-reports.png" alt="Report date range and period options" width="100%"><br><sub>Choose a report period</sub></td>
  </tr>
  <tr>
    <td align="center" colspan="2"><img src="./images/reports-1.png" alt="Completed report download in the browser" width="100%"><br><sub>Example report download</sub></td>
  </tr>
</table>
</details>

<details>
<summary><strong>Files</strong> — Upload and manage transaction documents</summary>
<br>
<p align="center"><img src="./images/files.png" alt="Files page with upload area and document list" width="100%"></p>

The repository includes sample report outputs that can be used to try the Files upload flow. PDF is an accepted upload type; CSV files are included as report-export examples and are not accepted by the current upload type allowlist.

| Sample file | Type | Example use |
|---|---|---|
| [Custom-range PDF report](./images/fintrack-report-2026-11-19-to-2026-12-19.pdf) | PDF | Upload/download test document |
| [Sample PDF report A](./images/report-da8cb682-e1b2-4cf2-b656-7d03c719b565.pdf) | PDF | Additional PDF upload fixture |
| [Sample PDF report B](./images/report-e7e59a36-f276-4cd1-9c57-a23e99ba7cce.pdf) | PDF | Additional PDF upload fixture |
| [Custom-range CSV export](./images/fintrack-report-2026-11-19-to-2026-12-19.csv) | CSV | Report export example |
| [Monthly CSV export](./images/fintrack-monthly-2026-12.csv) | CSV | Report export example |
| [Yearly CSV export](./images/fintrack-yearly-2026.csv) | CSV | Report export example |
</details>

<details>
<summary><strong>Profile</strong> — Personal information and account settings</summary>
<br>
<p align="center"><img src="./images/profiles.png" alt="Profile page with personal information and account security settings" width="100%"></p>
</details>

<details>
<summary><strong>Authentication</strong> — Login and registration</summary>
<br>
<table>
  <tr>
    <td align="center" width="50%"><img src="./images/login.png" alt="FinTrack login page" width="100%"><br><sub>Sign in</sub></td>
    <td align="center" width="50%"><img src="./images/register.png" alt="FinTrack registration page" width="100%"><br><sub>Create an account</sub></td>
  </tr>
  <tr>
    <td align="center" colspan="2"><img src="./images/Account_creation_page.png" alt="Account creation page" width="70%"><br><sub>Account creation</sub></td>
  </tr>
</table>
</details>

<details>
<summary><strong>Mobile layouts</strong> — Responsive dashboard and navigation</summary>
<br>
<table>
  <tr>
    <td align="center" width="50%"><img src="./images/mobile_view.png" alt="FinTrack dashboard displayed in a mobile viewport" width="100%"><br><sub>Mobile dashboard</sub></td>
    <td align="center" width="50%"><img src="./images/mobile_view1.png" alt="FinTrack categories page in a mobile viewport" width="100%"><br><sub>Mobile navigation and categories</sub></td>
  </tr>
</table>
</details>

> Before publishing screenshots or sample reports publicly, confirm that they contain only demo data and no personal information.

## Technology and tools used

### Backend

| Tool | Purpose |
|---|---|
| Java 21 and Spring Boot 4.2 | Backend application and REST APIs |
| Spring Web MVC | HTTP controllers and API routing |
| Spring Data MongoDB | MongoDB documents and repository access |
| MongoDB GridFS | Storage for uploaded file contents |
| Spring Security and JJWT | Request authorization and JWT handling |
| Jakarta Bean Validation | Request and domain input validation |
| iText 7 | PDF report generation |
| Apache Commons CSV | CSV report generation |
| Springdoc OpenAPI | Interactive API documentation |
| AspectJ | Logging, auditing, and execution-time cross-cutting concerns |
| Maven / Maven Wrapper | Dependency management, builds, and tests |

### Frontend

| Tool | Purpose |
|---|---|
| React 19 | Page and component UI |
| Vite 8 | Development server and production bundling |
| React Router 7 | Client-side navigation and protected routes |
| React Context and hooks | Authentication and local page state |
| Axios | HTTP requests and JWT request/refresh handling |
| Recharts | Dashboard bar, pie, and line charts |
| Lucide React | Interface icons |
| Custom CSS | Responsive layout, design tokens, and page styling |
| ESLint and Prettier | Linting and formatting |

The current frontend uses React hooks and context for state, and native form elements for its forms. Redux Toolkit and form-validation libraries are present in the dependency manifest but are not currently used by the application source.

## Project structure

```text
FinTrack/
├── fintrack/                         # Spring Boot backend
│   └── src/main/java/com/fintrack/
│       ├── auth/                     # Registration, login, and token operations
│       ├── user/                     # User profile and account operations
│       ├── transaction/              # Transaction CRUD, filtering, and search
│       ├── category/                 # User and system categories
│       ├── budget/                   # Budgets, utilization, and alerts
│       ├── recurring/                # Recurring payments and scheduler
│       ├── currency/                 # Exchange rates and conversion
│       ├── report/                   # PDF and CSV reports
│       ├── file/                     # File metadata and GridFS operations
│       ├── dashboard/                # Dashboard summaries and trends
│       ├── security/                 # JWT filters and security configuration
│       ├── config/                   # Application configuration
│       ├── audit/                    # Audit records
│       ├── aspect/                   # Logging, audit, and timing aspects
│       ├── validation/               # Custom request validators
│       └── common/                   # Shared response types and enums
│
└── fintrack-frontend/                # React/Vite frontend
    └── src/
        ├── api/                      # Axios client and feature API modules
        ├── components/layout/         # Navbar, sidebar, and route guard
        ├── contexts/                 # Authentication context
        ├── hooks/                    # Shared hooks, including toast notifications
        ├── pages/                    # Dashboard and feature pages
        ├── services/                 # Token storage helpers
        └── styles/                   # Shared styles and design tokens
```

## Getting started

### Prerequisites

- Java 21 or later
- Node.js and npm
- MongoDB running locally or remotely

### Configure the backend

The backend reads MongoDB, JWT, and port settings from environment variables. Set `JWT_SECRET` to a unique secret of at least 32 characters outside local development.

| Variable | Description | Default |
|---|---|---|
| `MONGODB_URI` | MongoDB connection string | `mongodb://localhost:27017` |
| `MONGODB_DATABASE` | Database name | `fintrack_db` |
| `JWT_SECRET` | JWT signing secret (use a strong secret of at least 32 characters) | Development fallback in `application.properties`; replace it |
| `JWT_ACCESS_EXPIRATION` | Access-token lifetime in milliseconds | `900000` (15 minutes) |
| `JWT_REFRESH_EXPIRATION` | Refresh-token lifetime in milliseconds | `604800000` (7 days) |
| `SERVER_PORT` | Backend HTTP port | `8080` |

Run the backend from the `fintrack` directory:

```bash
./mvnw spring-boot:run
```

On Windows, use `mvnw.cmd spring-boot:run`. The backend listens on `http://localhost:8080` by default.

### Configure and run the frontend

The frontend defaults to the backend URL `http://localhost:8080`. Set `VITE_API_BASE_URL` when the backend is hosted elsewhere.

```bash
cd fintrack-frontend
npm install
npm run dev
```

The Vite development server normally runs at `http://localhost:5173`. API requests are sent directly to the configured backend URL.

## API documentation

When the backend is running, open Swagger UI at `http://localhost:8080/swagger-ui.html`.

Key API groups include:

| API path | Purpose |
|---|---|
| `/api/auth` | Registration, login, refresh, and logout |
| `/api/transactions` | Transaction CRUD, search, and filtering |
| `/api/dashboard` | Summary, monthly trends, category totals, budgets, and recent transactions |
| `/api/categories` | Personal and system categories |
| `/api/budgets` | Budget CRUD, summary, and alerts |
| `/api/recurring-payments` | Recurring payment management |
| `/api/currency` | Supported currencies, rates, and conversion |
| `/api/reports` | PDF, CSV, monthly, and yearly reports |
| `/api/files` | File upload, download, listing, and deletion |
| `/api/users` | Profile and account management |

## Useful commands

### Backend (run from `fintrack/`)

```bash
./mvnw compile
./mvnw test
./mvnw spring-boot:run
./mvnw clean package
```

### Frontend (run from `fintrack-frontend/`)

```bash
npm run dev
npm run build
npm run lint
npm run format
npm run preview
```

## Connect

| Platform | Profile |
|---|---|
| Docker Hub | [hunayhub97](https://hub.docker.com/u/hunayhub97) |
| GitHub | [Chennuhunaysubhash](https://github.com/Chennuhunaysubhash) |
| LeetCode | [Hunaysubhash_Chennu](https://leetcode.com/u/Hunaysubhash_Chennu/) |
| Portfolio | [chennuhunaysubhash.github.io](https://chennuhunaysubhash.github.io/my-portfolio1/) |
| LinkedIn | [hunaysubhash-chennu](https://www.linkedin.com/in/hunaysubhash-chennu) |
| Email | [hunaysubhashchennu@gmail.com](mailto:hunaysubhashchennu@gmail.com) |
