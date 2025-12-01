import Listeners.MyListener;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.hamcrest.Matchers;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

public class Register{
    public String Base_URl = "https://simple-grocery-store-api.click";
    long timeStamp = System.currentTimeMillis();
    String clientName = "Jasmine" + timeStamp;
    String clientEmail = "client" + timeStamp + "@gmail.com";
    @BeforeClass
    public void setup() {
        RestAssured.filters(new MyListener());
    }
    @Test
    public void validRegister() {
        Response resposnse = RestAssured
                .given()
                .header("Content-Type", "application/json")
                .body("{\n" +
                        "  \"clientName\": \"" + clientName + "\",\n" +
                        "  \"clientEmail\": \"" + clientEmail + "\"\n" +
                        "}")
                .when()
                .post(Base_URl + "/api-clients");
        resposnse.prettyPrint();
        resposnse.then().statusCode(201);
        resposnse.then().body("accessToken", Matchers.notNullValue());
        resposnse.then().body("accessToken", Matchers.instanceOf(String.class));

        String accessToken = resposnse.jsonPath().getString("accessToken");
        System.setProperty("accessToken", accessToken);

    }

    @Test
    public void invalidRegisterWithExistedAccount() {
        Response response = RestAssured
                .given()
                .header("Content-Type", "application/json")
                .body("{\n" +
                        "  \"clientName\": \"Jasmine\",\n" +
                        "  \"clientEmail\": \"Jasmine@gmail.com\"\n" +
                        "}")
                .when()
                .post(Base_URl + "/api-clients");

        response.prettyPrint();
        response.then().statusCode(409);
        response.then().body("error", Matchers.equalTo("API client already registered. Try a different email."));

    }

    @Test
    public void invalidRegisterWithWrongParameters() {
        Response response = RestAssured
                .given()
                .header("Content-Type", "application/json")
                .body("{\n" +
                        "  \"clientName\": \"\",\n" +
                        "  \"clientEmail\": \"\"\n" +
                        "}")
                .when()
                .post(Base_URl + "/api-clients");

        response.prettyPrint();
        response.then().statusCode(400);
        response.then().body("error", Matchers.equalTo("Invalid or missing client name."));
    }
}

