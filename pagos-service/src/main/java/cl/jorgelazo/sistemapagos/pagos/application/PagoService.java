package cl.jorgelazo.sistemapagos.pagos.application;

import cl.jorgelazo.sistemapagos.pagos.api.CrearPagoRequest;
import cl.jorgelazo.sistemapagos.pagos.api.PagoAprobadoEvent;
import cl.jorgelazo.sistemapagos.pagos.api.PagoResponse;
import cl.jorgelazo.sistemapagos.pagos.domain.EstadoPago;
import cl.jorgelazo.sistemapagos.pagos.infrastructure.PagoEntity;
import cl.jorgelazo.sistemapagos.pagos.infrastructure.PagoRepository;
import cl.jorgelazo.sistemapagos.shared.exception.ReglaNegocioException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class PagoService {

    private static final Logger log = LoggerFactory.getLogger(PagoService.class);

    private final PagoRepository pagoRepository;
    private final PedidosClient pedidosClient;
    private final ApplicationEventPublisher eventPublisher;

    public PagoService(
            PagoRepository pagoRepository,
            PedidosClient pedidosClient,
            ApplicationEventPublisher eventPublisher) {
        this.pagoRepository = pagoRepository;
        this.pedidosClient = pedidosClient;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public PagoResponse procesarPago(String idempotencyKey, String authHeader, CrearPagoRequest request) {
        String llaveLimpia = idempotencyKey.trim();

        Optional<PagoEntity> pagoExistente = pagoRepository.findByIdempotencyKey(llaveLimpia);
        if (pagoExistente.isPresent()) {
            log.info("Reintento idempotente detectado para Idempotency-Key={}", llaveLimpia);
            return PagoResponse.desde(pagoExistente.get());
        }

        // Llamada HTTP protegida con Circuit Breaker hacia pedidos-service
        PedidosClient.PedidoDto pedido = pedidosClient.obtenerPedido(request.pedidoId(), authHeader);
        if (!"CREADO".equals(pedido.estado())) {
            throw new ReglaNegocioException("El pedido " + pedido.id() + " ya fue procesado (estado: " + pedido.estado() + ")");
        }

        PagoEntity nuevoPago = new PagoEntity(
                pedido.id(),
                llaveLimpia,
                pedido.monto(),
                pedido.moneda(),
                EstadoPago.APROBADO
        );
        PagoEntity pagoGuardado = pagoRepository.save(nuevoPago);

        // Confirmamos el pago en pedidos-service por HTTP
        pedidosClient.confirmarPagoPedido(pedido.id(), authHeader);

        // Publicamos el evento hacia RabbitMQ tras el COMMIT
        eventPublisher.publishEvent(new PagoAprobadoEvent(
                pagoGuardado.getId(),
                pagoGuardado.getPedidoId(),
                pagoGuardado.getMonto(),
                pagoGuardado.getMoneda(),
                pagoGuardado.getCreadoEn()
        ));

        log.info("Pago aprobado id={} para pedidoId={}", pagoGuardado.getId(), pedido.id());
        return PagoResponse.desde(pagoGuardado);
    }
}
