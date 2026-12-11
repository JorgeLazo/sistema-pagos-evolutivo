package cl.jorgelazo.sistemapagos.pagos.application;

import cl.jorgelazo.sistemapagos.pagos.api.CrearPagoRequest;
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

    @InjectMocks
    private PagoService pagoService;

    @Test
    void deberiaAprobarPagoYConfirmarPedidoCuandoEsPrimeraVez() {
        // Arrange
        String key = "tx-100";
        CrearPagoRequest request = new CrearPagoRequest(1L);
        PedidoResponse pedidoCreado = new PedidoResponse(
                1L, 2001L, new BigDecimal("50000"), "CLP", EstadoPedido.CREADO, OffsetDateTime.now()
        );

        when(pagoRepository.findByIdempotencyKey(key)).thenReturn(Optional.empty());
        when(pedidosApi.obtenerPedido(1L)).thenReturn(pedidoCreado);
        when(pagoRepository.save(any(PagoEntity.class))).thenAnswer(inv -> inv.getArgument(0));

        // Act
        PagoResponse respuesta = pagoService.procesarPago(key, request);

        // Assert
        assertNotNull(respuesta);
        assertEquals(1L, respuesta.pedidoId());
        assertEquals(key, respuesta.idempotencyKey());
        assertEquals(EstadoPago.APROBADO, respuesta.estado());

        verify(pagoRepository, times(1)).save(any(PagoEntity.class));
        verify(pedidosApi, times(1)).confirmarPagoPedido(1L);
    }

    @Test
    void deberiaDevolverPagoExistenteSinVolverACobrarEnReintentoIdempotente() {
        // Arrange
        String key = "tx-100";
        CrearPagoRequest request = new CrearPagoRequest(1L);
        PagoEntity pagoPrevio = new PagoEntity(1L, key, new BigDecimal("50000"), "CLP", EstadoPago.APROBADO);

        when(pagoRepository.findByIdempotencyKey(key)).thenReturn(Optional.of(pagoPrevio));

        // Act
        PagoResponse respuesta = pagoService.procesarPago(key, request);

        // Assert
        assertEquals(key, respuesta.idempotencyKey());
        assertEquals(EstadoPago.APROBADO, respuesta.estado());

        // Verificación crítica: jamás debe volver a guardar ni llamar a pedidosApi
        verify(pagoRepository, never()).save(any());
        verifyNoInteractions(pedidosApi);
    }

    @Test
    void deberiaLanzarReglaNegocioExceptionCuandoPedidoYaEstaPagado() {
        // Arrange
        String key = "tx-nueva";
        CrearPagoRequest request = new CrearPagoRequest(1L);
        PedidoResponse pedidoYaPagado = new PedidoResponse(
                1L, 2001L, new BigDecimal("50000"), "CLP", EstadoPedido.PAGADO, OffsetDateTime.now()
        );

        when(pagoRepository.findByIdempotencyKey(key)).thenReturn(Optional.empty());
        when(pedidosApi.obtenerPedido(1L)).thenReturn(pedidoYaPagado);

        // Act & Assert
        assertThrows(ReglaNegocioException.class, () -> pagoService.procesarPago(key, request));

        verify(pagoRepository, never()).save(any());
        verify(pedidosApi, never()).confirmarPagoPedido(any());
    }
}
