# Student Management REST API

A Spring Boot application for creating, viewing, updating, and deleting student records in MySQL. You can **soft delete** a student to hide the record from searches while keeping the row in MySQL, or **permanently delete** the row.

Built with Java 21, Spring Boot 4.1.4, Spring Web MVC, Spring Data JPA, and MySQL. The repository includes the Maven Wrapper.

## Run locally

Install JDK 21 and start MySQL. Use a dedicated development database because Hibernate updates the schema on startup (`ddl-auto=update`).

### 1. Clone the project

```sh
git clone https://github.com/nikhil17262003/crudSpringBootDemo.git
cd crudSpringBootDemo
```

### 2. Create a database

Run this statement in MySQL Workbench or the MySQL command line.

```sql
CREATE DATABASE IF NOT EXISTS student_db;
```

Use a MySQL account that can create and update tables and read and write records in `student_db`.

### 3. Configure and start the application

In IntelliJ IDEA, open the project folder, select JDK 21, and let Maven load the dependencies. Open **Run → Edit Configurations**, select or create an Application configuration for `CrudSpringBootDemoApplication`, and add these environment variables. Then run the application.

| Variable | Value |
| --- | --- |
| `DB_URL` | `jdbc:mysql://localhost:3306/student_db` |
| `DB_USERNAME` | Your MySQL username |
| `DB_PASSWORD` | Your MySQL password |

Alternatively, run these commands in **Windows PowerShell** from the project folder. The credential prompt asks for your MySQL login.

```powershell
$mysql = Get-Credential -Message "Enter your MySQL credentials"
$env:DB_URL = "jdbc:mysql://localhost:3306/student_db"
$env:DB_USERNAME = $mysql.UserName
$env:DB_PASSWORD = $mysql.GetNetworkCredential().Password
.\mvnw.cmd spring-boot:run
```

On macOS or Linux, set the same three environment variables in your shell and run `./mvnw spring-boot:run`. Keep credentials out of source control.

## Try the API

Open a second PowerShell window while the application is running. This example creates a student, then uses the generated ID to fetch the saved record.

```powershell
$base = "http://localhost:8080/api/students"
$body = @{
    name    = "Asha Rao"
    age     = 21
    subject = "Java"
    rollNo  = 101
    mail    = "asha@example.com"
} | ConvertTo-Json

$student = Invoke-RestMethod -Method Post -Uri "$base/create" -ContentType "application/json" -Body $body
Invoke-RestMethod -Uri "$base/get/$($student.id)"
```

The create request returns `201 Created` with the saved student, including a generated `id` and `deleted` set to `false`.

### Request body for Postman

Choose **Body → raw → JSON** for create and update requests. Send all five fields when updating. The service replaces each field, so omitted values can become `null` or `0`.

```json
{
  "name": "Asha Rao",
  "age": 21,
  "subject": "Java",
  "rollNo": 101,
  "mail": "asha@example.com"
}
```

## Endpoints

Base URL · `http://localhost:8080/api/students`

Replace `{id}` with the generated student ID. The roll number is a separate field.

| Method | Path | Action | Success |
| --- | --- | --- | --- |
| POST | `/create` | Save a new student | 201 · Saved student |
| GET | `/get/{id}` | Find an active student | 200 · Student |
| GET | `/getAll` | List active students | 200 · Student array |
| PUT | `/update/{id}` | Replace an active student's details | 200 · Updated student |
| PATCH | `/delete-soft/{id}` | Set `deleted` to `true` | 200 · Record Deleted |
| DELETE | `/delete/{id}` | Permanently remove the row | 200 · Record Deleted Successfully |

**When to expect 404**

- `GET /getAll` returns `404 Not Found` when there are no active students.
- Looking up, updating, or soft deleting a missing or already soft-deleted student returns `404`.
- Permanent deletion works even after a soft delete. It returns `404` only if the row is missing.

## How a request reaches MySQL

1. [StudentController](src/main/java/com/example/crudSpringBootDemo/Controller/StudentController.java) maps HTTP requests to service methods and selects the response status.
2. [StudentService](src/main/java/com/example/crudSpringBootDemo/Service/StudentService.java) applies the update and deletion rules.
3. [StudentRepository](src/main/java/com/example/crudSpringBootDemo/repository/StudentRepository.java) uses Spring Data JPA to query and save [Student](src/main/java/com/example/crudSpringBootDemo/Entity/Student.java) records in MySQL.

## Tests

With the database environment variables set, run `.\mvnw.cmd test` on Windows or `./mvnw test` on macOS or Linux. The included test checks whether the Spring application context loads. It does not exercise individual endpoints.
