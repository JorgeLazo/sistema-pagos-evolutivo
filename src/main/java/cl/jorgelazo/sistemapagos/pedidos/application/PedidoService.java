package cl.jorgelazo.sistemapagos.pedidos.application;

import cl.jorgelazo.sistemapagos.pedidos.api.CrearPedidoRequest;
import cl.jorgelazo.sistemapagos.pedidos.api.PedidoResponse;
import cl.jorgelazo.sistemapagos.pedidos.infrastructure.PedidoEntity;
import cl.jorgelazo.sistemapagos.pedidos.infrastructure.PedidoRepository;
import cl.jorgelazo.sistemapagos.shared.exception.RecursoNoEncontradoException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PedidoService {

    private final PedidoRepository pedidoRepository;

    public PedidoService(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    @Transactional
    public PedidoResponse crear(CrearPedidoRequest request) {
        String moneda = (request.moneda() == null || request.moneda().isBlank())
                ? "CLP"
                : request.moneda().trim().toUpperCase();

        PedidoEntity guardado = pedidoRepository.save(
                new PedidoEntity(request.clienteId(), request.monto(), moneda)
        );
        return PedidoResponse.desde(guardado);
    }

    @Transactional(readOnly = true)
    public PedidoResponse buscarPorId(Long id) {
        PedidoEntity pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Pedido no encontrado con ID: " + id));
        return PedidoResponse.desde(pedido);
    }
}
