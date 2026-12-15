package cl.jorgelazo.sistemapagos.pagos.infrastructure;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PagoRepository extends JpaRepository<PagoEntity, Long> {
    Optional<PagoEntity> findByIdempotencyKey(String idempotencyKey);
}
