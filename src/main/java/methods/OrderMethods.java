package methods;
import constants.Constants;
import io.qameta.allure.Step;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import models.Order;
import static io.restassured.RestAssured.given;

public class OrderMethods {

    @Step("Создание заказа")
    public Response createOrder(Order order, String accessToken) {
        return given()
                .baseUri(Constants.BURGERS_URL)
                .contentType(ContentType.JSON)
                .header("Authorization", accessToken)
                .body(order)
                .when()
                .post(Constants.ORDERS);
    }

    @Step("Создание заказа (без авторизации)")
    public Response createOrderUnauthorized(Order order) {
        return given()
                .baseUri(Constants.BURGERS_URL)
                .contentType(ContentType.JSON)
                .body(order)
                .when()
                .post(Constants.ORDERS);
    }

    @Step("Получение заказа")
    public Response getUserOrders(String accessToken) {
        return given()
                .baseUri(Constants.BURGERS_URL)
                .header("Authorization", accessToken)
                .when()
                .get(Constants.ORDERS);
    }

    @Step("Получение заказа (без авторизации)")
    public Response getUserOrdersUnauthorized() {
        return given()
                .baseUri(Constants.BURGERS_URL)
                .when()
                .get(Constants.ORDERS);
    }

    @Step("Получение списка ингредиентов")
    public Response getIngredients() {
        return given()
                .baseUri(Constants.BURGERS_URL)
                .when()
                .get(Constants.INGREDIENTS);
    }
}