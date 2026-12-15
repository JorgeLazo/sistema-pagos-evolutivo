package cl.jorgelazo.sistemapagos.pagos.infrastructure;

import cl.jorgelazo.sistemapagos.pagos.application.PedidosClient;
import cl.jorgelazo.sistemapagos.shared.exception.ReglaNegocioException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
public class PedidosHttpClient implements PedidosClient {

    private static final Logger log = LoggerFactory.getLogger(PedidosHttpClient.class);
    private final RestClient restClient;

    public PedidosHttpClient(@Value("${servicios.pedidos.url}") String pedidosBaseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(pedidosBaseUrl)
                .build();
    }

    @Override
    @CircuitBreaker(name = "pedidosService", fallbackMethod = "fallbackObtenerPedido")
    public PedidoDto obtenerPedido(Long pedidoId, String bearerToken) {
        return restClient.get()
                .uri("/api/v1/pedidos/{id}", pedidoId)
                .header(HttpHeaders.AUTHORIZATION, bearerToken)
                .retrieve()
                .body(PedidoDto.class);
    }

    @Override
    @CircuitBreaker(name = "pedidosService", fallbackMethod = "fallbackConfirmarPago")
    public void confirmarPagoPedido(Long pedidoId, String bearerToken) {
        restClient.put()
                .uri("/api/v1/pedidos/{id}/confirmar-pago", pedidoId)
                .header(HttpHeaders.AUTHORIZATION, bearerToken)
                .retrieve()
                .toBodilessEntity();
    }

    public PedidoDto fallbackObtenerPedido(Long pedidoId, String bearerToken, Throwable ex) {
        log.error("Circuit Breaker activo al consultar pedido {}: {}", pedidoId, ex.getMessage());
        throw new ReglaNegocioException("El servicio de pedidos no está disponible en este momento. Intenta más tarde.");
    }

    public void fallbackConfirmarPago(Long pedidoId, String bearerToken, Throwable ex) {
        log.error("Circuit Breaker activo al confirmar pago del pedido {}: {}", pedidoId, ex.getMessage());
        throw new ReglaNegocioException("No se pudo confirmar el estado en el servicio de pedidos.");
    }
}
