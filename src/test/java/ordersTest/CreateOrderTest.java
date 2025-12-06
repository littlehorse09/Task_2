package ordersTest;

import methods.OrderMethods;
import methods.UserMethods;
import models.Order;
import models.User;
import io.qameta.allure.Description;
import org.apache.commons.lang3.RandomStringUtils;
import org.junit.jupiter.api.*;
import io.restassured.response.Response;

import java.util.List;

import static org.hamcrest.Matchers.*;

@Tag("order")
@DisplayName("Создание заказа")
public class CreateOrderTest {

    private final OrderMethods orderMethods = new OrderMethods();
    private final UserMethods userMethods = new UserMethods();
    private String accessToken;
    private List<String> validIngredients;

    @BeforeEach
    void setUp() {
        String email = RandomStringUtils.randomAlphanumeric(10).toLowerCase() + "@mail.ru";
        String password = RandomStringUtils.randomNumeric(8);
        String name = RandomStringUtils.randomAlphabetic(6);

        Response createUserResp = userMethods.createUser(new User(email, password, name));
        createUserResp.then().statusCode(200).body("success", is(true));
        accessToken = createUserResp.jsonPath().getString("accessToken");

        Response ingredientsResp = orderMethods.getIngredients();
        ingredientsResp.then().statusCode(200).body("success", is(true));

        String bunId = ingredientsResp.jsonPath().getString("data.find { it.type == 'bun' }._id");
        String sauceId = ingredientsResp.jsonPath().getString("data.find { it.type == 'sauce' }._id");
        String mainId = ingredientsResp.jsonPath().getString("data.find { it.type == 'main' }._id");
        validIngredients = List.of(bunId, sauceId, mainId);
    }

    @Test
    @DisplayName("Создание заказа  с ингредиентами авторизованным пользователем")
    @Description("Успешное создание заказа авторизованным пользователем с токеном и валидными ингредиентами")
    void createOrderAuthorized() {
        Order order = new Order(validIngredients);

        Response resp = orderMethods.createOrder(order, accessToken);
        resp.then()
                .statusCode(200)
                .body("success", is(true))
                .body("order.number", notNullValue());
    }

    @Test
    @DisplayName("Создание заказа без ингредиентов авторизованным пользователем")
    @Description("Создание заказа без ингредиентов не должно быть доступно")
    void createOrderWithoutIngredients() {
        Order order = new Order(List.of());

        Response resp = orderMethods.createOrder(order, accessToken);
        resp.then()
                .statusCode(400)
                .body("success", is(false))
                .body("message", containsString("Ingredient ids must be provided"));
    }

    @Test
    @DisplayName("Создание заказа с несуществующим ингредиентом")
    @Description("Создание заказа с несуществующим ингредиентом возвращает 500 код")
    void createOrderIncorrectIngredient() {
        Order incorrectOrder = new Order(List.of("incorrectIngredient"));

        Response resp = orderMethods.createOrder(incorrectOrder, accessToken);
        resp.then()
                .statusCode(500)
                .body(containsString("Internal Server Error"));
    }

    @Test
    @DisplayName("Создание заказа без авторизации")
    @Description("Создание заказа без авторизации не доступно через фронт, но api позволяет это сделать")
    void createOrderUnauthorized() {
        Order order = new Order(validIngredients);

        Response resp = orderMethods.createOrderUnauthorized(order);
        resp.then()
                .statusCode(200)
                .body("success", is(true))
                .body("order.number", notNullValue());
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
