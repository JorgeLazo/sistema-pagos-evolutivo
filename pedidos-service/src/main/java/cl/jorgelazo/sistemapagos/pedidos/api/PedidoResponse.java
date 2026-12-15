package cl.jorgelazo.sistemapagos.pedidos.api;

import cl.jorgelazo.sistemapagos.pedidos.domain.EstadoPedido;
import cl.jorgelazo.sistemapagos.pedidos.infrastructure.PedidoEntity;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record PedidoResponse(
        Long id,
        Long clienteId,
        BigDecimal monto,
        String moneda,
        EstadoPedido estado,
        OffsetDateTime creadoEn
) {
    public static PedidoResponse desde(PedidoEntity entity) {
        return new PedidoResponse(
                entity.getId(),
                entity.getClienteId(),
                entity.getMonto(),
                entity.getMoneda(),
                entity.getEstado(),
                entity.getCreadoEn()
        );
    }
}
