package cl.jorgelazo.sistemapagos.pedidos.application;

import cl.jorgelazo.sistemapagos.pedidos.api.CrearPedidoRequest;
import cl.jorgelazo.sistemapagos.pedidos.api.PedidoResponse;
import cl.jorgelazo.sistemapagos.pedidos.domain.EstadoPedido;
import cl.jorgelazo.sistemapagos.pedidos.infrastructure.PedidoEntity;
import cl.jorgelazo.sistemapagos.pedidos.infrastructure.PedidoRepository;
import cl.jorgelazo.sistemapagos.shared.exception.RecursoNoEncontradoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @InjectMocks
    private PedidoService pedidoService;

    @Test
    void deberiaCrearPedidoConMonedaPorDefectoCuandoEsNula() {
        // Arrange (Preparar)
        CrearPedidoRequest request = new CrearPedidoRequest(1001L, new BigDecimal("15000"), null);
        when(pedidoRepository.save(any(PedidoEntity.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        // Act (Actuar)
        PedidoResponse respuesta = pedidoService.crear(request);

        // Assert (Verificar)
        assertNotNull(respuesta);
        assertEquals(1001L, respuesta.clienteId());
        assertEquals("CLP", respuesta.moneda());
        assertEquals(EstadoPedido.CREADO, respuesta.estado());
        verify(pedidoRepository, times(1)).save(any(PedidoEntity.class));
    }

    @Test
    void deberiaLanzarExcepcionCuandoPedidoNoExiste() {
        // Arrange
        when(pedidoRepository.findById(99L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(RecursoNoEncontradoException.class, () -> pedidoService.buscarPorId(99L));
        verify(pedidoRepository, times(1)).findById(99L);
    }
}

