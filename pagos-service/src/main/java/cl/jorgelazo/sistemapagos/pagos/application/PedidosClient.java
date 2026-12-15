package cl.jorgelazo.sistemapagos.pagos.application;

import java.math.BigDecimal;

public interface PedidosClient {
    record PedidoDto(Long id, BigDecimal monto, String moneda, String estado) {}

    PedidoDto obtenerPedido(Long pedidoId, String bearerToken);
    void confirmarPagoPedido(Long pedidoId, String bearerToken);
}
