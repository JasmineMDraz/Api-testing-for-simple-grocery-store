import Listeners.MyListener;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.hamcrest.Matchers;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.util.List;

public class Orders {
    public String Base_URl = "https://simple-grocery-store-api.click";
    @BeforeClass
    public void setup() {
        RestAssured.filters(new MyListener());
    }

    @Test(priority = 1, dependsOnMethods = {"Carts.addItemToCartAgain"})
    public void createOrder() {
        String accessToken = System.getProperty("accessToken");
        String cartId = System.getProperty("cartId");

        Response response = RestAssured
                .given()
                .baseUri(Base_URl)
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + accessToken)
                .body("{\"cartId\": \"" + cartId + "\", \"customerName\": \"jasmine\"}")
                .when()
                .post("/orders")
                .then()
                .extract()
                .response();

        response.prettyPrint();
        response.then().statusCode(201);
        response.then().body("created", Matchers.equalTo(true));
        response.then().body("orderId", Matchers.notNullValue());
        response.then().body("orderId", Matchers.instanceOf(String.class));
        String orderId = response.jsonPath().getString("orderId");
        System.setProperty("orderId", orderId);
    }

    @Test(dependsOnMethods = {"createOrder"}, priority = 2)
    public void UpdateOrder() {
        String accessToken = System.getProperty("accessToken");
        String orderId = System.getProperty("orderId");
        String clientName = System.getProperty("clientName");

        Response response = RestAssured
                .given()
                .baseUri(Base_URl)
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + accessToken)
                .body("{\"customerName\":\"" + clientName + "\"}")
                .pathParam("orderId", orderId)
                .when()
                .patch("/orders/{orderId}")
                .then()
                .extract()
                .response();

        response.prettyPrint();
        response.then().statusCode(204);


    }
    @Test(dependsOnMethods = {"createOrder"}, priority = 3)
    public void UpdateOrderWithInvalidAuthorizarion() {
        String accessToken = "123456wrong";
        String orderId = System.getProperty("orderId");
        String clientName = System.getProperty("clientName");

        Response response = RestAssured
                .given()
                .baseUri(Base_URl)
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + accessToken)
                .body("{\"customerName\":\"" + clientName + "\"}")
                .pathParam("orderId", orderId)
                .when()
                .patch("/orders/{orderId}")
                .then()
                .extract()
                .response();

        response.prettyPrint();
        response.then().statusCode(401);
    }
    @Test(dependsOnMethods = {"createOrder"}, priority = 4)
    public void UpdateOrderWithInvalidOrderId() {
        String accessToken = System.getProperty("accessToken");
        String orderId = "123456mlk";
        String clientName = System.getProperty("clientName");

        Response response = RestAssured
                .given()
                .baseUri(Base_URl)
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + accessToken)
                .body("{\"customerName\":\"" + clientName + "\"}")
                .pathParam("orderId", orderId)
                .when()
                .patch("/orders/{orderId}")
                .then()
                .extract()
                .response();

        response.prettyPrint();
        response.then().statusCode(404);
    }
    @Test(priority = 5)
    public void createOrderWithEmptyCart() {
        String accessToken = System.getProperty("accessToken");
        String cartId = System.getProperty("cartId");
        Response response = RestAssured
                .given()
                .baseUri(Base_URl)
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + accessToken)
                .body("{\"cartId\": \"_9kD6LPb3CP9XpeBAEfrZ\", \"customerName\": \"jasmine\"}")
                .when()
                .post("/orders")
                .then()
                .extract()
                .response();

        response.prettyPrint();
        response.then().statusCode(400);
        response.then().body("error", Matchers.equalTo("The cart is empty."));
    }
    @Test(priority = 6)
    public void createOrderWithoutAuthorization() {
        String cartId = System.getProperty("cartId");

        Response response = RestAssured
                .given()
                .baseUri(Base_URl)
                .header("Content-Type", "application/json")
                .body("{\"cartId\": \"" + cartId + "\", \"customerName\": \"jasmine\"}")
                .when()
                .post("/orders")
                .then()
                .extract()
                .response();

        response.prettyPrint();
        response.then().statusCode(401);
    }
    @Test(priority = 7)
    public void getAllOrders() {
        String accessToken = System.getProperty("accessToken");

        Response response = RestAssured
                .given()
                .baseUri(Base_URl)
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + accessToken)
                .when()
                .get("/orders")
                .then()
                .extract()
                .response();

        response.prettyPrint();
        response.then().statusCode(200);
    }
    @Test(priority = 8)
    public void getAllOrdersWithoutAuthorization() {
        Response response = RestAssured
                .given()
                .baseUri(Base_URl)
                .header("Content-Type", "application/json")
                .when()
                .get("/orders")
                .then()
                .extract()
                .response();
        response.prettyPrint();
        response.then().statusCode(401);
    }
    @Test(priority = 9, dependsOnMethods = {"createOrder"})
    public void getOrderById() {
        String accessToken = System.getProperty("accessToken");
        String orderId = System.getProperty("orderId");
        Response response = RestAssured
                .given()
                .baseUri(Base_URl)
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + accessToken)
                .pathParam("orderId", orderId)
                .when()
                .get("/orders/{orderId}")
                .then()
                .extract()
                .response();
        response.prettyPrint();
        response.then().statusCode(200);
        response.then().body("id", Matchers.equalTo(orderId));
    }
    @Test(priority = 10, dependsOnMethods = {"createOrder"})
    public void getOrderByIdWithoutAuthorization() {
        String orderId = System.getProperty("orderId");
        Response response = RestAssured
                .given()
                .baseUri(Base_URl)
                .header("Content-Type", "application/json")
                .pathParam("orderId", orderId)
                .when()
                .get("/orders/{orderId}")
                .then()
                .extract()
                .response();
        response.prettyPrint();
        response.then().statusCode(401);
    }
    @Test(priority = 11, dependsOnMethods = {"createOrder"})
    public void getOrderDoesNotExist() {
        String accessToken = System.getProperty("accessToken");
        String orderId = "nonexistentOrderId";
        Response response = RestAssured
                .given()
                .baseUri(Base_URl)
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + accessToken)
                .pathParam("orderId", orderId)
                .when()
                .get("/orders/{orderId}")
                .then()
                .extract()
                .response();
        response.prettyPrint();
        response.then().statusCode(404);
    }

