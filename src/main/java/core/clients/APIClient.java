package core.clients;
import core.settings.ApiEndpoints;
import core.settings.StatusCode;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class APIClient {

    private static final Logger logger = LoggerFactory.getLogger(APIClient.class);
    private final String baseUrl;
    private final String token;
    private final String usersPath;
    public APIClient() {
        Properties properties = loadProperties();
        this.baseUrl = properties.getProperty("baseUrl");
        this.token = properties.getProperty("token");
        this.usersPath = ApiEndpoints.USERS.getPath();

        logger.info("APIClient инициализирован:");
        logger.info("  baseUrl: {}", baseUrl);
        logger.info("  token: {}", token != null ? "загружен" : "не найден");
    }

    private Properties loadProperties() {
        String environment = System.getProperty("env", "test");
        String configFileName = "application-" + environment + ".properties";

        logger.debug("Загрузка конфигурации для окружения: {}", environment);
        logger.debug("Имя файла конфигурации: {}", configFileName);

        Properties properties = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(configFileName)) {
            if (input == null) {
                String errorMessage = "Configuration file not found: " + configFileName;
                logger.error(errorMessage);
                throw new IllegalStateException(errorMessage);
            }
            properties.load(input);
            logger.info("Конфигурация успешно загружена из файла: {}", configFileName);
        } catch (IOException e) {
            String errorMessage = "Unable to load configuration file: " + configFileName;
            logger.error(errorMessage, e);
            throw new IllegalStateException(errorMessage, e);
        }

        return properties;
    }

    private RequestSpecification getRequestSpec() {
        RequestSpecification spec = RestAssured.given()
                .baseUri(baseUrl)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json");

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
                .post(usersPath)
                .then()
                .statusCode(StatusCode.CREATED.getCode())
                .extract()
                .response();
    }

    public Response deleteUserById(int id) {
        return getRequestSpec()
                .pathParam("id", id)
                .delete(usersPath + "/{id}")
                .then()
                .log().all()
                .statusCode(StatusCode.NO_CONTENT.getCode())
                .extract()
                .response();
    }

    public Response getUserById(int id) {
        return getRequestSpec()
                .pathParam("id", id)
                .get(usersPath + "/{id}")
                .then()
                .statusCode(StatusCode.NOT_FOUND.getCode())
                .extract()
                .response();
    }

    public Response updateUserById(int id, String updateUser) {
        return getRequestSpec()
                .pathParam("id", id)
                .body(updateUser)
                .log().all()
                .patch(usersPath + "/{id}")
                .then()
                .statusCode(StatusCode.OK.getCode())
                .extract().response();
    }

}
