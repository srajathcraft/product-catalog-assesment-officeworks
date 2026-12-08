# Product Catalogue – Android Assessment

# Product Catalogue

A native Android product catalogue application built with **Kotlin and Jetpack Compose**, backed by a Node.js/Express API.

The application allows users to browse product categories, explore product details, search for products, and submit product enquiries. Enquiry submissions are processed by the backend and delivered through SMTP.

## Features

### Android application

- Browse featured products and product categories.
- Explore products within individual categories.
- View product details, pricing, ratings, and descriptions.
- Search for products across the catalogue.
- Search within a selected category.
- Submit product enquiries through an enquiry form.
- Display loading, error, empty, and success states.
- Smooth screen transitions and Compose-based UI.

### Backend

- Node.js and Express REST API.
- TypeScript implementation.
- Integration with the Fake Store API for product data.
- Product catalogue and category data handling.
- Product enquiry submission endpoint.
- SMTP email delivery using Nodemailer.
- Configurable environment variables.

### Email testing

- Mailpit provides a local SMTP server for development.
- Submitted enquiries can be inspected through the Mailpit web interface without sending real emails.

---

## Technology stack

| Area | Technologies |
|---|---|
| Android | Kotlin, Jetpack Compose, Material 3 |
| Architecture | MVVM, Clean Architecture |
| Dependency Injection | Hilt |
| Networking | Retrofit, OkHttp |
| Asynchronous operations | Kotlin Coroutines, Flow, StateFlow |
| Navigation | Navigation Compose |
| Image loading | Coil |
| Backend | Node.js, Express, TypeScript |
| External API | Fake Store API |
| Email | Nodemailer, SMTP |
| Email testing | Mailpit |
| Build | Gradle, Android Gradle Plugin |

---

## Project structure

```text
product-catalogue/
│
├── android/
│   ├── app/
│   │   └── src/
│   │       └── main/
│   │           ├── java/
│   │           │   └── com/example/productcatalogue/
│   │           │       ├── data/
│   │           │       ├── domain/
│   │           │       ├── di/
│   │           │       └── presentation/
│   │           ├── res/
│   │           └── AndroidManifest.xml
│   ├── gradle/
│   ├── build.gradle.kts
│   ├── settings.gradle.kts
│   └── gradlew
│
├── backend/
│   ├── src/
│   │   ├── server.ts
│   │   └── ...
│   ├── package.json
│   ├── package-lock.json
│   ├── tsconfig.json
│   ├── .env.example
│   └── .env
│
├── README.md
├── DECISIONS.md
├── AI_USAGE.md
└── .gitignore
```

The `.env` file and generated dependencies/build files are local and should not be committed.

---

# Getting started

The Android application and backend must both be running for the complete application flow to work.

## 1. Prerequisites

Install the following tools before starting.

| Requirement | Version / Details |
|---|---|
| Android Studio | Version compatible with the project's Gradle and Android Gradle Plugin |
| JDK | Java 17 |
| Android SDK | SDK versions required by the project Gradle configuration |
| Android device/emulator | Android 7.0 (API 24) or above |
| Node.js | Version 20 or above |
| npm | Installed with Node.js |
| Git | For cloning the repository |
| Mailpit | Local email testing |
| Docker | Optional, for running Mailpit |

The project includes the Gradle wrapper, so a separate Gradle installation is not required.

## 2. Clone the repository

```bash
git clone <https://github.com/srajathcraft/product-catalog-assesment-officeworks >
cd product-catalogue
```

Replace `<REPOSITORY_URL>` with the GitHub repository URL.

## 3. Set up the backend

Open a terminal in the project root and navigate to the backend directory.

```bash
cd backend
```

Install the dependencies:

```bash
npm install
```

Create a local environment file from the example:

**Windows PowerShell:**

```powershell
Copy-Item .env.example .env
```

**macOS / Linux:**

```bash
cp .env.example .env
```

### Configure environment variables

Open `backend/.env` and configure the values.

The project uses the following environment variables:

| Variable | Description |
|---|---|
| `PORT` | Port on which the backend server runs. Default: `3000` |
| `FAKE_STORE_BASE_URL` | Base URL of the Fake Store API |
| `FEATURED_PRODUCT_IDS` | Product IDs used for featured product selection |
| `SALES_EMAIL` | Recipient email address for product enquiries |
| `EMAIL_FROM` | Sender email address |
| `SMTP_HOST` | SMTP server hostname |
| `SMTP_PORT` | SMTP server port |
| `SMTP_SECURE` | Whether secure SMTP is enabled |
| `SMTP_USER` | SMTP authentication username, if required |
| `SMTP_PASS` | SMTP authentication password, if required |

