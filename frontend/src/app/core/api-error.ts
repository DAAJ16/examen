import { HttpErrorResponse } from '@angular/common/http';

/** El mismo formato que devuelve el back en todos sus errores. */
export interface ApiError {
  status: number;
  mensaje: string;
  campos: { campo: string; mensaje: string }[];
}

export function leerError(error: HttpErrorResponse): ApiError {
  if (error.error?.mensaje) {
    return error.error as ApiError;
  }
  return {
    status: error.status,
    mensaje: 'No se pudo conectar con el servidor. Revisa que el back esté encendido e intenta otra vez.',
    campos: [],
  };
}
