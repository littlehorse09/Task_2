package ordersTest;

import methods.OrderMethods;
import methods.UserMethods;
import models.User;
import io.qameta.allure.Description;
import org.apache.commons.lang3.RandomStringUtils;
import org.junit.jupiter.api.*;
import io.restassured.response.Response;

import static org.hamcrest.Matchers.*;

@Tag("order")
@DisplayName("Получение заказов пользователя")
public class GetUserOrdersTest {

    private final UserMethods userMethods = new UserMethods();
    private final OrderMethods orderMethods = new OrderMethods();
    private String accessToken;

    @BeforeEach
    void setUp() {
        String email = RandomStringUtils.randomAlphanumeric(10).toLowerCase() + "@mail.ru";
        String password = RandomStringUtils.randomNumeric(8);
        String name = RandomStringUtils.randomAlphabetic(6);

        Response createUserResp = userMethods.createUser(new User(email, password, name));
        createUserResp.then().statusCode(200).body("success", is(true));
        accessToken = createUserResp.jsonPath().getString("accessToken");
    }

    @Test
    @DisplayName("Получение заказов авторизованного пользователя")
    @Description("Успешное получение заказов авторизованного пользователя")
    void getUserOrdersAuthorized() {
        Response resp = orderMethods.getUserOrders(accessToken);
        resp.then()
                .statusCode(200)
                .body("success", is(true))
                .body("orders", notNullValue());
    }

    @Test
    @DisplayName("Получение заказов без авторизации")
    @Description("Получение заказов без авторизации возвращает ошибку авторизации")
    void getUserOrdersUnauthorized() {
        Response resp = orderMethods.getUserOrdersUnauthorized();
        resp.then()
                .statusCode(401)
                .body("success", is(false))
                .body("message", containsString("You should be authorised"));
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
