import Listeners.MyListener;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.hamcrest.Matchers;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;


import static io.restassured.RestAssured.when;

public class Carts {
    public String Base_URl = "https://simple-grocery-store-api.click";

    @BeforeClass
    public void setup() {
        RestAssured.filters(new MyListener());
    }

   @Test (priority = 1)
    public void createNewCart() {
       Response Response = RestAssured
               .given()
               .baseUri(Base_URl)
               .header("Content-Type", "application/json")
               .when()
               .post("/carts").then().extract().response();
       Response.prettyPrint();
       Response.then().statusCode(201);
       Response.then().body("created", Matchers.equalTo(true));
       Response.then().body("cartId", Matchers.notNullValue());
       String cartId = Response.path("cartId");
       System.setProperty("cartId", cartId);
   }

   @Test(dependsOnMethods = {"createNewCart"}, priority = 2)
    public void getCartById() {
       String cartId = System.getProperty("cartId");
       Response Response = RestAssured
               .given()
               .baseUri(Base_URl)
               .header("Content-Type", "application/json").pathParam("cartId", cartId)
               .when()
               .get("/carts/{cartId}").then().extract().response();
       Response.prettyPrint();
       Response.then().statusCode(200);
   }
    @Test(dependsOnMethods = {"createNewCart"}, priority = 3)
    public void addItemToCart() {
        String cartId = System.getProperty("cartId");
        Response response = RestAssured
                .given()
                .baseUri(Base_URl)
                .header("Content-Type", "application/json")
                .pathParam("cartId", cartId)
                .body("{ \"productId\": 8554, \"quantity\": 1 }") // ✅ JSON string صحيحة
                .when()
                .post("/carts/{cartId}/items")
                .then()
                .extract()
                .response();
        response.prettyPrint();
        response.then().statusCode(201);
        response.then().body("created", Matchers.equalTo(true));
        response.then().body("itemId", Matchers.instanceOf(Integer.class));
        int itemId = response.path("itemId");
        System.setProperty("itemId", String.valueOf(itemId));
    }
    @Test(dependsOnMethods = {"addItemToCart"}, priority = 4)
    public void addTheSameProductToCart() {
        String cartId = System.getProperty("cartId");
        Response response = RestAssured
                .given()
                .baseUri(Base_URl)
                .header("Content-Type", "application/json")
                .pathParam("cartId", cartId)
                .body("{ \"productId\": 8554, \"quantity\": 1 }")
                .when()
                .post("/carts/{cartId}/items")
                .then()
                .extract()
                .response();
        response.prettyPrint();
        response.then().statusCode(400);
    }
    @Test(dependsOnMethods = {"addItemToCart"} , priority = 5)
    public void modifyItemInTheCart() {
        String cartId = System.getProperty("cartId");
        int itemId = Integer.parseInt(System.getProperty("itemId"));
        Response response = RestAssured
                .given()
                .baseUri(Base_URl)
                .header("Content-Type", "application/json")
                .pathParam("cartId", cartId)
                .pathParam("itemId", itemId)
                .body("{ \"quantity\": 1 }")
                .when()
                .patch("/carts/{cartId}/items/{itemId}")
                .then()
                .extract()
                .response();
        response.prettyPrint();
        response.then().statusCode(204);
    }
    @Test(dependsOnMethods = {"addItemToCart"}, priority = 6)
    public void modifyItemInTheCartWithMissingItemId() {
        String cartId = System.getProperty("cartId");
        Response response = RestAssured
                .given()
                .baseUri(Base_URl)
                .header("Content-Type", "application/json")
                .pathParam("cartId", cartId)
                .body("{ \"quantity\": 1 }")
                .when()
                .patch("/carts/{cartId}/items")
                .then()
                .extract()
                .response();
        response.prettyPrint();
        response.then().statusCode(404);
        response.then().body("error", Matchers.equalTo("The resource could not be found. Check your endpoint and request method."));
    }
    @Test(dependsOnMethods = {"addItemToCart"}, priority = 7)
    public void modifyItemInTheCartWithMissingQuantity() {
        String cartId = System.getProperty("cartId");
        int itemId = Integer.parseInt(System.getProperty("itemId"));
        Response response = RestAssured
                .given()
                .baseUri(Base_URl)
                .header("Content-Type", "application/json")
                .pathParam("cartId", cartId)
                .pathParam("itemId", itemId)
                .body("{ \"quantity\": }")
                .when()
                .patch("/carts/{cartId}/items/{itemId}")
                .then()
                .extract()
                .response();
        response.prettyPrint();
        response.then().statusCode(400);
    }
    @Test(dependsOnMethods = {"addItemToCart"}, priority = 8)
    public void replaceItemInTheCart() {
        String cartId = System.getProperty("cartId");
        int itemId = Integer.parseInt(System.getProperty("itemId"));
        Response response = RestAssured
                .given()
                .baseUri(Base_URl)
                .header("Content-Type", "application/json")
                .pathParam("cartId", cartId)
                .pathParam("itemId", itemId)
                .body("{ \"productId\": 8554}")
                .when()
                .put("/carts/{cartId}/items/{itemId}")
                .then()
                .extract()
                .response();
        response.prettyPrint();
        response.then().statusCode(204);
    }
    @Test(dependsOnMethods = {"addItemToCart"}, priority = 9)
    public void replaceItemInTheCartWithMissingCartId() {
        int itemId = Integer.parseInt(System.getProperty("itemId"));
        Response response = RestAssured
                .given()
                .baseUri(Base_URl)
                .header("Content-Type", "application/json")
                .pathParam("itemId", itemId)
                .body("{ \"productId\": 8554}")
                .when()
                .put("/carts/items/{itemId}")
                .then()
                .extract()
                .response();
        response.prettyPrint();
        response.then().statusCode(404);
    }
    @Test(dependsOnMethods = {"addItemToCart"}, priority = 10)
    public void replaceItemInTheCartWithMissingProductId() {
        String cartId = System.getProperty("cartId");
        int itemId = Integer.parseInt(System.getProperty("itemId"));
        Response response = RestAssured
                .given()
                .baseUri(Base_URl)
                .header("Content-Type", "application/json")
                .pathParam("cartId", cartId)
                .pathParam("itemId", itemId).
                body("{ \"productId\": }")
                .when()
                .put("/carts/{cartId}/items/{itemId}")
                .then()
                .extract()
                .response();
        response.prettyPrint();
        response.then().statusCode(400);
    }
    @Test (priority = 11)
    public void getCartWithInvalidId() {
        Response Response = RestAssured
                .given()
                .baseUri(Base_URl)
                .header("Content-Type", "application/json")
                .pathParam("cartId", 123456789)
                .when()
                .get("/carts/{cartId}").then().extract().response();
        Response.prettyPrint();
        Response.then().statusCode(404);
    }
    @Test(dependsOnMethods = {"addItemToCart"}, priority = 12)
    public void  getItemsInTheCart() {
        String cartId = System.getProperty("cartId");
        Response response = RestAssured
                .given()
                .baseUri(Base_URl)
                .header("Content-Type", "application/json")
                .pathParam("cartId", cartId)
                .when()
                .get("/carts/{cartId}/items")
                .then()
                .extract()
                .response();
        response.prettyPrint();
        response.then().statusCode(200);
        response.then().body("[0].productId", Matchers.instanceOf(Integer.class));
        response.then().body("[0].id", Matchers.instanceOf(Integer.class));
        response.then().body("[0].quantity", Matchers.instanceOf(Integer.class));

    }
    @Test(dependsOnMethods = {"addItemToCart"}, priority = 13)
    public void  deleteItemFromCart() {
        String cartId = System.getProperty("cartId");
        int itemId = Integer.parseInt(System.getProperty("itemId"));
        Response response = RestAssured
                .given()
                .baseUri(Base_URl)
                .header("Content-Type", "application/json")
                .pathParam("cartId", cartId)
                .pathParam("itemId", itemId)
                .when()
                .delete("/carts/{cartId}/items/{itemId}")
                .then()
                .extract()
                .response();
        response.prettyPrint();
        response.then().statusCode(204);
    }
    @Test(dependsOnMethods = {"addItemToCart"}, priority = 14)
    public void  deleteNotExistItemFromCart() {
        String cartId = System.getProperty("cartId");
        int itemId = Integer.parseInt(System.getProperty("itemId"));
        Response response = RestAssured
                .given()
                .baseUri(Base_URl)
                .header("Content-Type", "application/json")
                .pathParam("cartId", cartId)
                .pathParam("itemId", 123456789)
                .when()
                .delete("/carts/{cartId}/items/{itemId}")
                .then()
                .extract()
                .response();
        response.prettyPrint();
        response.then().statusCode(404);
    }
    @Test(dependsOnMethods = {"createNewCart"}, priority = 15)
    public void addItemToCartAgain() {
        String cartId = System.getProperty("cartId");
        Response response = RestAssured
                .given()
                .baseUri(Base_URl)
                .header("Content-Type", "application/json")
                .pathParam("cartId", cartId)
                .body("{ \"productId\": 8554, \"quantity\": 1 }") // ✅ JSON string صحيحة
                .when()
                .post("/carts/{cartId}/items")
                .then()
                .extract()
                .response();
        response.prettyPrint();
        response.then().statusCode(201);
        response.then().body("created", Matchers.equalTo(true));
        response.then().body("itemId", Matchers.instanceOf(Integer.class));
        int itemId = response.path("itemId");
        System.setProperty("itemId", String.valueOf(itemId));
    }


}
