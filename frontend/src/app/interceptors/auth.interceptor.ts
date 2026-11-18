import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { Router } from '@angular/router';
import { catchError, throwError } from 'rxjs';
import { AuthService } from '../services/auth.service';

/**
 * Agrega el encabezado Authorization: Bearer <token> a las peticiones hacia la API
 * (excepto el login) y, ante un 401 de autenticación, limpia la sesión.
 */
export const authInterceptor: HttpInterceptorFn = (req, next) => {
  const authService = inject(AuthService);
  const router = inject(Router);
  const token = authService.token;

  const esLogin = req.url.includes('/api/auth/login');
  const peticion = token && !esLogin
    ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
    : req;

  return next(peticion).pipe(
    catchError((error: HttpErrorResponse) => {
      // Solo cerrar sesión si el 401 viene de un endpoint de API protegido.
      // Evita echar al login por fallos de /error u otros recursos no-API.
      const esApi = req.url.includes('/api/');
      if (error.status === 401 && !esLogin && esApi && !!token) {
        authService.logout();
        router.navigate(['/login']);
      }
      return throwError(() => error);
    })
  );
};
