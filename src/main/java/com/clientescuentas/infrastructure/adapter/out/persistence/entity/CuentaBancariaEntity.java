package com.clientescuentas.infrastructure.adapter.out.persistence.entity;

import com.clientescuentas.domain.model.TipoCuenta;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
        name = "cuentas_bancarias",
        indexes = @Index(name = "idx_cuentas_dni_cliente", columnList = "dni_cliente")
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CuentaBancariaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "dni_cliente", nullable = false)
    private ClienteEntity cliente;

    // Permite leer la FK sin inicializar el proxy lazy de ClienteEntity en lecturas/actualizaciones directas de cuenta
    @Column(name = "dni_cliente", insertable = false, updatable = false)
    private String dniCliente;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_cuenta", nullable = false, length = 20)
    private TipoCuenta tipoCuenta;

    @Column(name = "total", nullable = false)
    private Double total;
}
