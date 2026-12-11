package cl.jorgelazo.sistemapagos.pagos.api;

import cl.jorgelazo.sistemapagos.pagos.domain.EstadoPago;
import cl.jorgelazo.sistemapagos.pagos.infrastructure.PagoEntity;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record PagoResponse(
        Long id,
        Long pedidoId,
        String idempotencyKey,
        BigDecimal monto,
        String moneda,
        EstadoPago estado,
        OffsetDateTime creadoEn
) {
    public static PagoResponse desde(PagoEntity entity) {
        return new PagoResponse(
                entity.getId(),
                entity.getPedidoId(),
                entity.getIdempotencyKey(),
                entity.getMonto(),
                entity.getMoneda(),
                entity.getEstado(),
                entity.getCreadoEn()
        );
    }
}
