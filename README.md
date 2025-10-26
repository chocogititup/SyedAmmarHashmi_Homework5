# SyedAmmarHashmi_Homework5

API testing project using RestAssured, TestNG, AssertJ and Gson.
Base API: https://petstore.swagger.io/v2

## Run tests
Requirements: Java 8, Maven

```
mvn clean test
```

## Project structure
- `src/main/java/com/example/api/model/User.java` - model class
- `src/test/java/com/example/api/tests/BaseTest.java` - RestAssured base setup
- `src/test/java/com/example/api/tests/UserApiTest.java` - CRUD tests (POST, GET, PUT, DELETE)
- API raw responses are saved under `target/api-responses/` after tests run.
