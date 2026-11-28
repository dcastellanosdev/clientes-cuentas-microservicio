package com.clientescuentas.infrastructure.adapter.out.persistence.repository;

import com.clientescuentas.infrastructure.adapter.out.persistence.entity.CuentaBancariaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CuentaBancariaJpaRepository extends JpaRepository<CuentaBancariaEntity, Long> {
}
