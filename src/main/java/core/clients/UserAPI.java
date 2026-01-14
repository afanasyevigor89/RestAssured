package core.clients;

import core.settings.StatusCode;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

public class UserAPI {

    private final APIClient apiClient;
    private final String usersPath;

    public UserAPI() {
        this.apiClient = new APIClient();
        this.usersPath = apiClient.getUsersPath();
    }

    public Response createUser(String newUser) {
        return getRequestSpec()
                .body(newUser)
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
                .patch(usersPath + "/{id}")
                .then()
                .statusCode(StatusCode.OK.getCode())
                .extract().response();
    }

    private RequestSpecification getRequestSpec() {
        return apiClient.getRequestSpec();
    }
}