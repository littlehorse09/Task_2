package userTest;

import io.qameta.allure.Description;
import methods.UserMethods;
import models.User;
import org.apache.commons.lang3.RandomStringUtils;
import org.junit.jupiter.api.*;
import io.restassured.response.Response;

import static org.hamcrest.Matchers.*;

@Tag("user")
@DisplayName("Создание пользователя")
public class CreateUserTests {

    private final UserMethods userMethods = new UserMethods();

    private User user;
    private String accessToken;

    @BeforeEach
    void setUp() {
        String email = RandomStringUtils.randomAlphanumeric(10).toLowerCase() + "@mail.com";
        String password = RandomStringUtils.randomNumeric(8);
        String name = RandomStringUtils.randomAlphabetic(6);

        user = new User(email, password, name);
        accessToken = null;
    }

    @Test
    @DisplayName("Успешное создание пользователя")
    void createUserSuccessful() {
        Response createResp = userMethods.createUser(user);

        createResp.then()
                .statusCode(200)
                .body("success", is(true))
                .body("accessToken", not(emptyOrNullString()))
                .body("refreshToken", not(emptyOrNullString()));

        accessToken = createResp.jsonPath().getString("accessToken");
    }

    @Test
    @DisplayName("Создание пользователя, который уже зарегистрирован")
    @Description("Нельзя создать пользователя, который уже зарегистрирован")
    void createUserAlreadyExists() {

        Response first = userMethods.createUser(user);
        first.then()
                .statusCode(200)
                .body("success", is(true));

        accessToken = first.jsonPath().getString("accessToken");

        Response second = userMethods.createUser(user);
        second.then()
                .statusCode(403)
                .body("success", is(false))
                .body("message", is("User already exists"));
    }

    @Test
    @DisplayName("Создание пользователя без обязательного поля email")
    @Description("Нельзя создать пользователя без обязательного поля email")
    void createUserWithoutEmail() {
        User noEmail = new User(null, user.getPassword(), user.getName());

        Response resp = userMethods.createUser(noEmail);
        resp.then()
                .statusCode(403)
                .body("success", is(false))
                .body("message", is("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Создание пользователя без обязательного поля password")
    @Description("Нельзя создать пользователя без обязательного поля password")
    void createUserWithoutPassword() {
        User noPassword = new User(user.getEmail(), null, user.getName());

        Response resp = userMethods.createUser(noPassword);
        resp.then()
                .statusCode(403)
                .body("success", is(false))
                .body("message", is("Email, password and name are required fields"));
    }

    @Test
    @DisplayName("Создание пользователя без обязательного поля name")
    @Description("Нельзя создать пользователя без обязательного поля name")
    void createUserWithoutName() {
        User noName = new User(user.getEmail(), user.getPassword(), null);

        Response resp = userMethods.createUser(noName);
        resp.then()
                .statusCode(403)
                .body("success", is(false))
                .body("message", is("Email, password and name are required fields"));
    }

    @AfterEach
    void deleteUser() {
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