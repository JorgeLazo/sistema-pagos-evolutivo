package cl.jorgelazo.sistemapagos.pagos.infrastructure;

import cl.jorgelazo.sistemapagos.pagos.api.PagoAprobadoEvent;
import cl.jorgelazo.sistemapagos.shared.config.RabbitMqConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class PagoEventRabbitPublisher {

    private static final Logger log = LoggerFactory.getLogger(PagoEventRabbitPublisher.class);

    private final RabbitTemplate rabbitTemplate;

    public PagoEventRabbitPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publicarEnRabbit(PagoAprobadoEvent event) {
        rabbitTemplate.convertAndSend(
                RabbitMqConfig.EXCHANGE_PAGOS,
                RabbitMqConfig.ROUTING_KEY_PAGO_APROBADO,
                event
        );
        log.info("📤 [RABBITMQ PRODUCER] Evento enviado al broker -> Pago ID: {}", event.pagoId());
    }
}
