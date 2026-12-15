import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, input, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';

import { leerError } from '../core/api-error';
import { AuthService } from '../core/auth.service';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule],
  templateUrl: './login.component.html',
})
export class LoginComponent {
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);

  /** Llega en la URL (?vencida=true) cuando el back respondió 401. */
  readonly vencida = input<string>();
  protected readonly error = signal('');
  protected readonly enviando = signal(false);

  protected readonly form = inject(NonNullableFormBuilder).group({
    usuario: ['', Validators.required],
    clave: ['', Validators.required],
  });

  protected entrar(): void {
    if (this.form.invalid || this.enviando()) {
      return;
    }
    const { usuario, clave } = this.form.getRawValue();
    this.enviando.set(true);
    this.error.set('');
    this.auth.entrar(usuario.trim(), clave).subscribe({
      next: () => this.router.navigate(['/pedidos']),
      error: (e: HttpErrorResponse) => {
        this.error.set(leerError(e).mensaje);
        this.enviando.set(false);
      },
    });
  }
}
