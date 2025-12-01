import Listeners.MyListener;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.hamcrest.Matchers;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class Products {
    public String Base_URl = "https://simple-grocery-store-api.click";
    @BeforeClass
    public void setup() {
        RestAssured.filters(new MyListener());
    }
    @Test(priority = 1 )
    public void getAllAvailableProducts(){
        Response response = RestAssured
                .given()
                .header("Content-Type", "application/json")
                .queryParam("available", "true")
                .when()
                .get(Base_URl + "/products");
        response.prettyPrint();
        response.then().statusCode(200);
        response.then().body("id[3]", Matchers.instanceOf(Integer.class));
        response.then().body("category[4]", Matchers.instanceOf(String.class));
        response.then().body("inStock[2]", Matchers.equalTo(true));

    }
    @Test(priority = 2 )
    public void getLimitedNumberOfProducts(){
        Response response = RestAssured
                .given()
                .header("Content-Type", "application/json")
                .queryParam("results", "5")
                .when()
                .get(Base_URl + "/products");
        response.prettyPrint();
        response.then().statusCode(200);
        response.then().body("id[6]", Matchers.nullValue());
    }
    @Test(priority = 3)
    public void getSpecificCategoryProducts(){
        Response response = RestAssured
                .given()
                .header("Content-Type", "application/json")
                .queryParam("category", "fresh-produce")
                .when()
                .get(Base_URl + "/products");
        response.prettyPrint();
        response.then().statusCode(200);
        response.then().body("category[2]", Matchers.equalTo("fresh-produce"));
    }
    @Test(priority = 4)
    public void getProductsWithInvalidParameters(){
        Response response = RestAssured
                .given()
                .header("Content-Type", "application/json")
                .queryParam("category", "fresh-produces")
                .when()
                .get(Base_URl + "/products");
        response.prettyPrint();
        response.then().statusCode(400);
        response.then().body("error", Matchers.containsString("Invalid value for query parameter 'category'. Must be one of: coffee, fresh-produce, meat-seafood, candy, dairy, bread-bakery, eggs"));
    }
    @Test(priority = 5)
    public void getProductById(){
        Response response = RestAssured
                .given()
                .header("Content-Type", "application/json")
                .pathParam("productId", 7395)
                .when()
                .get(Base_URl + "/products/{productId}" );
        response.prettyPrint();
        response.then().statusCode(200);
        response.then().body("id", Matchers.equalTo(7395));
    }
    @Test(priority = 6)
    public void getProductWithInvalidId(){
        Response response = RestAssured
                .given()
                .header("Content-Type", "application/json")
                .pathParam("productId", 735)
                .when()
                .get(Base_URl + "/products/{productId}" );
        response.prettyPrint();
        response.then().statusCode(404);

    }

}
