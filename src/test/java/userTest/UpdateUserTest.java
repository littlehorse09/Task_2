package userTest;

import methods.UserMethods;
import models.User;
import io.qameta.allure.Description;
import org.apache.commons.lang3.RandomStringUtils;
import org.junit.jupiter.api.*;
import io.restassured.response.Response;

import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.hamcrest.Matchers.*;

@Tag("user")
@DisplayName("Изменение данных пользователя")
public class UpdateUserTest {

    private final UserMethods userMethods = new UserMethods();
    private User user;
    private String accessToken;

    @BeforeEach
    void setUp() {
        String email = RandomStringUtils.randomAlphanumeric(10).toLowerCase() + "@mail.ru";
        String password = RandomStringUtils.randomNumeric(8);
        String name = RandomStringUtils.randomAlphabetic(6);

        Response createResp = userMethods.createUser(new User(email, password, name));
        createResp.then().statusCode(200).body("success", is(true));
        user = new User(email, password, name);
        accessToken = createResp.jsonPath().getString("accessToken");
    }

    @Test
    @DisplayName("Изменение email авторизованного пользователя")
    @Description("Успешное изменение email авторизованного пользователя")
    void updateUserEmailAuthorized() {
        String newEmail = "newEmail_" + RandomStringUtils.randomAlphanumeric(8).toLowerCase() + "@mail.ru";
        User updatedUser = new User(
                newEmail,
                user.getPassword(),
                user.getName()
        );

        Response resp = userMethods.updateUser(updatedUser, accessToken);
        resp.then()
                .statusCode(200)
                .body("success", is(true));

        String emailFromResponse = resp.jsonPath().getString("user.email");
        assertTrue(emailFromResponse.toLowerCase().contains(newEmail.toLowerCase()));
    }

    @Test
    @DisplayName("Изменение password авторизованного пользователя")
    @Description("Успешное изменение password авторизованного пользователя")
    void updateUserPasswordAuthorized() {
        User updatedUser = new User(
                user.getEmail(),
                "newPassword" + RandomStringUtils.randomAlphabetic(5),
                user.getName()
        );

        Response resp = userMethods.updateUser(updatedUser, accessToken);
        resp.then()
                .statusCode(200)
                .body("success", is(true));
    }

    @Test
    @DisplayName("Изменение name авторизованного пользователя")
    @Description("Успешное изменение name авторизованного пользователя")
    void updateUserNameAuthorized() {
        User updatedUser = new User(
                user.getEmail(),
                user.getPassword(),
                "newName " + RandomStringUtils.randomAlphabetic(5)
        );

        Response resp = userMethods.updateUser(updatedUser, accessToken);
        resp.then()
                .statusCode(200)
                .body("success", is(true))
                .body("user.name", is(updatedUser.getName()));
    }

    @Test
    @DisplayName("Изменение всех полей авторизованного пользователя")
    @Description("Успешное изменение всех полей авторизованного пользователя")
    void updateUserAllAuthorized() {
        String newEmail = "newEmail123_" + RandomStringUtils.randomAlphanumeric(8).toLowerCase() + "@mail.ru";
        User updatedUser = new User(
                newEmail,
                "newPassword123" + RandomStringUtils.randomAlphabetic(5),
                "newNameee " + RandomStringUtils.randomAlphabetic(5)
        );

        Response resp = userMethods.updateUser(updatedUser, accessToken);
        resp.then()
                .statusCode(200)
                .body("success", is(true))
                .body("user.name", is(updatedUser.getName()));

        String emailFromResponse = resp.jsonPath().getString("user.email");
        assertTrue(emailFromResponse.toLowerCase().contains(newEmail.toLowerCase()));
    }

    @Test
    @DisplayName("Изменение всех полей неавторизованного пользователя")
    @Description("Изменение всех полей неавторизованного пользователя не должно быть доступно")
    void updateUserUnauthorized() {
        User updatedUser = new User("newUnauthorized@mail.ru", "newPasswordUnauthorized", "newName Unauthorized");

        Response resp = userMethods.updateUserUnauthorized(updatedUser);
        resp.then()
                .statusCode(is(401))
                .body("success", is(false))
                .body("message", is("You should be authorised"));
    }

    @AfterEach
    void tearDown() {
        if (accessToken != null) {
            try {
                userMethods.deleteUser(accessToken)
                        .then()
                        .statusCode(202);
            } catch (Exception e) {
                System.err.println("Не удалось удалить пользователя с токеном " + e.getMessage());
            }
        }
    }
}
