package cl.kibernum.TechMarket;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;
import static org.assertj.core.api.Assertions.assertThat;

public class ApiTest {


    @BeforeAll
    static void setup() {
        // Definimos la URL base de la API pública (ejemplo: JSONPlaceholder)
        RestAssured.baseURI = "https://jsonplaceholder.typicode.com";
    }

    // 1) PRUEBAS SOBRE RECURSOS PÚBLICOS
    @Test
    void testGetRecursosPublicos() {
        given()
                .when()
                .get("/posts/1")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON) //  validamos cabecera Content-Type
                .body("id", equalTo(1)) // validamos valor específico con Hamcrest
                .body("title", not(emptyString())); // validamos que no esté vacío
    }

     //2) VALIDACIÓN DE CABECERAS
     @Test
     void testVabeceras() {
         String serverHeader =
                 given()
                         .when()
                         .get("/posts/1")
                         .then()
                         .statusCode(200)
                         .extract()
                         .header("Content-Type"); // extraemos cabecera

         // Validamos con AssertJ que el header contiene "application/json"
         assertThat(serverHeader).contains("application/json");
     }

    // 3) VALIDACIONES DE CUERPO CON ASSERTJ
    @Test
    void testCuerpo() {
        String title =
                given()
                        .when()
                        .get("/posts/1")
                        .then()
                        .statusCode(200)
                        .extract()
                        .jsonPath()
                        .getString("title"); // obtenemos un campo del JSON

        // Validamos con AssertJ que el título no es nulo ni vacío
        assertThat(title).isNotNull().isNotEmpty();
    }


    // 4) PRUEBAS SOBRE RECURSOS PROTEGIDOS (CON TOKEN)
    // Nota: JSONPlaceholder no tiene endpoints protegidos,
    // así que simulamos autenticación con un header "Authorization".
    // En un escenario real, este token sería válido/inválido.

    @Test
    void testRecursosProtegidosConToken() {
        given()
                .header("Authorization", "Bearer token_valido")
                .when()
                .get("/users") // recurso protegido (ejemplo)
                .then()
                .statusCode(anyOf(is(200), is(401)));
        // si la API acepta el token, responde 200
        //si no lo acepta (porque es un fake), responde 401
    }

    // 5) VALIDAR CREACIÓN DE RECURSO (POST)

    @Test
    void testCreateResource() {
        String newPost = """
            {
              "title": "foo",
              "body": "bar",
              "userId": 1
            }
        """;

        given()
                .contentType(ContentType.JSON) // enviamos como JSON
                .body(newPost)
                .when()
                .post("/posts")
                .then()
                .statusCode(201) // validamos creación
                .body("id", notNullValue()); // validamos que el recurso tenga ID
    }

}
