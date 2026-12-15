import { Routes } from '@angular/router';

import { authGuard } from './core/auth.guard';
import { LoginComponent } from './login/login.component';
import { PedidoFormComponent } from './pedidos/pedido-form.component';
import { PedidoListaComponent } from './pedidos/pedido-lista.component';

export const routes: Routes = [
  { path: 'login', component: LoginComponent, title: 'Ingresar | Centro de copiado' },
  {
    path: 'pedidos',
    canActivate: [authGuard],
    children: [
      { path: '', component: PedidoListaComponent, title: 'Pedidos | Centro de copiado' },
      { path: 'nuevo', component: PedidoFormComponent, title: 'Nuevo pedido | Centro de copiado' },
      { path: ':id/editar', component: PedidoFormComponent, title: 'Editar pedido | Centro de copiado' },
    ],
  },
  { path: '**', redirectTo: 'pedidos' },
];