@Test(dependsOnMethods = {"createOrder"}, priority = 12)
    public void deleteOrderWithoutAuthorization(){
    String orderId = System.getProperty("orderId");
    Response response = RestAssured
            .given()
            .baseUri(Base_URl)
            .header("Content-Type", "application/json")
            .pathParam("orderId", orderId)
            .when()
            .delete("/orders/{orderId}")
            .then()
            .extract()
            .response();
    response.prettyPrint();
    response.then().statusCode(401);
}
@Test(dependsOnMethods = {"createOrder"}, priority = 13)
public  void deleteOrder(){
        String accessToken = System.getProperty("accessToken");
        String orderId = System.getProperty("orderId");
        Response response = RestAssured
                .given()
                .baseUri(Base_URl)
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + accessToken)
                .pathParam("orderId", orderId)
                .when()
                .delete("/orders/{orderId}")
                .then()
                .extract()
                .response();
        response.prettyPrint();
        response.then().statusCode(204); }

@Test(dependsOnMethods = {"deleteOrder"}, priority = 14)
public  void deleteTheSameOrderAgain(){
    String accessToken = System.getProperty("accessToken");
    String orderId = System.getProperty("orderId");
    Response response = RestAssured
            .given()
            .baseUri(Base_URl)
            .header("Content-Type", "application/json")
            .header("Authorization", "Bearer " + accessToken)
            .pathParam("orderId", orderId)
            .when()
            .delete("/orders/{orderId}")
            .then()
            .extract()
            .response();
    response.prettyPrint();
    response.then().statusCode(404);
}

}
