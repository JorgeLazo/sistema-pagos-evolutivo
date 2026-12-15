package cl.jorgelazo.sistemapagos.pedidos.api;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record CrearPedidoRequest(
        @NotNull Long clienteId,
        @NotNull @Positive BigDecimal monto,
        @Pattern(regexp = "^[A-Za-z]{3}$", message = "Usa código ISO de 3 letras, ej. CLP")
        String moneda
) {
}
