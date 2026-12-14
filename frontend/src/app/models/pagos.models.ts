export interface TokenResponse {
  token: string;
  tipo: string;
}

export interface CrearPedidoRequest {
  clienteId: number;
  monto: number;
  moneda: string;
}

export interface PedidoResponse {
  id: number;
  clienteId: number;
  monto: number;
  moneda: string;
  estado: 'CREADO' | 'PAGADO' | 'CANCELADO';
  creadoEn: string;
}

export interface PagoResponse {
  id: number;
  pedidoId: number;
  idempotencyKey: string;
  monto: number;
  moneda: string;
  estado: 'APROBADO' | 'RECHAZADO';
  creadoEn: string;
}
