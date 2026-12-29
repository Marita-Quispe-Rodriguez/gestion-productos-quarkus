package com.marita.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "productos")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, length = 100)
    public String nombre;

    @Column(length = 255)
    public String descripcion;

    @Column(nullable = false, precision = 10, scale = 2)
    public BigDecimal precio;

    @Column(nullable = false)
    public Integer stock;

    @Column(nullable = false)
    public Boolean activo = true;

}