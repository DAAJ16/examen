import { CurrencyPipe, DatePipe, LowerCasePipe, TitleCasePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, ElementRef, OnInit, computed, inject, signal, viewChild } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { Subject, catchError, debounceTime, of, switchMap, tap } from 'rxjs';

import { leerError } from '../core/api-error';
import { AuthService } from '../core/auth.service';
import { EstadoPedido, Pagina, Pedido, Resumen } from './pedido.model';
import { PedidoService } from './pedido.service';

@Component({
  selector: 'app-pedido-lista',
  imports: [CurrencyPipe, DatePipe, LowerCasePipe, TitleCasePipe, ReactiveFormsModule, RouterLink],
  templateUrl: './pedido-lista.component.html',
})
export class PedidoListaComponent implements OnInit {
  private readonly servicio = inject(PedidoService);
  private readonly destruir = inject(DestroyRef);
  private readonly recargar = new Subject<void>();
  private readonly dialogo = viewChild.required<ElementRef<HTMLDialogElement>>('dialogo');

  protected readonly auth = inject(AuthService);
  protected readonly buscador = new FormControl('', { nonNullable: true });
  protected readonly estado = signal<EstadoPedido | ''>('');
  protected readonly pagina = signal(0);
  protected readonly datos = signal<Pagina<Pedido> | null>(null);
  protected readonly resumen = signal<Resumen | null>(null);
  protected readonly cargando = signal(true);
  protected readonly error = signal('');
  protected readonly exito = signal(history.state?.mensaje ?? '');
  protected readonly porEliminar = signal<Pedido | null>(null);

  /** Datos de la franja de tintas: cada estado con su cantidad. También sirve de filtro. */
  protected readonly franja = computed(() => {
    const r = this.resumen();
    return r
      ? [
          { estado: 'PENDIENTE' as const, nombre: 'Pendientes', cantidad: r.pendientes },
          { estado: 'LISTO' as const, nombre: 'Listos', cantidad: r.listos },
          { estado: 'ENTREGADO' as const, nombre: 'Entregados', cantidad: r.entregados },
        ]
      : [];
  });

  ngOnInit(): void {
    // El mensaje de éxito se muestra una sola vez, no al recargar la página
    history.replaceState({ ...history.state, mensaje: '' }, '');

    // switchMap cancela la búsqueda anterior si llega una nueva
    this.recargar
      .pipe(
        tap(() => this.cargando.set(true)),
        switchMap(() =>
          this.servicio.listar(this.buscador.value.trim(), this.estado(), this.pagina()).pipe(
            tap(() => this.error.set('')),
            catchError((e: HttpErrorResponse) => {
              this.error.set(leerError(e).mensaje);
              return of(null);
            }),
          ),
        ),
        takeUntilDestroyed(this.destruir),
      )
      .subscribe((datos) => {
        this.datos.set(datos);
        this.cargando.set(false);
      });

    this.buscador.valueChanges.pipe(debounceTime(300), takeUntilDestroyed(this.destruir)).subscribe(() => {
      this.irAPagina(0);
    });

    this.recargar.next();
    this.cargarResumen();
  }

  protected filtrar(estado: EstadoPedido): void {
    this.estado.update((actual) => (actual === estado ? '' : estado));
    this.irAPagina(0);
  }

  protected limpiarFiltros(): void {
    this.estado.set('');
    this.buscador.setValue('', { emitEvent: false });
    this.irAPagina(0);
  }

  protected irAPagina(pagina: number): void {
    this.pagina.set(pagina);
    this.recargar.next();
  }

  protected pedirConfirmacion(pedido: Pedido): void {
    this.porEliminar.set(pedido);
    this.dialogo().nativeElement.showModal();
  }

  protected eliminar(): void {
    const pedido = this.porEliminar();
    this.dialogo().nativeElement.close();
    if (!pedido) {
      return;
    }
    this.exito.set('');
    this.servicio.eliminar(pedido.id).subscribe({
      next: () => {
        this.exito.set(`Pedido ${pedido.codigo} eliminado`);
        // Si era el único de la página, se retrocede una
        const quedaVacia = this.datos()?.contenido.length === 1 && this.pagina() > 0;
        this.irAPagina(quedaVacia ? this.pagina() - 1 : this.pagina());
        this.cargarResumen();
      },
      error: (e: HttpErrorResponse) => this.error.set(leerError(e).mensaje),
    });
  }

  private cargarResumen(): void {
    // El resumen es un adorno útil: si falla, el listado sigue funcionando y muestra su propio error
    this.servicio.resumen().subscribe({ next: (r) => this.resumen.set(r), error: () => this.resumen.set(null) });
  }
}
