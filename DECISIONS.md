# Decisions and assumptions

## Acceptance-criteria assumptions

1. The Home screen contains a search bar, category links and five featured products.
2. The Category screen contains a search bar, the selected category title, up to five top-rated products and the remaining products.
3. Search from Home searches the whole catalogue. Search from Category adds a category filter. Both use the same backend endpoint.
4. Search is an interaction within Home/Category, not a separate navigation destination.
5. Enquiry is opened from Product Details in a modal bottom sheet. Thank You is an inline confirmation state, not a separate destination.
6. Featured products are initially configured by product IDs `[1,2,3,4,5]`. A real product would use an admin-managed list or database.
7. Category featured products are the five highest-rated products in that category (or fewer if fewer exist).
8. Search matches title and description, case-insensitively.
9. SMTP delivery is considered successful only when the configured SMTP provider accepts the message.

## Requirements simplified or deferred

- No authentication, admin portal, cart, checkout, payments or order management: not requested.
- No database: Fake Store API is the initial source and enquiries are emailed. Persisted enquiry history can be added later if required.
- No search engine: in-memory filtering is sufficient for the small Fake Store dataset.
- Mailpit is used for local email testing; a production email provider can be added behind `EmailProvider`.
- No offline cache: not required by the acceptance criteria.

## How the design can evolve

- Replace `FakeStoreDataSource` with another `ProductDataSource` implementation without changing route contracts or Android UI.
- Replace SMTP with AWS SES by implementing `EmailProvider`.
- Introduce a database and admin-managed featured products behind `ProductService`.
- Add pagination, caching, rate limiting, authentication, observability and API versioning as usage grows.
- Keep Android dependent on the backend contract rather than the external Fake Store response.

## What I would do with another day

- Add backend integration tests for all routes and SMTP failure scenarios.
- Add Android ViewModel tests for loading, success, empty and error states.
- Add screenshot/UI tests for the core flows.
- Improve accessibility, image loading placeholders and responsive layouts.
- Add API pagination and caching.
- Deploy the backend to an AWS-compatible environment with HTTPS and a managed email provider.
