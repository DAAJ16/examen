import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { EstadoPedido, Pagina, Pedido, PedidoDatos, Resumen, TipoTrabajo } from './pedido.model';

const API = '/api/v1/pedidos';

@Injectable({ providedIn: 'root' })
export class PedidoService {
  private readonly http = inject(HttpClient);

  listar(texto: string, estado: EstadoPedido | '', pagina: number, tamano = 10): Observable<Pagina<Pedido>> {
    const params: Record<string, string | number> = { texto, pagina, tamano };
    if (estado) {
      params['estado'] = estado;
    }
    return this.http.get<Pagina<Pedido>>(API, { params });
  }

  resumen(): Observable<Resumen> {
    return this.http.get<Resumen>(`${API}/resumen`);
  }

  buscar(id: string): Observable<Pedido> {
    return this.http.get<Pedido>(`${API}/${id}`);
  }

  crear(datos: PedidoDatos): Observable<Pedido> {
    return this.http.post<Pedido>(API, datos);
  }

  editar(id: string, datos: PedidoDatos): Observable<Pedido> {
    return this.http.put<Pedido>(`${API}/${id}`, datos);
  }

  eliminar(id: number): Observable<void> {
    return this.http.delete<void>(`${API}/${id}`);
  }

  tiposTrabajo(): Observable<TipoTrabajo[]> {
    return this.http.get<TipoTrabajo[]>('/api/v1/tipos-trabajo');
  }
}
