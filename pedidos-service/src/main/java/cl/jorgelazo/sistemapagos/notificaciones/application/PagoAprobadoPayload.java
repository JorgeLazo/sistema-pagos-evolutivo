package cl.jorgelazo.sistemapagos.notificaciones.application;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record PagoAprobadoPayload(
        Long pagoId,
        Long pedidoId,
        BigDecimal monto,
        String moneda,
        OffsetDateTime aprobadoEn
) {
}
