package com.clientescuentas.infrastructure.adapter.out.persistence.repository;

import com.clientescuentas.infrastructure.adapter.out.persistence.entity.ClienteEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ClienteJpaRepository extends JpaRepository<ClienteEntity, String> {

    @Query("""
            SELECT DISTINCT c
            FROM ClienteEntity c
            LEFT JOIN FETCH c.cuentas
            ORDER BY c.dni ASC
            """)
    List<ClienteEntity> findAllWithCuentas();

    @Query("""
            SELECT DISTINCT c
            FROM ClienteEntity c
            LEFT JOIN FETCH c.cuentas
            WHERE c.fechaNacimiento <= :fechaNacimientoMaxima
            ORDER BY c.dni ASC
            """)
    List<ClienteEntity> findMayoresDeEdadWithCuentas(@Param("fechaNacimientoMaxima") LocalDate fechaNacimientoMaxima);

    @Query("""
            SELECT DISTINCT c
            FROM ClienteEntity c
            JOIN FETCH c.cuentas
            WHERE c.dni IN (
                SELECT cb.cliente.dni
                FROM CuentaBancariaEntity cb
                GROUP BY cb.cliente.dni
                HAVING SUM(cb.total) > :cantidadMinima
            )
            ORDER BY c.dni ASC
            """)
    List<ClienteEntity> findConSumaCuentasSuperiorA(@Param("cantidadMinima") Double cantidadMinima);

    @Query("""
            SELECT c
            FROM ClienteEntity c
            LEFT JOIN FETCH c.cuentas
            WHERE c.dni = :dni
            """)
    Optional<ClienteEntity> findByDniWithCuentas(@Param("dni") String dni);
}
