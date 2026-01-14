package tests;

import core.clients.UserAPI;
import core.dot.CreatedUser;
import core.dot.NewUpdateUser;
import core.dot.NewUser;
import core.dot.UpdateUser;
import io.qameta.allure.internal.shadowed.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

class UpdateUserByIdTest {
    private final UserAPI userAPI = new UserAPI();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private CreatedUser createdUser;
    private UpdateUser updateUser;
    private NewUpdateUser newUpdateUser;
    private int userId;

    @BeforeEach
    void setUp() throws Exception {

        NewUser newUser = new NewUser.Builder()
                .email("new_mailtest7@gorest.com")
                .name("John")
                .gender("male")
                .status("active")
                .build();

        updateUser = new UpdateUser.Builder()
                .email("update_mailtest9@gorest.com")
                .status("inactive")
                .build();

        String requestBody = objectMapper.writeValueAsString(newUser);
        Response response = userAPI.createUser(requestBody);

        assertThat(response.getStatusCode()).isEqualTo(201);

        createdUser = new CreatedUser();
        createdUser = objectMapper.readValue(response.getBody().asString(), CreatedUser.class);
        userId = createdUser.getId();
    }

    @Test
    void testUpdateUserById() throws Exception {

        step("Подготавливаем данные для обновления", () -> {
            String requestBody = objectMapper.writeValueAsString(updateUser);
            Response response = userAPI.updateUserById(userId, requestBody);

            step("Проверяем статус-код ответа", () ->
                    assertThat(response.getStatusCode()).isEqualTo(200)
            );

            step("Десериализуем тело ответа в объект User", () ->
                    newUpdateUser = objectMapper.readValue(response.getBody().asString(), NewUpdateUser.class)
            );
        });

        step("Проверка изменения данных пользователя", () ->
                assertAll(() -> {
                    assertThat(newUpdateUser).isNotNull();
                    assertEquals(updateUser.getEmail(), newUpdateUser.getEmail());
                    assertEquals(createdUser.getName(), newUpdateUser.getName());
                    assertEquals(createdUser.getGender(), newUpdateUser.getGender());
                    assertEquals(updateUser.getStatus(), newUpdateUser.getStatus());
                })
        );
    }

    @AfterEach
    void tearDown() throws Exception {
        step("Удаляем созданного пользователя", () ->
                userAPI.deleteUserById(userId));
    }
}