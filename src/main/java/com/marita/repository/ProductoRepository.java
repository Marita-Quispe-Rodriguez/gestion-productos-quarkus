package com.marita.repository;

import com.marita.entity.Producto;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped
public class ProductoRepository implements PanacheRepository<Producto> {

    public List<Producto> listarActivos() {
        return list("activo", true);
    }

    public List<Producto> buscarPorNombre(String nombre) {
        return list("LOWER(nombre) LIKE LOWER(?1)", "%" + nombre + "%");
    }
}