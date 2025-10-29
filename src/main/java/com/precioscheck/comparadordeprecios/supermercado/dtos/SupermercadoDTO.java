package com.precioscheck.comparadordeprecios.supermercado.dtos;

/**
 * SupermercadoDTO: Objeto de Transferencia de Datos.
 * Este objeto actúa como contrato público de la API. Solo contiene los campos
 * que deben ser expuestos al frontend (id y nombre), protegiendo la entidad JPA
 * de la base de datos de ser expuesta directamente.
 */

public record SupermercadoDTO(Long id, String nombre) {
    // record pone los atributos con final, constructor y los getters. Versión java 17+
}
