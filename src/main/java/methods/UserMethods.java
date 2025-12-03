package methods;
import constants.Constants;
import io.qameta.allure.Step;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import models.User;
import models.UserLogin;
import static io.restassured.RestAssured.given;

public class UserMethods {

    @Step("Создание пользователя")
    public Response createUser(User user) {
        return given()
                .baseUri(Constants.BURGERS_URL)
                .contentType(ContentType.JSON)
                .body(user)
                .when()
                .post(Constants.USER_REGISTER);
    }

    @Step("Логин пользователя")
    public Response loginUser(UserLogin userLogin) {
        return given()
                .baseUri(Constants.BURGERS_URL)
                .contentType(ContentType.JSON)
                .body(userLogin)
                .when()
                .post(Constants.USER_LOGIN);
    }

    @Step("Изменение данных пользователя")
    public Response updateUser(User user, String accessToken) {
        return given()
                .baseUri(Constants.BURGERS_URL)
                .contentType(ContentType.JSON)
                .header("Authorization", accessToken)
                .body(user)
                .when()
                .patch(Constants.USER);
    }

    @Step("Изменение данных пользователя (без авторизации)")
    public Response updateUserUnauthorized(User user) {
        return given()
                .baseUri(Constants.BURGERS_URL)
                .contentType(ContentType.JSON)
                .body(user)
                .when()
                .patch(Constants.USER);
    }

    @Step("Получение данных пользователя")
    public Response getUser(String accessToken) {
        return given()
                .baseUri(Constants.BURGERS_URL)
                .header("Authorization", accessToken)
                .when()
                .get(Constants.USER);
    }

    @Step("Получение данных пользователя (без авторизации)")
    public Response getUserUnauthorized() {
        return given()
                .baseUri(Constants.BURGERS_URL)
                .when()
                .get(Constants.USER);
    }

    @Step("Удаление пользователя")
    public Response deleteUser(String accessToken) {
        return given()
                .baseUri(Constants.BURGERS_URL)
                .header("Authorization", accessToken)
                .when()
                .delete(Constants.USER);
    }
}
