package cl.jorgelazo.sistemapagos.notificaciones.application;

import cl.jorgelazo.sistemapagos.pagos.api.PagoAprobadoEvent;
import cl.jorgelazo.sistemapagos.shared.config.RabbitMqConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class NotificacionPagoListener {

    private static final Logger log = LoggerFactory.getLogger(NotificacionPagoListener.class);

    @RabbitListener(queues = RabbitMqConfig.QUEUE_NOTIFICACIONES)
    public void alAprobarPago(PagoAprobadoEvent event) {
        log.info("📥 [RABBITMQ CONSUMER] Comprobante procesado asíncronamente -> Pago ID: {}, Pedido ID: {}, Monto: {} {}",
                event.pagoId(), event.pedidoId(), event.monto(), event.moneda());
    }
}
