package cl.jorgelazo.sistemapagos.pagos.api;

import cl.jorgelazo.sistemapagos.pagos.application.PagoService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/pagos")
@Validated
public class PagoController {

    private final PagoService pagoService;

    public PagoController(PagoService pagoService) {
        this.pagoService = pagoService;
    }

    @PostMapping
    public ResponseEntity<PagoResponse> procesarPago(
            @RequestHeader("Idempotency-Key") @NotBlank String idempotencyKey,
            @RequestHeader(HttpHeaders.AUTHORIZATION) String authHeader,
            @Valid @RequestBody CrearPagoRequest request) {

        PagoResponse response = pagoService.procesarPago(idempotencyKey, authHeader, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
