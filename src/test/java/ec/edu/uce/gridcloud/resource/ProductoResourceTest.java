package ec.edu.uce.gridcloud.resource;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;

import static io.restassured.RestAssured.given;
import static org.hamcrest.CoreMatchers.notNullValue;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;

@QuarkusTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ProductoResourceTest {

    @Test
    @Order(1)
    void testHealthCheck() {
        given()
            .when().get("/health")
            .then()
            .statusCode(200)
            .header("X-EC2-Hostname", notNullValue())
            .header("X-EC2-Private-IP", notNullValue())
            .body("instancia.hostname", notNullValue())
            .body("instancia.ipPrivada", notNullValue())
            .body("datos.estado", equalTo("UP"));
    }

    @Test
    @Order(2)
    void testCicloCompletoCrud() {
        Integer idCreado = given()
            .contentType(ContentType.JSON)
            .body("""
                {
                  "nombre": "Laptop ThinkPad T14",
                  "categoria": "Computación",
                  "precio": 1250.50,
                  "stock": 15,
                  "descripcion": "Laptop empresarial 16GB RAM 512GB NVMe"
                }
                """)
            .when().post("/productos")
            .then()
            .statusCode(201)
            .body("instancia.hostname", notNullValue())
            .body("instancia.ipPrivada", notNullValue())
            .body("datos.id", notNullValue())
            .body("datos.nombre", equalTo("Laptop ThinkPad T14"))
            .extract().path("datos.id");

        given()
            .when().get("/productos")
            .then()
            .statusCode(200)
            .body("instancia.hostname", notNullValue())
            .body("datos.size()", greaterThanOrEqualTo(1));

        given()
            .when().get("/productos/" + idCreado)
            .then()
            .statusCode(200)
            .body("instancia.ipPrivada", notNullValue())
            .body("datos.categoria", equalTo("Computación"));

        given()
            .contentType(ContentType.JSON)
            .body("""
                {
                  "nombre": "Laptop ThinkPad T14 Gen 5",
                  "categoria": "Computación",
                  "precio": 1399.99,
                  "stock": 12,
                  "descripcion": "Actualizado a Gen 5 con 32GB RAM"
                }
                """)
            .when().put("/productos/" + idCreado)
            .then()
            .statusCode(200)
            .body("instancia.hostname", notNullValue())
            .body("datos.nombre", equalTo("Laptop ThinkPad T14 Gen 5"))
            .body("datos.stock", equalTo(12));

        given()
            .when().delete("/productos/" + idCreado)
            .then()
            .statusCode(200)
            .body("instancia.hostname", notNullValue())
            .body("datos.idEliminado", equalTo(idCreado));

        given()
            .when().get("/productos/" + idCreado)
            .then()
            .statusCode(404)
            .body("instancia.hostname", notNullValue());
    }
}
