package cl.jorgelazo.sistemapagos.pagos.infrastructure;

import cl.jorgelazo.sistemapagos.pagos.domain.EstadoPago;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "pagos")
public class PagoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "pedido_id", nullable = false)
    private Long pedidoId;

    @Column(name = "idempotency_key", nullable = false, unique = true, length = 100)
    private String idempotencyKey;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal monto;

    @Column(nullable = false, length = 3)
    private String moneda;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoPago estado;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private OffsetDateTime creadoEn;

    protected PagoEntity() {
    }

    public PagoEntity(Long pedidoId, String idempotencyKey, BigDecimal monto, String moneda, EstadoPago estado) {
        this.pedidoId = pedidoId;
        this.idempotencyKey = idempotencyKey;
        this.monto = monto;
        this.moneda = moneda;
        this.estado = estado;
        this.creadoEn = OffsetDateTime.now();
    }

    public Long getId() { return id; }
    public Long getPedidoId() { return pedidoId; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public BigDecimal getMonto() { return monto; }
    public String getMoneda() { return moneda; }
    public EstadoPago getEstado() { return estado; }
    public OffsetDateTime getCreadoEn() { return creadoEn; }
}
