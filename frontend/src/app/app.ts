import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { PagosApiService } from './services/pagos-api.service';
import { PagoResponse, PedidoResponse } from './models/pagos.models';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  protected readonly api = inject(PagosApiService);

  // Estado de autenticación
  username = 'jorge';
  password = 'Admin123!';
  usuarioActual = signal<string | null>(null);

  // Formulario de Pedido
  clienteId = 1001;
  monto = 25000;
  moneda = 'CLP';
  pedidoActual = signal<PedidoResponse | null>(null);

  // Flujo de Pago e Idempotencia
  idempotencyKey = signal<string>(crypto.randomUUID());
  pagoActual = signal<PagoResponse | null>(null);

  // Mensajes de estado y errores (ProblemDetail del backend)
  mensaje = signal<string | null>(null);
  error = signal<string | null>(null);

  iniciarSesion(): void {
    this.limpiarAlertas();
    this.api.login(this.username, this.password).subscribe({
      next: () => {
        this.usuarioActual.set(this.username);
        this.mensaje.set(`Sesión iniciada como ${this.username}`);
      },
      error: () => this.error.set('Credenciales inválidas o backend apagado.')
    });
  }

  cerrarSesion(): void {
    this.api.logout();
    this.usuarioActual.set(null);
    this.pedidoActual.set(null);
    this.pagoActual.set(null);
    this.limpiarAlertas();
  }

  crearPedido(): void {
    this.limpiarAlertas();
    this.pagoActual.set(null);
    this.generarNuevaLlave();

    this.api.crearPedido({
      clienteId: this.clienteId,
      monto: this.monto,
      moneda: this.moneda
    }).subscribe({
      next: (pedido) => {
        this.pedidoActual.set(pedido);
        this.mensaje.set(`Pedido #${pedido.id} creado en estado ${pedido.estado}`);
      },
      error: (err) => this.error.set(err.error?.detail || 'Error al crear el pedido')
    });
  }

  procesarPago(): void {
    const pedido = this.pedidoActual();
    if (!pedido) return;

    this.limpiarAlertas();
    this.api.procesarPago(pedido.id, this.idempotencyKey()).subscribe({
      next: (pago) => {
        const esReintento = this.pagoActual()?.id === pago.id;
        this.pagoActual.set(pago);
        this.mensaje.set(
          esReintento
            ? `♻️ Idempotencia activa: se devolvió el Pago #${pago.id} original sin volver a cobrar.`
            : `✅ Pago #${pago.id} ${pago.estado} (Key: ${pago.idempotencyKey})`
        );
        this.refrescarPedido(pedido.id);
      },
      error: (err) => {
        this.error.set(err.error?.detail || 'Error de autorización (403) o conflicto (409)');
      }
    });
  }

  generarNuevaLlave(): void {
    this.idempotencyKey.set(crypto.randomUUID());
  }

  private refrescarPedido(id: number): void {
    this.api.obtenerPedido(id).subscribe({
      next: (pedidoActualizado) => this.pedidoActual.set(pedidoActualizado)
    });
  }

  private limpiarAlertas(): void {
    this.mensaje.set(null);
    this.error.set(null);
  }
}
