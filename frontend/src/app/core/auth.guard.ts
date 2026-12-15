import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

import { AuthService } from './auth.service';

/** Sin sesión no se entra a las pantallas. La protección real está en el back (401). */
export const authGuard: CanActivateFn = () =>
  inject(AuthService).sesion() ? true : inject(Router).createUrlTree(['/login']);
