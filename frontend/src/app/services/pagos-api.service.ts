import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import {
  CrearPedidoRequest,
  PagoResponse,
  PedidoResponse,
  TokenResponse
} from '../models/pagos.models';

@Injectable({
  providedIn: 'root'
})
export class PagosApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = 'http://localhost:8080/api/v1';

  login(username: string, password: string): Observable<TokenResponse> {
    return this.http
      .post<TokenResponse>(`${this.baseUrl}/auth/login`, { username, password })
      .pipe(tap((res) => sessionStorage.setItem('jwt_token', res.token)));
  }

  logout(): void {
    sessionStorage.removeItem('jwt_token');
  }

  estaAutenticado(): boolean {
    return !!sessionStorage.getItem('jwt_token');
  }

  crearPedido(request: CrearPedidoRequest): Observable<PedidoResponse> {
    return this.http.post<PedidoResponse>(`${this.baseUrl}/pedidos`, request);
  }

  obtenerPedido(id: number): Observable<PedidoResponse> {
    return this.http.get<PedidoResponse>(`${this.baseUrl}/pedidos/${id}`);
  }

  procesarPago(pedidoId: number, idempotencyKey: string): Observable<PagoResponse> {
    const headers = new HttpHeaders({ 'Idempotency-Key': idempotencyKey });
    return this.http.post<PagoResponse>(
      `${this.baseUrl}/pagos`,
      { pedidoId },
      { headers }
    );
  }
}
