package cl.jorgelazo.sistemapagos.pagos.api;

import jakarta.validation.constraints.NotNull;

public record CrearPagoRequest(@NotNull Long pedidoId) {
}
