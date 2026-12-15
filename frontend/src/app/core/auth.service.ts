import { HttpClient } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';

export interface Sesion {
  token: string;
  usuario: string;
  nombre: string;
  rol: 'ADMINISTRADOR' | 'OPERADOR';
}

const CLAVE = 'centro-copiado.sesion';

/** Guarda la sesión en sessionStorage: se borra sola al cerrar la pestaña. */
@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly http = inject(HttpClient);
  private readonly router = inject(Router);
  private readonly _sesion = signal<Sesion | null>(JSON.parse(sessionStorage.getItem(CLAVE) ?? 'null'));

  readonly sesion = this._sesion.asReadonly();
  readonly esAdmin = computed(() => this._sesion()?.rol === 'ADMINISTRADOR');

  entrar(usuario: string, clave: string): Observable<Sesion> {
    return this.http.post<Sesion>('/api/v1/auth/login', { usuario, clave }).pipe(
      tap((sesion) => {
        sessionStorage.setItem(CLAVE, JSON.stringify(sesion));
        this._sesion.set(sesion);
      }),
    );
  }

  salir(vencida = false): void {
    sessionStorage.removeItem(CLAVE);
    this._sesion.set(null);
    this.router.navigate(['/login'], { queryParams: vencida ? { vencida: true } : {} });
  }
}
