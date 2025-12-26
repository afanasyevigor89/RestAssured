package tests;
import core.clients.APIClient;
import core.dot.CreatedUser;
import core.dot.NewUpdateUser;
import core.dot.NewUser;
import core.dot.UpdateUser;
import io.qameta.allure.internal.shadowed.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import org.assertj.core.api.AssertionsForClassTypes;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class UpdateUserByIdTest {
    private APIClient apiClient;
    private ObjectMapper objectMapper;
    private NewUser newUser;
    private CreatedUser createdUser;
    private UpdateUser updateUser;
    private NewUpdateUser newUpdateUser;
    private int userId;

    @BeforeEach
    void setUp() throws Exception {
        apiClient = new APIClient();
        objectMapper = new ObjectMapper();

        newUser = new NewUser();
        newUser.setEmail("new_mailtest7@gorest.com");
        newUser.setName("John");
        newUser.setGender("male");
        newUser.setStatus("active");

        updateUser = new UpdateUser();
        updateUser.setEmail("update_mailtest9@gorest.com");
        updateUser.setStatus("inactive");

        String requestBody = objectMapper.writeValueAsString(newUser);
        Response response = apiClient.createUser(requestBody);

        assertThat(response.getStatusCode()).isEqualTo(201);

        createdUser = new CreatedUser();
        createdUser = objectMapper.readValue(response.getBody().asString(), CreatedUser.class);
        userId = createdUser.getId();
    }

    @Test
    void testUpdateUserById() throws Exception {
        objectMapper = new ObjectMapper();
        String requestBody = objectMapper.writeValueAsString(updateUser);
        Response response = apiClient.updateUserById(userId, requestBody);

        step("Проверяем статус-код ответа");
        assertThat(response.getStatusCode()).isEqualTo(200);

        step("Десериализуем тело ответа в объект User");
        newUpdateUser = objectMapper.readValue(response.getBody().asString(), NewUpdateUser.class);

        step("Проверка изменения данных пользователя");
        assertAll(() -> {
            assertThat(newUpdateUser).isNotNull();
            assertEquals(updateUser.getEmail(), newUpdateUser.getEmail());
            assertEquals(createdUser.getName(), newUpdateUser.getName());
            assertEquals(createdUser.getGender(), newUpdateUser.getGender());
            assertEquals(updateUser.getStatus(), newUpdateUser.getStatus());
        });
    }

    @AfterEach
    void tearDown() throws Exception {
        step("Удаляем созданного пользователя");
        apiClient.deleteUserById(userId);

        step("Проверяем что пользователя нет");
        AssertionsForClassTypes.assertThat(apiClient.getUserById(userId).getStatusCode()).isEqualTo(404);
    }
}
