package userTest;

import methods.UserMethods;
import models.UserLogin;
import io.qameta.allure.Description;
import org.apache.commons.lang3.RandomStringUtils;
import org.junit.jupiter.api.*;
import io.restassured.response.Response;

import static org.hamcrest.Matchers.*;

@Tag("user")
@DisplayName("Логин пользователя")
public class LoginUserTest {

    private final UserMethods userMethods = new UserMethods();
    private UserLogin user;
    private String accessToken;

    @BeforeEach
    void setUp() {
        String email = RandomStringUtils.randomAlphanumeric(10).toLowerCase() + "@mail.com";
        String password = RandomStringUtils.randomNumeric(8);
        String name = RandomStringUtils.randomAlphabetic(6);

        Response createResp = userMethods.createUser(new models.User(email, password, name));
        createResp.then().statusCode(200).body("success", is(true));
        user = new UserLogin(email, password);
        accessToken = createResp.jsonPath().getString("accessToken");
    }

    @Test
    @DisplayName("Успешный логин с валидными данными")
    @Description("Успешная авторизация существующего пользователя через POST /api/auth/login")
    void loginUser() {
        Response loginResp = userMethods.loginUser(user);

        loginResp.then()
                .statusCode(200)
                .body("success", is(true))
                .body("accessToken", notNullValue())
                .body("refreshToken", notNullValue());
    }

    @Test
    @DisplayName("Логин с несуществующим email")
    @Description("Проверка ошибки при логине с несуществующим пользователем")
    void loginUserIncorrectEmail() {
        UserLogin incorrectUser = new UserLogin("happyNewYear@mail.com", user.getPassword());

        Response resp = userMethods.loginUser(incorrectUser);
        resp.then()
                .statusCode(401)
                .body("success", is(false))
                .body("message", is("email or password are incorrect"));
    }

    @Test
    @DisplayName("Логин с неверным паролем")
    @Description("Проверка ошибки при логине с неправильным паролем")
    void loginUserIncorrectPassword() {
        UserLogin incorrectPassword = new UserLogin(user.getEmail(), "happyNewYearPassword");

        Response resp = userMethods.loginUser(incorrectPassword);
        resp.then()
                .statusCode(401)
                .body("success", is(false))
                .body("message", is("email or password are incorrect"));
    }

    @Test
    @DisplayName("Логин без email")
    @Description("Проверка ошибки при отсутствии email в запросе логина")
    void loginUserWithoutEmail() {
        UserLogin noEmail = new UserLogin(null, user.getPassword());

        Response resp = userMethods.loginUser(noEmail);
        resp.then()
                .statusCode(401)
                .body("success", is(false))
                .body("message", is("email or password are incorrect"));
    }

    @Test
    @DisplayName("Логин без пароля")
    @Description("Проверка ошибки при отсутствии пароля в запросе логина")
    void loginWithoutPassword() {
        UserLogin noPassword = new UserLogin(user.getEmail(), null);

        Response resp = userMethods.loginUser(noPassword);
        resp.then()
                .statusCode(401)
                .body("success", is(false))
                .body("message", is("email or password are incorrect"));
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