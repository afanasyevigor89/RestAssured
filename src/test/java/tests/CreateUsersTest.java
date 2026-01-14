package tests;
import com.github.javafaker.Faker;
import core.clients.UserAPI;
import core.dot.CreatedUser;
import core.dot.NewUser;
import io.qameta.allure.internal.shadowed.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Locale;

import static io.qameta.allure.Allure.step;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

class CreateUsersTest {
    private final UserAPI userAPI = new UserAPI();
    private final ObjectMapper objectMapper = new ObjectMapper();
    private NewUser newUser;
    private CreatedUser createdUser;
    private final Faker faker = new Faker(new Locale("en"));


    @BeforeEach
    void setUp() {

        String name = generateRandomName();

        newUser = new NewUser.Builder()
                .email(generateRandomEmail(name))
                .name(name)
                .gender("male")
                .status("active")
                .build();
    }

    private String generateRandomName() {
        return faker.name().firstName();
    }

    private String generateRandomEmail(String name) {
        String cleanName = name.toLowerCase()
                .replaceAll("[^a-z]", "")
                .replaceAll("\\s+", "");

        String timestamp = String.valueOf(System.currentTimeMillis());

        return cleanName + "_" + timestamp + "@gorest.com";
    }

    @Test
    void testCreateUser () throws Exception {
        step("Создаем нового пользователя", () -> {
            String requestBody = objectMapper.writeValueAsString(newUser);
            Response response = userAPI.createUser(requestBody);

            step("Проверяем статус-код ответа", () ->
                    assertThat(response.statusCode()).isEqualTo(201)
            );

            step("Десериализуем тело ответа в объект User", () ->
                    createdUser = objectMapper.readValue(response.getBody().asString(), CreatedUser.class)
            );
        });

        step("Проверяем что тело ответа содержит объект нового пользователя", () ->
                assertAll(() -> {
                    assertThat(newUser).isNotNull();
                    assertEquals(newUser.getName(), createdUser.getName());
                    assertEquals(newUser.getEmail(), createdUser.getEmail());
                    assertEquals(newUser.getGender(), createdUser.getGender());
                    assertEquals(newUser.getStatus(), createdUser.getStatus());
                })
        );
    }

    @AfterEach
    void tearDown() {
        step("Удаляем созданного пользователя");
        userAPI.deleteUserById(createdUser.getId());
    }
}
