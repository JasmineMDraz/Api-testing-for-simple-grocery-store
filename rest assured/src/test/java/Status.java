import Listeners.MyListener;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.hamcrest.Matchers;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class Status {
    @BeforeClass
    public void setup() {
        RestAssured.filters(new MyListener());
    }
    @Test
    public void StatusCode(){
        Response response = RestAssured
                .given()
                .when()
                .get("https://simple-grocery-store-api.click/status");
        response.prettyPrint();
        response.then().statusCode(200);
        response.then().body("status", Matchers .equalTo("UP"));

    }
}
