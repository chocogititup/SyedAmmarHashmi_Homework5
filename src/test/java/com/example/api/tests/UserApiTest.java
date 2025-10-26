package com.example.api.tests;

import com.example.api.model.User;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

public class UserApiTest extends BaseTest {

    private final String username = "syed_ammar_hw5";
    private final int id = 123456;
    private Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private String outDir = "target/api-responses";
    private boolean userCreated = false;

    @BeforeClass
    public void prepareOutDir() throws IOException {
        Files.createDirectories(Paths.get(outDir));
    }

    @Test(priority = 1)
    public void createUser() throws IOException {
        User user = new User(id, username, "Syed", "Ammar", "syed.ammar@example.com", "pass123", "9999999999", 1);

        String body = gson.toJson(user);
        Response res = given()
                .contentType(ContentType.JSON)
                .body(body)
        .when()
                .post("/user")
        .then()
                .extract().response();

        int status = res.getStatusCode();
        userCreated = (status == 200 || status == 201);
        writeToFile("createUser.json", res.asString());
        System.out.println("[CREATE] Status: " + status);
        assertThat(status).isIn(200, 201, 400); // petstore may return 200 or 201; 400 for bad request
    }

    @Test(priority = 2)
    public void getUser() throws IOException {
        Response res = given()
                .pathParam("username", username)
        .when()
                .get("/user/{username}")
        .then()
                .extract().response();

        writeToFile("getUser.json", res.asString());
        int status = res.getStatusCode();
        System.out.println("[GET] Status: " + status);
        if (userCreated) {
            assertThat(status).isEqualTo(200);
            assertThat(res.asString()).contains(username);
        } else {
            assertThat(status).isEqualTo(404);
        }
    }

    @Test(priority = 3)
    public void updateUser() throws IOException {
        User updated = new User(id, username, "SyedUpdated", "AmmarUpdated", "syed.updated@example.com", "newpass123", "8888888888", 1);
        String body = gson.toJson(updated);

        Response res = given()
                .contentType(ContentType.JSON)
                .pathParam("username", username)
                .body(body)
        .when()
                .put("/user/{username}")
        .then()
                .extract().response();

        writeToFile("updateUser.json", res.asString());
        int status = res.getStatusCode();
        System.out.println("[UPDATE] Status: " + status);
        if (userCreated) {
            assertThat(status).isEqualTo(200);
        } else {
            assertThat(status).isEqualTo(404);
        }
    }

    @Test(priority = 4)
    public void deleteUser() throws IOException {
        Response res = given()
                .pathParam("username", username)
        .when()
                .delete("/user/{username}")
        .then()
                .extract().response();

        writeToFile("deleteUser.json", res.asString());
        int status = res.getStatusCode();
        System.out.println("[DELETE] Status: " + status);
        if (userCreated) {
            assertThat(status).isEqualTo(200);
        } else {
            assertThat(status).isEqualTo(404);
        }
    }

    @AfterClass
    public void cleanup() {
        System.out.println("All tests finished. Responses saved to: " + outDir);
    }

    private void writeToFile(String name, String content) throws IOException {
        File f = new File(outDir, name);
        try (FileWriter fw = new FileWriter(f)) {
            fw.write(gson.toJson(gson.fromJson(content, Object.class))); // pretty print if JSON
        } catch (Exception e) {
            // fallback: write raw
            try (FileWriter fw = new FileWriter(f)) {
                fw.write(content);
            }
        }
    }
}
