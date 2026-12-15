export type EstadoPedido = 'PENDIENTE' | 'LISTO' | 'ENTREGADO';

export const ESTADOS: EstadoPedido[] = ['PENDIENTE', 'LISTO', 'ENTREGADO'];

export interface TipoTrabajo {
  id: number;
  nombre: string;
  precioUnitario: number;
}

export interface Pedido {
  id: number;
  codigo: string;
  clienteNombre: string;
  cantidad: number;
  fechaPedido: string;
  total: number;
  estado: EstadoPedido;
  tipoTrabajoId: number;
  tipoTrabajoNombre: string;
  precioUnitario: number;
}

/** Lo que se envía al crear o editar. El total no va: lo calcula el back. */
export interface PedidoDatos {
  codigo: string;
  clienteNombre: string;
  cantidad: number;
  fechaPedido: string;
  estado: EstadoPedido;
  tipoTrabajoId: number;
}

export interface Pagina<T> {
  contenido: T[];
  pagina: number;
  tamano: number;
  totalElementos: number;
  totalPaginas: number;
}

export interface Resumen {
  pendientes: number;
  listos: number;
  entregados: number;
  porEntregar: number;
}
