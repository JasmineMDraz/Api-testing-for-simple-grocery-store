package Listeners;


import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;

public class MyListener implements Filter {

    @Override
    public Response filter(FilterableRequestSpecification request,
                           FilterableResponseSpecification response,
                           FilterContext context) {

        System.out.println("API Request Started");
        System.out.println("Method: " + request.getMethod());
        System.out.println("URL: " + request.getURI());
        System.out.println("Body: " + request.getBody());

        Response res = context.next(request, response);

        System.out.println("API Response");
        System.out.println("Status Code: " + res.getStatusCode());
        System.out.println("Response Body: " + res.getBody().asPrettyString());


        return res;
    }
}
