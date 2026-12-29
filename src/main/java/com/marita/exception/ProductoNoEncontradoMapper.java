package com.marita.exception;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.Map;

@Provider
public class ProductoNoEncontradoMapper
        implements ExceptionMapper<ProductoNoEncontradoException> {

    @Override
    public Response toResponse(ProductoNoEncontradoException ex) {
        return Response.status(Response.Status.NOT_FOUND)
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of(
                        "codigo", 404,
                        "mensaje", ex.getMessage()
                ))
                .build();
    }
}