package com.university.microservices.pagos_service.repository;

import com.university.microservices.pagos_service.model.Pago;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PagoRepository extends JpaRepository<Pago, String> {
    Optional<Pago> findByOrdenId(String ordenId);
}
