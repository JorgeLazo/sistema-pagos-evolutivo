package cl.jorgelazo.sistemapagos.pagos.api;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record PagoAprobadoEvent(
        Long pagoId,
        Long pedidoId,
        BigDecimal monto,
        String moneda,
        OffsetDateTime aprobadoEn
) {
}
