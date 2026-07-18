# ShopWatch

A full-featured e-commerce web application for browsing and purchasing watches, built with Java Servlet/JSP on the backend and Bootstrap on the frontend.

## Features

- **Product catalog**: browsing, category filtering, search, and product detail pages
- **Wishlist**: save products for later
- **Product comparison**: compare multiple watches side by side
- **Cart & checkout**: shopping cart with order placement
- **Payment**: QR-code bank transfer via the [VietQR](https://vietqr.io) API
- **Authentication**: registration/login with role-based access control (customer vs. admin), enforced through a servlet filter
- **Admin panel**: product management (create, edit, delete) and dashboard
- **Chatbot**: rule-based assistant that answers product and pricing questions (Vietnamese)
- **Newsletter subscription** and **profile management**

## Tech Stack

- **Backend**: Java, Jakarta Servlet/JSP, JDBC, JPA (EclipseLink)
- **Database**: Microsoft SQL Server
- **Frontend**: JSP, Bootstrap, Font Awesome
- **Build**: Apache Ant (NetBeans project)

## Project Structure

```
src/java/
  controller/   # Servlets (request handling)
  dal/          # Data access layer (JDBC DAOs + JPA DAOs)
  model/        # Entity classes
  filter/       # AuthenticationFilter for role-based access control
web/            # JSP views, CSS, static assets
*.sql           # Database schema and seed scripts
```

## Setup

1. **Database**: install SQL Server, then run `ShopWatchDB.sql`, `create_orders_tables.sql`, and `wishlist.sql` against your instance to create the schema.
2. **Configure credentials**: copy `src/java/db.properties.example` to `src/java/db.properties` and fill in your local SQL Server username/password.
3. **Build & run**: open the project in NetBeans (or run `ant` from the project root) with a Servlet container (e.g. Apache Tomcat) configured, then deploy.

## Note

`db.properties` is git-ignored — every developer supplies their own local credentials via `db.properties.example`, so no secrets are committed to the repository.
