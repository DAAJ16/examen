import { CurrencyPipe, TitleCasePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { toSignal } from '@angular/core/rxjs-interop';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';

import { leerError } from '../core/api-error';
import { ESTADOS, EstadoPedido, Pedido, PedidoDatos, TipoTrabajo } from './pedido.model';
import { PedidoService } from './pedido.service';

/** Formulario reactivo para crear y editar. Si la ruta trae un id, está en modo edición. */
@Component({
  selector: 'app-pedido-form',
  imports: [CurrencyPipe, TitleCasePipe, ReactiveFormsModule, RouterLink],
  templateUrl: './pedido-form.component.html',
})
export class PedidoFormComponent implements OnInit {
  private readonly servicio = inject(PedidoService);
  private readonly router = inject(Router);

  /** Viene de la ruta /pedidos/:id/editar */
  readonly id = input<string>();

  protected readonly estados = ESTADOS;
  protected readonly tipos = signal<TipoTrabajo[]>([]);
  protected readonly original = signal<Pedido | null>(null);
  protected readonly error = signal('');
  protected readonly guardando = signal(false);

  protected readonly form = inject(NonNullableFormBuilder).group({
    codigo: ['', [Validators.required, Validators.pattern(/^IMP-\d{4}$/)]],
    clienteNombre: ['', [Validators.required, Validators.pattern(/\S/), Validators.maxLength(100)]],
    tipoTrabajoId: [null as number | null, Validators.required],
    cantidad: [null as number | null, [Validators.required, Validators.min(1), Validators.max(5000), Validators.pattern(/^\d+$/)]],
    fechaPedido: [hoy(), Validators.required],
    estado: ['PENDIENTE' as EstadoPedido, Validators.required],
  });

  private readonly valores = toSignal(this.form.valueChanges);

  /** Vista previa del total. El valor que se guarda lo calcula el back con la misma fórmula. */
  protected readonly total = computed(() => {
    const valores = this.valores();
    const tipo = this.tipos().find((t) => t.id === valores?.tipoTrabajoId);
    return tipo && valores?.cantidad ? tipo.precioUnitario * valores.cantidad : 0;
  });

  ngOnInit(): void {
    const mostrarError = (e: HttpErrorResponse) => this.error.set(leerError(e).mensaje);
    this.servicio.tiposTrabajo().subscribe({ next: (tipos) => this.tipos.set(tipos), error: mostrarError });

    const id = this.id();
    if (id) {
      this.servicio.buscar(id).subscribe({
        next: (pedido) => {
          this.original.set(pedido);
          this.form.patchValue(pedido);
        },
        error: mostrarError,
      });
    } else {
      this.sugerirCodigo();
    }
  }

  protected guardar(): void {
    if (this.form.invalid || this.guardando()) {
      return;
    }
    this.guardando.set(true);
    this.error.set('');
    const datos = this.form.getRawValue() as PedidoDatos;
    const id = this.id();
    const peticion = id ? this.servicio.editar(id, datos) : this.servicio.crear(datos);
    peticion.subscribe({
      next: (pedido) =>
        this.router.navigate(['/pedidos'], {
          state: { mensaje: `Pedido ${pedido.codigo} ${id ? 'actualizado' : 'registrado'}` },
        }),
      error: (e: HttpErrorResponse) => this.mostrarErrorDelBack(e),
    });
  }

  /** Devuelve el mensaje del campo, o vacío si está bien o todavía no se ha tocado. */
  protected mensaje(nombre: keyof typeof this.form.controls): string {
    const control = this.form.controls[nombre];
    if (!control.errors || control.pristine && control.untouched) {
      return '';
    }
    if (control.hasError('servidor')) {
      return control.getError('servidor');
    }
    if (control.hasError('required')) {
      return 'Este campo es obligatorio';
    }
    switch (nombre) {
      case 'codigo':
        return 'Usa el formato IMP-0001: las letras IMP, un guion y 4 números';
      case 'cantidad':
        return 'Escribe un número entero entre 1 y 5000';
      case 'clienteNombre':
        return control.hasError('maxlength') ? 'Máximo 100 caracteres' : 'Este campo es obligatorio';
      default:
        return 'Valor no válido';
    }
  }

  /** 400: pone cada error debajo de su campo. 409 y los demás: muestra el mensaje arriba. */
  private mostrarErrorDelBack(e: HttpErrorResponse): void {
    const error = leerError(e);
    this.guardando.set(false);
    this.error.set(error.mensaje);
    for (const { campo, mensaje } of error.campos) {
      const control = this.form.get(campo);
      control?.setErrors({ servidor: mensaje });
      control?.markAsTouched();
    }
  }

  /** El listado viene ordenado por código descendente: el siguiente es el primero más uno. */
  private sugerirCodigo(): void {
    this.servicio.listar('', '', 0, 1).subscribe((pagina) => {
      const siguiente = Number(pagina.contenido[0]?.codigo.slice(4) ?? 0) + 1;
      if (siguiente <= 9999 && this.form.controls.codigo.pristine) {
        this.form.controls.codigo.setValue(`IMP-${String(siguiente).padStart(4, '0')}`);
      }
    });
  }
}

/** Fecha local en formato AAAA-MM-DD. toISOString() usa UTC y en Ecuador daría "mañana" desde las 19:00. */
function hoy(): string {
  const f = new Date();
  return [f.getFullYear(), f.getMonth() + 1, f.getDate()].map((n) => String(n).padStart(2, '0')).join('-');
}
