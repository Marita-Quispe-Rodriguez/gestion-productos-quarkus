package com.marita.resource;

import com.marita.dto.ProductoDTO;
import com.marita.entity.Producto;
import com.marita.service.ProductoService;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;

import java.util.List;

@Path("/productos")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(
        name = "Productos",
        description = "Operaciones para la gestión de productos e inventario"
)
public class ProductoResource {

    @Inject
    ProductoService productoService;

    // Listar productos activos
    @GET
    @Operation(
            summary = "Listar productos activos",
            description = "Obtiene todos los productos activos del inventario."
    )
    @APIResponse(
            responseCode = "200",
            description = "Listado de productos obtenido correctamente",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON,
                    schema = @Schema(
                            type = SchemaType.ARRAY,
                            implementation = Producto.class
                    )
            )
    )
    public List<Producto> listarProductos() {
        return productoService.listarProductos();
    }

    // Buscar producto por ID
    @GET
    @Path("/{id}")
    @Operation(
            summary = "Buscar producto por ID",
            description = "Obtiene un producto activo mediante su identificador."
    )
    @APIResponses({
            @APIResponse(
                    responseCode = "200",
                    description = "Producto encontrado",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON,
                            schema = @Schema(implementation = Producto.class)
                    )
            ),
            @APIResponse(
                    responseCode = "404",
                    description = "Producto inexistente o inactivo",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON,
                            example = """
                                    {
                                      "codigo": 404,
                                      "mensaje": "Producto con ID 999 no encontrado"
                                    }
                                    """
                    )
            )
    })
    public Producto buscarPorId(
            @Parameter(
                    description = "Identificador único del producto",
                    required = true,
                    example = "1"
            )
            @PathParam("id") Long id) {

        return productoService.buscarPorId(id);
    }

    // Registrar producto
    @POST
    @Operation(
            summary = "Registrar un producto",
            description = "Registra un nuevo producto activo en el inventario."
    )
    @APIResponses({
            @APIResponse(
                    responseCode = "201",
                    description = "Producto registrado correctamente",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON,
                            schema = @Schema(implementation = Producto.class)
                    )
            ),
            @APIResponse(
                    responseCode = "400",
                    description = "Los datos del producto son inválidos"
            )
    })
    public Response registrarProducto(
            @NotNull @Valid ProductoDTO dto) {

        Producto producto = productoService.registrarProducto(dto);

        return Response.status(Response.Status.CREATED)
                .entity(producto)
                .build();
    }

    // Actualizar producto
    @PUT
    @Path("/{id}")
    @Operation(
            summary = "Actualizar un producto",
            description = "Modifica los datos de un producto activo."
    )
    @APIResponses({
            @APIResponse(
                    responseCode = "200",
                    description = "Producto actualizado correctamente",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON,
                            schema = @Schema(implementation = Producto.class)
                    )
            ),
            @APIResponse(
                    responseCode = "400",
                    description = "Los datos proporcionados son inválidos"
            ),
            @APIResponse(
                    responseCode = "404",
                    description = "Producto inexistente o inactivo"
            )
    })
    public Producto actualizarProducto(
            @Parameter(
                    description = "ID del producto que se desea actualizar",
                    required = true,
                    example = "2"
            )
            @PathParam("id") Long id,
            @NotNull @Valid ProductoDTO dto) {

        return productoService.actualizarProducto(id, dto);
    }

    // Eliminar producto de forma lógica
    @DELETE
    @Path("/{id}")
    @Operation(
            summary = "Eliminar un producto",
            description = "Desactiva el producto conservando su registro en la base de datos."
    )
    @APIResponses({
            @APIResponse(
                    responseCode = "204",
                    description = "Producto eliminado lógicamente"
            ),
            @APIResponse(
                    responseCode = "404",
                    description = "Producto inexistente o inactivo"
            )
    })
    public Response eliminarProducto(
            @Parameter(
                    description = "ID del producto que se desea eliminar",
                    required = true
            )
            @PathParam("id") Long id) {

        productoService.eliminarProducto(id);

        return Response.noContent().build();
    }

    // Buscar productos por nombre
    @GET
    @Path("/buscar")
    @Operation(
            summary = "Buscar productos por nombre",
            description = "Busca productos cuyo nombre coincida con el texto ingresado."
    )
    @APIResponses({
            @APIResponse(
                    responseCode = "200",
                    description = "Búsqueda realizada correctamente",
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON,
                            schema = @Schema(
                                    type = SchemaType.ARRAY,
                                    implementation = Producto.class
                            )
                    )
            ),
            @APIResponse(
                    responseCode = "400",
                    description = "El nombre es obligatorio"
            )
    })
    public List<Producto> buscarPorNombre(
            @Parameter(
                    description = "Nombre o parte del nombre del producto",
                    required = true,
                    example = "Laptop"
            )
            @QueryParam("nombre") String nombre) {

        if (nombre == null || nombre.isBlank()) {
            throw new BadRequestException("El nombre es obligatorio");
        }

        return productoService.buscarPorNombre(nombre);
    }
}