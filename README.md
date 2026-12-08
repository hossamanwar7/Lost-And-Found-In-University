# 🎓 Lost & Found University System

A JavaFX-based desktop application designed to help university students and staff report, search, and recover lost items through a centralized Lost & Found Management System.

The system provides an organized platform for reporting lost and found belongings, submitting claims with supporting evidence, tracking item statuses, and receiving notifications about potential item matches.

---

## 📌 Project Overview

Losing personal belongings on university campuses is a common problem. This project aims to simplify the process of finding lost items by connecting people who have lost belongings with those who have found them.

The application provides separate functionalities for regular users and administrators, ensuring an organized and reliable item recovery process.

---

## ✨ Key Features

### 👤 User Features
- **User Authentication:** Register and log in securely.
- **Lost Item Reporting:** Submit reports for missing belongings.
- **Found Item Reporting:** Report items found around the university.
- **Browse Items:** View and explore reported lost and found items.
- **Advanced Search:** Search and filter items using available criteria.
- **Item Matching:** Identify potential matches between lost and found reports.
- **Claim Management:** Submit claims to recover lost belongings.
- **Claim Evidence:** Attach supporting evidence to claim requests.
- **Notifications:** Receive notifications about potential matches and claim updates.
- **Activity Tracking:** View recent activities and personal reports.

### 🛡️ Administrator Features
- Manage users and system activities.
- Review and process submitted claims.
- Approve or reject claim requests.
- Monitor lost and found reports.
- Manage and moderate reported content.
- Track system notifications and activities.

---

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Java 25 | Core programming language |
| JavaFX | Desktop graphical user interface |
| Microsoft SQL Server | Relational database management |
| JDBC | Database connectivity |
| Maven | Project and dependency management |
| BCrypt | Password hashing |
| Git & GitHub | Version control and project hosting |

---

## 🗄️ Database

The application uses **Microsoft SQL Server** to store and manage application data.

The database is named:

`LostAndFoundUniversity`

### Main Database Tables

- Roles
- Users
- Categories
- Locations
- Items
- LostReports
- FoundReports
- Claims
- ClaimEvidence
- Attachments
- ItemImages
- ItemStatusHistory
- Notifications
- ModerationReports

The database is designed to maintain relationships between users, items, reports, claims, and notifications.

---

## 🏗️ Project Architecture

The project follows a layered structure to separate responsibilities and improve code organization and maintainability.

| Layer | Responsibility |
|---|---|
| GUI | Handles the JavaFX user interface. |
| Controllers | Handles user interactions and coordinates application operations. |
| Services | Contains business logic and application rules. |
| DAO | Handles database operations using JDBC. |
| Models | Represents application entities and data objects. |
| Connection | Manages database connectivity. |

---

## 📂 Project Structure

```text
LostAndFoundInUniversity/
│
├── DB/
│   ├── LostAndFound_DML.sql
│   ├── SQLQuery1(implementation).sql
│   └── SQLQuery4(important).sql
│
├── src/
│   └── main/
│       ├── java/
│       │   ├── Controller/
│       │   ├── Service/
│       │   ├── dao/
│       │   ├── model/
│       │   ├── gui/
│       │   └── ...
│       │
│       └── resources/
│
├── pom.xml
├── .gitignore
└── README.md
```

---

## ⚙️ Installation & Setup

Follow these steps to run the project locally.

### 1. Prerequisites

Make sure you have installed:

- Java JDK 25
- IntelliJ IDEA (recommended)
- Apache Maven
- Microsoft SQL Server
- SQL Server Management Studio (SSMS)

### 2. Clone the Repository

```bash
git clone https://github.com/hossamanwar7/Lost-And-Found-In-University.git
```

### 3. Set Up the Database

1. Open SQL Server Management Studio.
2. Connect to your SQL Server instance.
3. Execute the SQL scripts available in the `DB` directory.
4. Create and initialize the `LostAndFoundUniversity` database using the provided scripts.

### 4. Configure Database Connection

Open the database connection configuration in:

`src/main/java/Controller/connection/DBConnection.java`

Update the connection settings according to your local SQL Server configuration.

Make sure Windows Authentication is configured correctly if you are using integrated security.

### 5. Run the Application

1. Open the project in IntelliJ IDEA.
2. Allow Maven to download the required dependencies.
3. Verify your database connection.
4. Run the JavaFX application using the configured main application class.

---

## 🔐 Security

- Passwords are hashed using BCrypt.
- Database operations are handled through JDBC.
- Input validation is applied to user data.
- Transaction management is used to maintain database consistency.

---

## 📸 Screenshots

Screenshots of the application will be added here to demonstrate the user interface and main functionalities.

<!-- Add your application screenshots here -->

---

## 🚀 Future Improvements

- Improve the item-matching algorithm.
- Enhance search and filtering capabilities.
- Improve user experience and interface design.
- Add additional reporting and analytics features.
- Expand notification capabilities.

---

## 👨‍💻 Developer

**Hossam Anwar**

Computer Science Student | Java Backend Development Enthusiast

- GitHub: [@hossamanwar7](https://github.com/hossamanwar7)

---

## 📄 License

This project was developed as an academic project for educational purposes.
