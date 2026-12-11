package cl.jorgelazo.sistemapagos.pedidos.infrastructure;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import cl.jorgelazo.sistemapagos.pedidos.domain.EstadoPedido;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "pedidos")
public class PedidoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cliente_id", nullable = false)
    private Long clienteId;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal monto;

    @Column(nullable = false, length = 3)
    private String moneda;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoPedido estado;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private OffsetDateTime creadoEn;

    protected PedidoEntity() {
    }
    
    public PedidoEntity(Long clienteId, BigDecimal monto, String moneda) {
        this.clienteId = clienteId;
        this.monto = monto;
        this.moneda = moneda;
        this.estado = EstadoPedido.CREADO;
        this.creadoEn = OffsetDateTime.now();
    }

    public void marcarComoPagado() {
        if (this.estado != EstadoPedido.CREADO) {
            throw new cl.jorgelazo.sistemapagos.shared.exception.ReglaNegocioException(
                    "El pedido " + this.id + " no puede pagarse porque está en estado " + this.estado);
        }
        this.estado = EstadoPedido.PAGADO;
    }

    public Long getId() { return id; }
    public Long getClienteId() { return clienteId; }
    public BigDecimal getMonto() { return monto; }
    public String getMoneda() { return moneda; }
    public EstadoPedido getEstado() { return estado; }
    public OffsetDateTime getCreadoEn() { return creadoEn; }

}