Use the following local development configuration as a reference. Retain the exact variable names and any project-specific values already present in `.env.example`.

```env
PORT=3000
FAKE_STORE_BASE_URL=https://fakestoreapi.com
FEATURED_PRODUCT_IDS=1,2,3,4,5

SALES_EMAIL=sales@example.com
EMAIL_FROM=Product Catalogue <no-reply@example.com>

SMTP_HOST=localhost
SMTP_PORT=1025
SMTP_SECURE=false
SMTP_USER=
SMTP_PASS=
```

For local Mailpit testing, the SMTP host should point to the machine running Mailpit, and the SMTP port should match its configuration.

**Important:** Never commit `.env` or put real SMTP credentials in source control.

## 4. Start Mailpit

Mailpit acts as a local SMTP server and captures outgoing emails for development and testing.

### Option A: Run using Docker

If Docker is installed, execute:

```bash
docker run -d \
  --name mailpit \
  -p 1025:1025 \
  -p 8025:8025 \
  axllent/mailpit
```

For Windows PowerShell, the command can also be run on one line:

```powershell
docker run -d --name mailpit -p 1025:1025 -p 8025:8025 axllent/mailpit
```

This exposes:

- SMTP server: `localhost:1025`
- Mailpit web interface: `http://localhost:8025`

If the container already exists, start it with:

```bash
docker start mailpit
```

### Option B: Run an installed Mailpit instance

If Mailpit is already installed locally, start it using:

```bash
mailpit
```

Ensure that its SMTP port matches `SMTP_PORT` in the backend `.env` file.

Open the Mailpit web interface:

**http://localhost:8025**

Keep Mailpit running while testing enquiry submissions.

## 5. Start the backend server

Open a terminal in the `backend` directory.

Run:

in-case admin isn't having direct access then use **npm.cmd** instead of **npm**

```bash
npm run dev
```

The development server starts using the project's configured development script.

The default backend address is:

```text
http://localhost:3000
```

Verify that the backend is running by opening:

```text
http://localhost:3000/health
```

Expected response:

```json
{
  "status": "ok"
}
```

Keep this terminal running while using the Android application.

---

# Android application setup

## 6. Open the Android project

1. Launch Android Studio.
2. Select **Open**.
3. Navigate to the cloned repository.
4. Select the `android` directory, not the repository root.
5. Allow Android Studio to sync the Gradle project.
6. Install any missing Android SDK components requested by Android Studio.

The project uses Java 17 and its included Gradle wrapper.

## 7. Configure the backend URL

The Android application communicates with the locally running backend.

The base URL depends on where the Android application is running.

### Android Emulator

For the standard Android Emulator, use:

```text
http://10.0.2.2:3000/
```

`10.0.2.2` is the Android Emulator's special address for accessing the host computer's localhost.

### Physical Android device

For a physical Android device:

1. Connect your phone and computer to the same Wi-Fi network.
2. Find your computer's local IPv4 address.

   On Windows:

   ```powershell
   ipconfig
   ```

3. Locate the active Wi-Fi adapter's IPv4 address.
4. Update the Android backend base URL to use that address.

   Example:

   ```text
   http://192.168.1.10:3000/
   ```

   Replace the example IP with your computer's actual local IPv4 address.

5. Ensure Windows Firewall allows the backend to accept connections on port `3000`.

Do not use `localhost` or `127.0.0.1` as the backend address on a physical Android device. Those addresses refer to the phone itself.

**Note:** Configure the URL in the existing Android `BASE_URL` configuration. Do not commit a personal computer's LAN IP address into the repository.

## 8. Run the Android application

1. Start the Mailpit server.
2. Start the backend using `npm run dev`.
3. Verify that the backend health endpoint responds successfully.
4. Open the Android project in Android Studio.
5. Select an Android emulator or connect a physical Android device.
6. Select the `app` run configuration.
7. Click **Run**.

The application should now be able to retrieve catalogue data from the backend.

---

# End-to-end application flow

## 9. Test the application

Follow these steps to verify the main application functionality.

### Product catalogue

1. Launch the application.
2. Verify that the home screen loads.
3. Check that featured products and product categories are displayed.
4. Select a category.
5. Verify that category-specific products are displayed.

