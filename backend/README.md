# Bank Application Backend

This is the backend part of the Bank Application project. It is built using Java and follows a standard structure for a Spring Boot application.

## Project Structure

- **src/main/java/com/bank/config**: Contains configuration classes for the backend application.
- **src/main/java/com/bank/controllers**: Contains controller classes that handle incoming requests and return responses.
- **src/main/java/com/bank/models**: Contains model classes that represent the data structure of the application.
- **src/main/java/com/bank/repositories**: Contains repository interfaces for data access and manipulation.
- **src/main/java/com/bank/services**: Contains service classes that contain business logic.
- **src/main/resources/application.properties**: Configuration properties for the backend application.
- **src/main/resources/BaseDatos.sql**: SQL scripts for initializing the database.
- **src/test/java**: Contains test classes for the backend application.

## Build and Run

To build the project, use Maven:

```
mvn clean install
```

To run the application, use:

```
mvn spring-boot:run
```

## Docker

To build the Docker image, run:

```
docker build -t bank-app-backend .
```

## License

This project is licensed under the MIT License.