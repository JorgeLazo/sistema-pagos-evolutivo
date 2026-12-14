package cl.jorgelazo.sistemapagos.pagos.application;

import cl.jorgelazo.sistemapagos.pagos.api.CrearPagoRequest;
import cl.jorgelazo.sistemapagos.pagos.api.PagoAprobadoEvent;
import cl.jorgelazo.sistemapagos.pagos.api.PagoResponse;
import cl.jorgelazo.sistemapagos.pagos.domain.EstadoPago;
import cl.jorgelazo.sistemapagos.pagos.infrastructure.PagoEntity;
import cl.jorgelazo.sistemapagos.pagos.infrastructure.PagoRepository;
import cl.jorgelazo.sistemapagos.pedidos.api.PedidoResponse;
import cl.jorgelazo.sistemapagos.pedidos.api.PedidosApi;
import cl.jorgelazo.sistemapagos.pedidos.domain.EstadoPedido;
import cl.jorgelazo.sistemapagos.shared.exception.ReglaNegocioException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PagoServiceTest {

    @Mock
    private PagoRepository pagoRepository;

    @Mock
    private PedidosApi pedidosApi;

    @Mock
    private ApplicationEventPublisher eventPublisher;

    @InjectMocks
    private PagoService pagoService;

    @Test
    void deberiaAprobarPagoConfirmarPedidoYPublicarEventoCuandoEsPrimeraVez() {
        String key = "tx-100";
        CrearPagoRequest request = new CrearPagoRequest(1L);
        PedidoResponse pedidoCreado = new PedidoResponse(
                1L, 2001L, new BigDecimal("50000"), "CLP", EstadoPedido.CREADO, OffsetDateTime.now()
        );

        when(pagoRepository.findByIdempotencyKey(key)).thenReturn(Optional.empty());
        when(pedidosApi.obtenerPedido(1L)).thenReturn(pedidoCreado);
        when(pagoRepository.save(any(PagoEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        PagoResponse respuesta = pagoService.procesarPago(key, request);

        assertNotNull(respuesta);
        assertEquals(EstadoPago.APROBADO, respuesta.estado());

        verify(pagoRepository, times(1)).save(any(PagoEntity.class));
        verify(pedidosApi, times(1)).confirmarPagoPedido(1L);
        verify(eventPublisher, times(1)).publishEvent(any(PagoAprobadoEvent.class));
    }

    @Test
    void deberiaDevolverPagoExistenteSinVolverACobrarNiPublicarEventoEnReintento() {
        String key = "tx-100";
        CrearPagoRequest request = new CrearPagoRequest(1L);
        PagoEntity pagoPrevio = new PagoEntity(1L, key, new BigDecimal("50000"), "CLP", EstadoPago.APROBADO);

        when(pagoRepository.findByIdempotencyKey(key)).thenReturn(Optional.of(pagoPrevio));

        PagoResponse respuesta = pagoService.procesarPago(key, request);

        assertEquals(key, respuesta.idempotencyKey());
        verify(pagoRepository, never()).save(any());
        verifyNoInteractions(pedidosApi);
        verifyNoInteractions(eventPublisher);
    }

    @Test
    void deberiaLanzarReglaNegocioExceptionCuandoPedidoYaEstaPagado() {
        String key = "tx-nueva";
        CrearPagoRequest request = new CrearPagoRequest(1L);
        PedidoResponse pedidoYaPagado = new PedidoResponse(
                1L, 2001L, new BigDecimal("50000"), "CLP", EstadoPedido.PAGADO, OffsetDateTime.now()
        );

        when(pagoRepository.findByIdempotencyKey(key)).thenReturn(Optional.empty());
        when(pedidosApi.obtenerPedido(1L)).thenReturn(pedidoYaPagado);

        assertThrows(ReglaNegocioException.class, () -> pagoService.procesarPago(key, request));

        verify(pagoRepository, never()).save(any());
        verify(pedidosApi, never()).confirmarPagoPedido(any());
        verifyNoInteractions(eventPublisher);
    }
}
