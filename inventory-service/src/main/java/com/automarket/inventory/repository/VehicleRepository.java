package com.automarket.inventory.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

public interface VehicleRepository extends
        JpaRepository<Vehicle, UUID>,
        JpaSpecificationExecutor<Vehicle>
{}

/* New methods
* public interface JpaSpecificationExecutor<T> {

    // Encuentra una única entidad que cumpla la especificación
    Optional<T> findOne(Specification<T> spec);

    // Encuentra todas las entidades que cumplan la especificación
    List<T> findAll(Specification<T> spec);

    // Con paginación
    Page<T> findAll(Specification<T> spec, Pageable pageable);

    // Con ordenamiento
    List<T> findAll(Specification<T> spec, Sort sort);

    // Cuenta cuántas entidades cumplen la especificación
    long count(Specification<T> spec);

    // Elimina todas las que cumplan la especificación
    void deleteAll(Specification<T> spec);
}
*
* */