package com.marita.service;

import com.marita.dto.ProductoDTO;
import com.marita.entity.Producto;
import com.marita.repository.ProductoRepository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import com.marita.exception.ProductoNoEncontradoException;

import java.util.List;

@ApplicationScoped
public class ProductoService {

    @Inject
    ProductoRepository productoRepository;

    // Listar productos activos
    public List<Producto> listarProductos() {
        return productoRepository.listarActivos();
    }

    // Buscar producto por ID
    public Producto buscarPorId(Long id) {

        Producto producto = productoRepository.findById(id);

        if (producto == null || !producto.activo) {
            throw new ProductoNoEncontradoException(id);
        }

        return producto;
    }

    // Registrar producto
    @Transactional
    public Producto registrarProducto(ProductoDTO dto) {

        Producto producto = new Producto();

        producto.nombre = dto.nombre;
        producto.descripcion = dto.descripcion;
        producto.precio = dto.precio;
        producto.stock = dto.stock;
        producto.activo = true;

        productoRepository.persist(producto);

        return producto;
    }

    // Actualizar producto
    @Transactional
    public Producto actualizarProducto(Long id, ProductoDTO dto) {

        Producto producto = buscarPorId(id);

        producto.nombre = dto.nombre;
        producto.descripcion = dto.descripcion;
        producto.precio = dto.precio;
        producto.stock = dto.stock;

        return producto;
    }

    // Eliminar producto de forma lógica
    @Transactional
    public void eliminarProducto(Long id) {

        Producto producto = buscarPorId(id);

        producto.activo = false;
    }

    // Buscar productos activos por nombre
    public List<Producto> buscarPorNombre(String nombre) {

        return productoRepository.buscarPorNombre(nombre)
                .stream()
                .filter(producto -> producto.activo)
                .toList();
    }
}