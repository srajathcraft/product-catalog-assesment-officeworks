# Product Catalogue – Android Assessment

Native Android product catalogue built with Kotlin, Jetpack Compose, MVVM, Hilt and Retrofit. A small Node.js/TypeScript backend proxies Fake Store API and sends product enquiries through a configurable SMTP provider.

## Architecture

```text
Android (Compose)
  -> ViewModel (StateFlow)
  -> ProductRepository
  -> Retrofit / OkHttp
  -> Node.js + Express API
       -> ProductDataSource -> Fake Store API
       -> EmailProvider -> SMTP (Mailpit locally)
```

Android never calls Fake Store API directly.

## Requirements

- Android Studio with Android SDK installed
- JDK 17
- Node.js 20+
- npm
- Docker Desktop (only for local email capture; alternatively configure another SMTP server)

## Run the backend

```bash
cd backend
cp .env.example .env
npm install
npm run dev
```

The API runs at `http://localhost:3000`.

Start local email capture in another terminal:

```bash
cd backend
docker compose up -d mailpit
```

Mailpit UI: http://localhost:8025

The backend SMTP defaults are configured for Mailpit. If you do not start Mailpit, product browsing still works, but enquiry email delivery will fail and the Android app will correctly show an error.

Health check: `GET http://localhost:3000/health`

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
