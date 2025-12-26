package core.clients;
import core.settings.ApiEndpoints;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class APIClient {

    private final String baseUrl;
    private final String token;
    public APIClient() {
        Properties properties = loadProperties();
        this.baseUrl = properties.getProperty("baseUrl");
        this.token = properties.getProperty("token");  // Получаем токен из файла

        System.out.println("APIClient инициализирован:");
        System.out.println("  baseUrl: " + baseUrl);
        System.out.println("  token: " + (token != null ? "загружен" : "не найден"));
    }

    private Properties loadProperties() {
        String environment = System.getProperty("env", "test");
        String configFileName = "application-" + environment + ".properties";

        Properties properties = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(configFileName)) {
            if (input == null) {
                throw new IllegalStateException("Configuration file not found: " + configFileName);
            }
            properties.load(input);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to load configuration file: " + configFileName, e);
        }

        return properties;
    }

    private RequestSpecification getRequestSpec() {
        RequestSpecification spec = RestAssured.given()
                .baseUri(baseUrl)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json");

        // Добавляем токен в заголовок, если он есть
        if (token != null && !token.trim().isEmpty()) {
            spec.header("Authorization", "Bearer " + token);
        }

        return spec;
    }

    public Response createUser(String newUser) {
        return getRequestSpec()
                .body(newUser)
                .log().all()
                .when()
                .post(ApiEndpoints.USERS.getPath())
                .then()
                .statusCode(201)
                .extract()
                .response();
    }

    public Response deleteUserById(int id) {
        return getRequestSpec()
                .pathParam("id", id)
                .delete(ApiEndpoints.USERS.getPath() + "/{id}")
                .then()
                .log().all()
                .statusCode(204)
                .extract()
                .response();
    }

    public Response getUserById(int id) {
        return getRequestSpec()
                .pathParam("id", id)
                .get(ApiEndpoints.USERS.getPath() + "/{id}")
                .then()
                .statusCode(404)
                .extract()
                .response();
    }

    public Response updateUserById(int id, String updateUser) {
        return getRequestSpec()
                .pathParam("id", id)
                .body(updateUser)
                .log().all()
                .patch(ApiEndpoints.USERS.getPath() + "/{id}")
                .then()
                .statusCode(200)
                .extract().response();
    }

}
