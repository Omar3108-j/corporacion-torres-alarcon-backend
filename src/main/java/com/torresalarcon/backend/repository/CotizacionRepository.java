package com.torresalarcon.backend.repository;

import com.torresalarcon.backend.entity.Cotizacion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CotizacionRepository extends JpaRepository<Cotizacion, Long> {
    java.util.List<Cotizacion> findAllByClienteMaestroId(Long clienteId);
}
