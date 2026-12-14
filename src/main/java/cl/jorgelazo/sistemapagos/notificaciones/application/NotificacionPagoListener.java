package cl.jorgelazo.sistemapagos.notificaciones.application;

import cl.jorgelazo.sistemapagos.pagos.api.PagoAprobadoEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class NotificacionPagoListener {

    private static final Logger log = LoggerFactory.getLogger(NotificacionPagoListener.class);

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void alAprobarPago(PagoAprobadoEvent event) {
        log.info("📧 [NOTIFICACIÓN POST-COMMIT] Comprobante enviado -> Pago ID: {}, Pedido ID: {}, Monto: {} {}",
                event.pagoId(), event.pedidoId(), event.monto(), event.moneda());
    }
}
