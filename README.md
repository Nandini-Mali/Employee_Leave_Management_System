# Employee Leave Management System

## Project Overview

The Employee Leave Management System is a Java Swing desktop application that manages employee leave requests digitally. Employees can register, log in, submit leave applications, and check their leave status. Managers can view submitted requests and approve or reject pending applications.

The application stores user and leave request information in an H2 database.

## Features

### Employee
- Register an employee account and log in.
- Submit a leave request with leave type, start date, end date, and reason.
- View submitted leave requests and their current status.
- Receive validation when required information is missing or dates are invalid.
- Prevent overlapping leave requests for the same employee.

### Manager
- Log in using the default manager account.
- View employee leave requests.
- Approve or reject pending leave requests.

### Other Features
- Password hashing.
- JDBC database access using prepared statements.
- Input validation and sanitization.
- Error dialog and loading helper utilities.
- Analytics logging for leave application, approval, and rejection actions.

## Technology Stack

| Technology | Usage |
|---|---|
| Java 17 | Application development |
| Java Swing | Desktop user interface |
| JDBC | Database connectivity |
| H2 Database 2.3.232 | Embedded database |
| Maven | Dependency and build management |
| JUnit 5.11.4 | Unit testing |
| Eclipse IDE | Development environment |

## Project Structure

```text
Employee_Leave_Management_System
├── src
│   ├── main
│   │   ├── java
│   │   │   └── com/nexora/leavemanagement
│   │   │       ├── Main.java
│   │   │       ├── H2Console.java
│   │   │       ├── database
│   │   │       │   ├── DatabaseConnection.java
│   │   │       │   └── DatabaseInitializer.java
│   │   │       ├── model
│   │   │       │   ├── LeaveRequest.java
│   │   │       │   ├── LeaveStatus.java
│   │   │       │   ├── LeaveType.java
│   │   │       │   └── User.java
│   │   │       ├── repository
│   │   │       │   ├── LeaveRepository.java
│   │   │       │   └── UserRepository.java
│   │   │       ├── service
│   │   │       │   ├── AuthService.java
│   │   │       │   └── LeaveService.java
│   │   │       ├── ui
│   │   │       │   ├── ApplyLeavePanel.java
│   │   │       │   ├── DashboardFrame.java
│   │   │       │   ├── LoginFrame.java
│   │   │       │   ├── ManagerPanel.java
│   │   │       │   └── MyLeavesPanel.java
│   │   │       └── util
│   │   │           ├── AnalyticsLogger.java
│   │   │           ├── ErrorDialog.java
│   │   │           ├── InputValidator.java
│   │   │           ├── LoadingHelper.java
│   │   │           └── PasswordUtil.java
│   │   └── resources
│   └── test
│       ├── java
│       │   └── com/nexora/leavemanagement/service
│       │       ├── AuthServiceTest.java
│       │       └── LeaveServiceTest.java
│       └── resources
├── data
├── pom.xml
├── README.md
└── .gitignore
```

## Database

The project uses an embedded H2 database.

- Database URL: `jdbc:h2:./data/leave_management_db`
- Database folder: `data`
- Database user: `sa`
- Database password: empty

The application creates the database tables automatically when it starts.

### Database Tables

**users**
- `id`
- `username`
- `password_hash`
- `role`

**leave_requests**
- `id`
- `employee_name`
- `leave_type`
- `start_date`
- `end_date`
- `reason`
- `status`

### Supported Leave Types

- Casual Leave
- Sick Leave
- Earned Leave
- Maternity Leave
- Unpaid Leave

### Leave Request Statuses

- Pending
- Approved
- Rejected

## Default Manager Login

The application creates a default manager account during database initialization if it does not already exist.

- **Username:** `Manager`
- **Password:** `Manager@123`

Use these credentials to open the manager dashboard. Change the default password before using the application in a real environment.

## Requirements

- Java JDK 17 or later
- Eclipse IDE or another Java IDE
- Maven

## How to Run the Application

1. Clone or download this repository.
2. Open Eclipse IDE.
3. Select **File → Import → Maven → Existing Maven Projects**.
4. Select the project folder and finish the import.
5. Make sure the project uses JDK 17 or later.
6. Allow Maven to download the required dependencies.
7. Open `src/main/java/com/nexora/leavemanagement/Main.java`.
8. Right-click `Main.java` and select **Run As → Java Application**.

On startup, the application initializes the H2 database and opens the login window.

## Download Application

Download the latest runnable JAR file from the GitHub Releases section.

**Latest Release:** v1.1.0

### What's New in v1.1.0

- Improved Login UI design.
- Updated Login and Register button styling.
- Adjusted font sizes and input field dimensions.
- Improved black, white, and grey theme.
- Minor UI improvements.

### Download and Run

1. Open the GitHub repository.
2. Navigate to the Releases section.
3. Open the `v1.1.0` release.
4. Download `Employee_Leave_Management_System-1.0-SNAPSHOT.jar`.
5. Make sure Java 17 or later is installed.
6. Open Command Prompt in the downloaded JAR file's folder.
7. Run the following command:

```bash
java -jar Employee_Leave_Management_System-1.0-SNAPSHOT.jar
```

The Employee Leave Management System login window will open.

## Running Unit Tests

The project uses JUnit 5. To run the tests from the project directory, execute:

```bash
mvn clean test
```

In Eclipse, right-click the project and select **Run As → Maven test**.

## Developer

**Nandini Mali**

## Project Type

Java Swing Desktop Application