### Product details

1. Select a product from the home screen or category screen.
2. Verify that the product details screen opens.
3. Check the product image, title, price, rating, and description.

### Search

1. Enter a search term in the home screen search field.
2. Submit the search.
3. Verify that matching products are displayed.
4. Navigate to a category and try category-specific search.
5. Clear the search and verify that the original category products are displayed again.

### Product enquiry and email delivery

1. Open any product's details screen.
2. Select **Enquire**.
3. Enter a name, valid email address, and message.
4. Submit the enquiry.
5. Verify that the application displays the success state.
6. Open the Mailpit interface:

   `http://localhost:8025`

7. Verify that the enquiry email has been captured.
8. Open the email and inspect the submitted enquiry details.

This verifies the complete flow:

```text
Android Application
        |
        | Submit product enquiry
        v
Node.js / Express Backend
        |
        | Process enquiry
        v
Nodemailer
        |
        | SMTP
        v
Mailpit
        |
        v
Mailpit Web Interface
```

---

# Build instructions

## 10. Build the Android application

From the repository root:

**Windows PowerShell:**

```powershell
cd android
.\gradlew.bat :app:assembleDebug
```

The generated debug APK is located at:

```text
android/app/build/outputs/apk/debug/app-debug.apk
```

## 11. Backend development

From the backend directory:

```bash
npm run dev
```

The backend development command uses the project's configured TypeScript development runner.

---

# Troubleshooting

## Android application cannot connect to the backend

Check the following:

- Confirm that the backend server is running.
- Verify that `http://localhost:3000/health` responds on the computer.
- Use `http://10.0.2.2:3000/` for the standard Android Emulator.
- Use the computer's LAN IPv4 address for a physical device.
- Ensure both devices are connected to the same network.
- Check Windows Firewall settings.
- Confirm that the configured Android base URL uses the correct port.

## Backend fails to start

Check the following:

- Node.js 20 or above is installed.
- Run `node -v` and `npm -v` to verify installation.
- Run `npm install` inside the `backend` directory.
- Ensure the local `.env` file exists.
- Check that the required environment variables are configured.
- Ensure port `3000` is not already being used by another process.

## Enquiry email is not received

Check the following:

- Confirm that Mailpit is running.
- Verify that the SMTP host and port match the Mailpit configuration.
- Ensure `SMTP_SECURE=false` for the local Mailpit SMTP setup.
- Confirm that the backend is configured with the correct `SALES_EMAIL`.
- Check the backend terminal for SMTP or email delivery errors.
- Open `http://localhost:8025` to inspect captured messages.

## Gradle sync or build failure

- Confirm that Java 17 is configured as the Gradle JDK.
- Install the Android SDK versions requested by the project.
- Check that Gradle dependencies can be downloaded.
- Sync the project again and inspect the first actual build error.

---

# Important notes

- The backend must be running for the Android application to retrieve catalogue data and submit enquiries.
- Mailpit is intended for local development and email testing.
- The Fake Store API is an external dependency; catalogue requests require internet connectivity.
- Local backend URLs are intended for development, not production deployment.
- Do not commit `.env`, SMTP credentials, local machine IP addresses, or `local.properties`.
- The `.env.example` file documents the environment configuration required to run the backend.

---

# License

This project was developed as an Android application assessment.

## Run Android

1. Open `android/` in Android Studio.
2. Allow Gradle sync and install the Android SDK requested by the project.
3. Run the `app` configuration on an Android Emulator.
4. The default debug base URL is `http://10.0.2.2:3000/`, which reaches the host machine from the emulator.

For a physical device, change `BASE_URL` in `android/app/build.gradle.kts` to your computer's LAN IP, ensure both devices are on the same network, and allow inbound connections to port 3000.

The local backend uses HTTP for development only. Do not use cleartext traffic in production.

