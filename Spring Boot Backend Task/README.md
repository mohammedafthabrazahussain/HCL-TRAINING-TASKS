# FakeStore Product API

A simple Spring Boot REST API to manage products in MySQL and fetch product data from FakeStore API (`https://fakestoreapi.com/`).

## Features
- Add, view, update, and delete products (stored in MySQL)
- Pagination and sorting for products
- Request validation and clear JSON error messages
- Fetch products and categories from FakeStore API
- JUnit tests and a Postman collection

## Tools Used
- Java 17
- Spring Boot 3.3.5
- Spring Data JPA & Hibernate
- MySQL
- Maven
- Postman

## Project Folders
- `controller/` – REST API endpoints
- `service/` and `service/impl/` – business logic
- `repository/` – database access
- `entity/` – `Product` table model
- `dto/` – request, response, and error classes
- `exception/` – custom exceptions and global error handler
- `client/` – calls the FakeStore API
- `config/` – `RestClient` setup
- `postman/` – Postman collection and environment files

## Setup

1. Make sure MySQL is running and create the database:
   ```sql
   CREATE DATABASE product_db;
   ```

2. Set your MySQL details as environment variables (PowerShell):
   ```powershell
   $env:DB_USERNAME="root"
   $env:DB_PASSWORD="your_password"
   ```
   You can also change `DB_URL`, `SERVER_PORT` (default `8080`), or `FAKESTORE_BASE_URL` if needed. See `src/main/resources/application.properties.example`.

## Run the App
```bash
mvn clean install
mvn spring-boot:run
```
To run only the tests:
```bash
mvn test
```

## API Endpoints

### Products (your database)
| Method | URL | What it does |
|---|---|---|
| POST | `/api/products` | Add a new product |
| GET | `/api/products` | Get all products |
| GET | `/api/products?page=0&size=5` | Get products page by page |
| GET | `/api/products?page=0&size=5&sort=price,asc` | Get sorted products (`id`, `title`, `price`, `category`, `description`) |
| GET | `/api/products/{id}` | Get one product by ID |
| PUT | `/api/products/{id}` | Update a product |
| DELETE | `/api/products/{id}` | Delete a product |

Example body for POST and PUT:
```json
{
  "title": "Wireless Headphones",
  "price": 59.99,
  "description": "Over-ear wireless headphones",
  "category": "electronics",
  "image": "https://fakestoreapi.com/img/81fPKd-2AYL._AC_SL1500_.jpg"
}
```

### FakeStore API (external data)
| Method | URL | What it does |
|---|---|---|
| GET | `/api/fakestore/products` | Get all FakeStore products |
| GET | `/api/fakestore/products/{id}` | Get one FakeStore product |
| GET | `/api/fakestore/categories` | Get all categories |
| GET | `/api/fakestore/products/category/{category}` | Get products in one category |

## Validation Rules
- `title`: required (2 to 255 characters)
- `price`: required, must be greater than 0
- `description`: required (5 to 2000 characters)
- `category`: required (2 to 100 characters)
- `image`: required, must start with `http://` or `https://`

## Error Responses
Errors return a simple JSON with `timestamp`, `status`, `error`, `message`, `path`, and `validationErrors` (for invalid input).

Common status codes: `200` OK, `201` Created, `204` Deleted, `400` Bad Request, `404` Not Found, `500` Server Error, `502` / `503` FakeStore API Error.

## Testing with Postman
1. Open Postman and import both files from `postman/`:
   - `FakeStore_Product_API.postman_collection.json`
   - `FakeStore_Local.postman_environment.json`
2. Choose the **FakeStore Local** environment.
3. Run the requests in order (request 1 saves the new product ID for the next requests).

## Push to GitHub
```bash
git remote add origin <your-github-repo-url>
git push -u origin main
```
