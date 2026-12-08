# Inspection Management — Simple Spring Web Project

A minimal Spring Boot project with **only one application dependency: Spring Web MVC**.

## Versions
- Spring Boot: 4.0.1
- Java: 25
- Maven: 3.10.2

## Open in IntelliJ IDEA
1. Extract this ZIP into a new folder, for example `E:\\inspection-management-simple`.
2. Open IntelliJ IDEA.
3. Select **File → Open** and choose the extracted folder containing `pom.xml`.
4. If asked, select **OpenJDK 25.0.2** as the Project SDK.
5. Allow IntelliJ to import the Maven project.

## Run
Open the IntelliJ terminal in the project folder and run:

```powershell
mvn clean compile
mvn spring-boot:run
```

Or run `InspectionManagementApplication.java` from IntelliJ.

## Test in browser
- http://localhost:8080/ — returns `Inspection Management API is running!`
- http://localhost:8080/api/health — returns `UP`

No database configuration is included. No JPA, PostgreSQL, Validation, Actuator, or other application dependencies are included.
