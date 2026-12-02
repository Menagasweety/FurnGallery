# FurnGallery 🛋️

**A 3D Furniture E-Commerce Web Application**

FurnGallery is a furniture e-commerce web application that allows users to explore furniture products, view products in 3D, and manage their shopping experience through an interactive online platform.

## 🚀 Features

- User Registration and Login
- Browse and Search Furniture Products
- Product Categories Management
- Interactive 3D Product Viewer using Three.js and GLB models
- Product Dimension Input
- Shopping Cart and Wishlist
- Order Placement and Order History
- User Reviews and Ratings
- Invoice Generation
- Admin Dashboard
- Product, Category, User and Order Management
- Shipping Settings and Reports

## 🛠️ Tech Stack

| Technology | Purpose |
|---|---|
| Java 17 | Backend programming |
| Spring Boot | Backend framework |
| Spring Security | Authentication and authorization |
| Spring Data JPA | Database operations |
| MySQL | Database |
| HTML, CSS, JavaScript | Frontend |
| Bootstrap | Responsive UI |
| Thymeleaf | Server-side templating |
| Three.js | 3D product visualization |
| GLB | 3D model format |
| Maven | Dependency management |

## 📂 Project Structure

```text
FurnGallery/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/FurnGallery/
│   │   │       ├── config/
│   │   │       ├── controller/
│   │   │       ├── model/
│   │   │       ├── repository/
│   │   │       ├── service/
│   │   │       └── util/
│   │   └── resources/
│   │       ├── static/
│   │       ├── templates/
│   │       └── application.properties
│   └── test/
├── .gitignore
├── pom.xml
├── mvnw
└── mvnw.cmd
```

## ⚙️ Getting Started

### Prerequisites

- Java 17
- MySQL
- Git

### Installation

1. Clone the repository:

```bash
git clone https://github.com/Menagasweety/FurnGallery.git
```

2. Open the project in Spring Tool Suite or another Java IDE.

3. Create a MySQL database using the database name configured in your application settings.

4. Configure your database connection details in `application.properties`.

5. Configure any required email settings.

6. Run the application using Maven:

```bash
mvn spring-boot:run
```

Or on Windows:

```bash
mvnw.cmd spring-boot:run
```

7. Open the application in your browser using the configured local server address.

## 🔐 Configuration & Security

- Configure database and email credentials locally.
- Do not upload passwords, API keys, or other sensitive information to GitHub.
- Keep environment-specific configuration outside the public repository.

## 👩‍💻 Developer

**Menaga Krishnamurthy Nadar**

GitHub: [@Menagasweety](https://github.com/Menagasweety)

---

*Built as a furniture e-commerce application with interactive 3D product visualization.*
