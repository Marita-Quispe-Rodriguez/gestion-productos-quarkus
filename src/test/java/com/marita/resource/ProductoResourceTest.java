package com.marita.resource;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Map;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

@QuarkusTest
public class ProductoResourceTest {

    @Inject
    DataSource dataSource;

    // Verificar la base de datos antes de cada prueba
    @BeforeEach
    void verificarBaseDeDatosDePruebas() throws SQLException {

        try (Connection conexion = dataSource.getConnection()) {

            String baseDatos = conexion.getCatalog();

            assertEquals("productos_test", baseDatos);
        }
    }

    // Generar datos para las pruebas
    private Map<String, Object> datosProducto(
            String nombre, double precio, int stock) {

        return Map.of(
                "nombre", nombre,
                "descripcion", "Producto de prueba automatizada",
                "precio", precio,
                "stock", stock
        );
    }

    // Crear un producto independiente para cada prueba
    private long crearProducto(String nombre) {

        return given()
                .contentType(ContentType.JSON)
                .body(datosProducto(nombre, 150.00, 10))
                .when()
                .post("/productos")
                .then()
                .statusCode(201)
                .extract()
                .jsonPath()
                .getLong("id");
    }

    // Prueba 1: listar productos activos
    @Test
    void listarProductosActivos() {

        long id = crearProducto("Monitor de prueba");

        given()
                .when()
                .get("/productos")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("id", hasItem((int) id))
                .body("activo", everyItem(equalTo(true)));
    }

    // Prueba 2: registrar producto válido
    @Test
    void registrarProductoValido() {

        given()
                .contentType(ContentType.JSON)
                .body(datosProducto("Laptop de prueba", 2500, 15))
                .when()
                .post("/productos")
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .body("nombre", equalTo("Laptop de prueba"))
                .body("stock", equalTo(15))
                .body("activo", equalTo(true));
    }

    // Prueba 3: buscar producto existente
    @Test
    void buscarProductoExistente() {

        long id = crearProducto("Mouse de prueba");

        given()
                .when()
                .get("/productos/{id}", id)
                .then()
                .statusCode(200)
                .body("nombre", equalTo("Mouse de prueba"))
                .body("activo", equalTo(true));
    }

    // Prueba 4: buscar producto inexistente
    @Test
    void buscarProductoInexistente() {

        long id = 999999999L;

        given()
                .when()
                .get("/productos/{id}", id)
                .then()
                .statusCode(404)
                .body("codigo", equalTo(404))
                .body("mensaje", equalTo(
                        "Producto con ID " + id + " no encontrado"
                ));
    }

    // Prueba 5: actualizar producto
    @Test
    void actualizarProducto() {

        long id = crearProducto("Teclado de prueba");

        given()
                .contentType(ContentType.JSON)
                .body(datosProducto("Teclado actualizado", 200, 25))
                .when()
                .put("/productos/{id}", id)
                .then()
                .statusCode(200)
                .body("nombre", equalTo("Teclado actualizado"))
                .body("stock", equalTo(25));

        given()
                .when()
                .get("/productos/{id}", id)
                .then()
                .statusCode(200)
                .body("nombre", equalTo("Teclado actualizado"))
                .body("stock", equalTo(25));
    }

    // Prueba 6: eliminar producto de forma lógica
    @Test
    void eliminarProducto() throws SQLException {

        long id = crearProducto("Producto para eliminar");

        given()
                .when()
                .delete("/productos/{id}", id)
                .then()
                .statusCode(204);

        try (Connection conexion = dataSource.getConnection();
             var consulta = conexion.prepareStatement(
                     "SELECT activo FROM productos WHERE id = ?")) {

            consulta.setLong(1, id);

            try (var resultado = consulta.executeQuery()) {
                assertEquals(true, resultado.next());
                assertEquals(Boolean.FALSE,
                        resultado.getObject("activo", Boolean.class));
            }
        }
    }

    // Prueba 7: rechazar nombre vacío
    @Test
    void rechazarNombreVacio() {

        given()
                .contentType(ContentType.JSON)
                .body(datosProducto("", 100, 10))
                .when()
                .post("/productos")
                .then()
                .statusCode(400)
                .body("violations.message",
                        hasItem("El nombre es obligatorio"));
    }

    // Prueba 8: rechazar precio negativo
    @Test
    void rechazarPrecioNegativo() {

        given()
                .contentType(ContentType.JSON)
                .body(datosProducto("Producto precio inválido", -100, 10))
                .when()
                .post("/productos")
                .then()
                .statusCode(400)
                .body("violations.message",
                        hasItem("El precio debe ser mayor a cero"));
    }

    // Prueba 9: rechazar stock negativo
    @Test
    void rechazarStockNegativo() {

        given()
                .contentType(ContentType.JSON)
                .body(datosProducto("Producto stock inválido", 100, -5))
                .when()
                .post("/productos")
                .then()
                .statusCode(400)
                .body("violations.message",
                        hasItem("El stock no puede ser negativo"));
    }

    // Prueba 10: buscar producto por nombre
    @Test
    void buscarProductoPorNombre() {

        String nombre = "Audifonos-" +
                UUID.randomUUID().toString().substring(0, 8);

        crearProducto(nombre);

        given()
                .queryParam("nombre", nombre)
                .when()
                .get("/productos/buscar")
                .then()
                .statusCode(200)
                .body("nombre", hasItem(nombre));
    }

    // Prueba 11: buscar sin proporcionar nombre
    @Test
    void buscarSinNombre() {

        given()
                .when()
                .get("/productos/buscar")
                .then()
                .statusCode(400);
    }

    // Prueba 12: consultar producto eliminado
    @Test
    void consultarProductoEliminado() {

        long id = crearProducto("Producto eliminado");

        given()
                .when()
                .delete("/productos/{id}", id)
                .then()
                .statusCode(204);

        given()
                .when()
                .get("/productos/{id}", id)
                .then()
                .statusCode(404)
                .body("codigo", equalTo(404))
                .body("mensaje", equalTo(
                        "Producto con ID " + id + " no encontrado"
                ));
    }

    // Prueba 13: buscar con nombre en blanco
    @Test
    void buscarConNombreEnBlanco() {

        given()
                .queryParam("nombre", "   ")
                .when()
                .get("/productos/buscar")
                .then()
                .statusCode(400);
    }
}