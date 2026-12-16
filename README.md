# Foodie - Online Food Delivery Management System (Hybrid SQL + MongoDB)

DBMS project implementing **Polyglot Persistence** using **MySQL 8** (Relational SQL) and **MongoDB** (Document NoSQL) in a single Spring Boot 3 application.

**Stack:** MySQL 8 (Spring JDBC) | MongoDB (Spring Data MongoDB) | Java 21 | Spring Boot 3.3.5 | HTML/CSS/JS

## Project Structure

```
foodie-hybrid-dbms/
├── pom.xml                           Includes spring-boot-starter-jdbc + spring-boot-starter-data-mongodb
├── sql/
│   ├── schema.sql                    MySQL tables, constraints, indexes
│   ├── data.sql                      Seed data (customers, restaurants, foods, orders, order_items, payments)
│   └── queries.sql                   8 analytical SQL reports + EXPLAIN index verification
├── mongodb/
│   └── queries.js                    7 MongoDB shell (mongosh) queries & aggregation pipelines
├── docs/
│   ├── ER_AND_DESIGN.md              ER diagram, 3NF normalization, Polyglot SQL + MongoDB architecture
│   └── VIVA_QA.md                    Viva questions & answers covering both SQL and MongoDB
└── src/main
    ├── java/com/foodie
    │   ├── controller/               REST controllers (SQL CRUD/Reports + MongoController)
    │   ├── service/                  OrderService (ACID SQL transactions + MongoDB dual-write sync)
    │   ├── repository/               JdbcTemplate SQL repositories + MongoRepository interfaces
    │   ├── model/                    SQL records + MongoDB @Document models (OrderDocument, ReviewDocument)
    │   └── config/                   Exception handling + MongoDataInitializer (startup sync & seeder)
    └── resources
        ├── application.properties    MySQL + MongoDB connection settings
        └── static/                   Customer storefront (index.html) + Admin dashboard (admin.html)
```

## How to Run

1. **Prerequisites:** Install JDK 21, Maven, MySQL 8, and MongoDB Community Server (running on `localhost:27017`).
2. **Setup MySQL Database:**
   ```bash
   mysql -u root -p < sql/schema.sql
   mysql -u root -p < sql/data.sql
   ```
3. **Configure Credentials (if not using `root`/`root`):**
   Edit `src/main/resources/application.properties` or set environment variables:
   ```bash
   export DB_USER=root
   export DB_PASSWORD=your_password
   export MONGO_URI=mongodb://localhost:27017/foodie_nosql
   ```
4. **Start the Spring Boot Application:**
   ```bash
   mvn spring-boot:run
   ```
   *(On startup, `MongoDataInitializer` automatically syncs existing SQL orders into MongoDB `order_receipts` and seeds sample documents into `restaurant_reviews`.)*
5. **Open in Browser:**
   - Customer Page: `http://localhost:8080`
   - Admin Dashboard (includes **SQL Reports** & **MongoDB (NoSQL)** tabs): `http://localhost:8080/admin.html`

## Hybrid Database Architecture (Why Both?)

| Feature | MySQL (Relational SQL) | MongoDB (Document NoSQL) |
|---|---|---|
| **Collections / Tables** | `customers`, `restaurants`, `food_items`, `orders`, `order_items`, `payments` | `order_receipts`, `restaurant_reviews` |
| **Primary Role** | ACID transactions, strict foreign keys, normalized 3NF master records | Denormalized embedded order receipts & schema-flexible reviews with dynamic tags |
| **Dual-Write Flow** | `OrderService.placeOrder()` writes normalized rows inside `@Transactional` | Automatically saves/updates an embedded `OrderDocument` snapshot in MongoDB |

## MongoDB REST Endpoints

- `GET /api/mongo/receipts` — Fetch all embedded order receipts from MongoDB
- `GET /api/mongo/receipts/order/{sqlOrderId}` — Fetch a specific receipt by SQL order ID
- `POST /api/mongo/receipts/sync` — Sync all SQL orders into MongoDB
- `GET /api/mongo/reviews` — Fetch all customer reviews (optional `?restaurantId=`)
- `POST /api/mongo/reviews` — Create a new review document with flexible tags
- `DELETE /api/mongo/reviews/{id}` — Delete a review document
- `GET /api/mongo/analytics/restaurant-ratings` — Run MongoDB `$group` aggregation for average restaurant ratings
