package tests;

import base.BaseTest;
import io.restassured.RestAssured;
import io.restassured.module.jsv.JsonSchemaValidator;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class UserApiTest extends BaseTest {

    @Test
    public void validateUserListSchema(){

        RestAssured
                .given()
                .when()
                .get("/users?page=2")
                .then()
                .statusCode(200)
                .body(JsonSchemaValidator.matchesJsonSchemaInClasspath("schemas/user-list-schema.json"));
    }

    @Test
    public void validateUserDataTypes(){

        Response response = RestAssured
                .given()
                .when()
                .get("/users?page=2")
                .then()
                .statusCode(200)
                .extract().response();

        assertThat(response.path("page"), instanceOf(Integer.class));
        assertThat(response.path("per_page"), instanceOf(Integer.class));
        assertThat(response.path("total"), instanceOf(Integer.class));
        assertThat(response.path("total_pages"), instanceOf(Integer.class));

        List<Map<String,Object>> users = response.path("data");

        for(Map<String,Object> user : users){

            assertThat(user.get("id"), instanceOf(Integer.class));
            assertThat(user.get("email").toString(), containsString("@"));
            assertThat(user.get("first_name"), instanceOf(String.class));
            assertThat(user.get("last_name"), instanceOf(String.class));
            assertThat(user.get("avatar").toString(), startsWith("https://"));
        }

        assertThat(response.path("support.url").toString(), startsWith("http"));
        assertThat(response.path("support.text"), instanceOf(String.class));
    }
}