## API

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/health` | Health check |
| GET | `/api/products/featured` | Five configured featured products |
| GET | `/api/categories` | Product categories |
| GET | `/api/categories/:category/products` | Category featured + additional products |
| GET | `/api/products?search=...&category=...` | Search, optionally category-scoped |
| GET | `/api/products/:id` | Product details |
| POST | `/api/products/:id/enquiries` | Validate enquiry and send email |

## Assumptions

- The first five Fake Store product IDs are configured as the initial featured products. This is configuration for the proof of concept, not an admin feature.
- A category displays up to five products sorted by rating in its `featured` group; remaining products appear in `products`.
- Search matches product title and description, case-insensitively. On Home it searches the catalogue; on Category it is scoped to the current category.
- An enquiry requires name, valid email and message. Email is sent to `SALES_EMAIL`; customer email is set as `replyTo`.
- Thank You is shown only after the backend reports successful email submission. SMTP failure returns an error so the customer can retry.
- No product database is introduced because the acceptance criteria use an external product source and do not require product administration or enquiry history.

## Design decisions and future evolution

See [DECISIONS.md](DECISIONS.md).

## Tests

Backend tests:

```bash
cd backend
npm test
```

Android unit tests can be run from Android Studio or:

```bash
cd android
./gradlew test
```

## Security notes

- Never commit `.env`, SMTP credentials, signing keys or other secrets.
- `.env.example` contains placeholders only.
- Configure production HTTPS and disable cleartext traffic.
- Add production rate limiting, structured logging, monitoring and abuse protection before launch.
- Do not log enquiry bodies or customer email addresses.


## Backend Setup

The backend is built using **Node.js, Express, and TypeScript**. It retrieves product information from the Fake Store API and handles product enquiries through SMTP email.

### Prerequisites

- Node.js (LTS recommended)
- npm
- Mailpit for local email testing

### 1. Navigate to the Backend Directory

```bash
cd backend
```

### 2. Install Dependencies

```bash
npm install
```

### 3. Configure Environment Variables

Create a local `.env` file using the provided example configuration.

**Windows PowerShell:**

```powershell
Copy-Item .env.example .env
```

**macOS/Linux:**

```bash
cp .env.example .env
```

The `.env.example` file contains the following configuration:

| Variable | Default Value | Description |
|---|---|---|
| `PORT` | `3000` | Backend server port |
| `FAKE_STORE_BASE_URL` | `https://fakestoreapi.com` | External product API base URL |
| `FEATURED_PRODUCT_IDS` | `1,2,3,4,5` | Product IDs displayed in the featured section |
| `SALES_EMAIL` | `sales@example.com` | Recipient email address for product enquiries |
| `EMAIL_FROM` | `Product Catalogue <catalogue@example.com>` | Sender name and email address |
| `SMTP_HOST` | `localhost` | SMTP server hostname |
| `SMTP_PORT` | `1025` | SMTP server port |
| `SMTP_SECURE` | `false` | Whether to use a secure SMTP connection |
| `SMTP_USER` | Empty | SMTP authentication username, if required |
| `SMTP_PASS` | Empty | SMTP authentication password, if required |

Update the email and SMTP settings according to your local environment. The featured product IDs can remain unchanged.

**Note:** The `.env` file is local configuration and should not be committed to Git.

### 4. Start Mailpit

Mailpit is used as a local SMTP server to capture outgoing enquiry emails during development without sending actual emails.

If you have Docker installed, start Mailpit using:

```bash
docker run -d --name mailpit -p 1025:1025 -p 8025:8025 axllent/mailpit
```

Mailpit configuration:

- SMTP host: `localhost`
- SMTP port: `1025`
- Web interface: `http://localhost:8025`

Open the Mailpit web interface to view emails generated by the application.

If the Mailpit container already exists, start it with:

```bash
docker start mailpit
```

### 5. Run the Backend

Start the backend in development mode:

```bash
npm run dev
```

The API server starts on:

```text
http://localhost:3000
```

The server listens on all network interfaces, allowing an Android emulator or a device on the same network to access it.

### 6. Verify Backend Availability

Open the following URL in your browser:

```text
http://localhost:3000/health
```

Expected response:

```json
{
  "status": "ok"
}
```

### 7. Backend Commands

| Command | Description |
|---|---|
| `npm install` | Install backend dependencies |
| `npm run dev` | Start development server with automatic restart |
| `npm run build` | Compile TypeScript into the `dist` directory |
| `npm start` | Start the compiled production server |
| `npm test` | Run backend tests |

To build and start the production version:

```bash
npm run build
npm start
```

### Backend Architecture

The backend follows a service-provider structure:

- **Routes:** Handle incoming HTTP requests.
- **Services:** Handle product and enquiry business logic.
- **Product Data Source:** Retrieves product information from the Fake Store API.
- **Email Provider:** Sends product enquiry emails through SMTP.
- **Express Server:** Configures middleware, routes, health checks, and error handling.
