import { Component, inject } from '@angular/core';
import { RouterLink, RouterOutlet } from '@angular/router';

import { AuthService } from './core/auth.service';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink],
  template: `
    @if (auth.sesion(); as sesion) {
      <header class="barra">
        <a class="marca" routerLink="/pedidos">
          <span class="tintas" aria-hidden="true"><i></i><i></i><i></i><i></i></span>
          Centro de copiado
        </a>
        <div class="usuario">
          <span>{{ sesion.nombre }}</span>
          <button type="button" class="boton texto" (click)="auth.salir()">Cerrar sesión</button>
        </div>
      </header>
    }
    <main><router-outlet /></main>
  `,
})
export class AppComponent {
  protected readonly auth = inject(AuthService);
}
