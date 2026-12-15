package cl.jorgelazo.sistemapagos.pedidos.api;

public interface PedidosApi {
    PedidoResponse obtenerPedido(Long pedidoId);
    void confirmarPagoPedido(Long pedidoId);
}
