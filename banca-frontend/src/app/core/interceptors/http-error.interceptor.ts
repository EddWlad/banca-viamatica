import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { catchError, throwError, timeout } from 'rxjs';
import { NotificationService } from '../services/notification.service';

export const httpErrorInterceptor: HttpInterceptorFn = (req, next) => {
  const notificationService = inject(NotificationService);

  return next(req).pipe(
    timeout(12000),
    catchError((error: unknown) => {
      const httpError = error as HttpErrorResponse;
      const backendMessage =
        typeof httpError?.error === 'object' && httpError.error?.message ? httpError.error.message : null;

      const message =
        backendMessage ??
        ((error as { name?: string })?.name === 'TimeoutError'
          ? 'La solicitud demoro demasiado. Verifica backend o red.'
          : httpError?.status === 0
            ? 'No se pudo conectar con el backend'
            : `Error en la solicitud (${httpError?.status ?? 'desconocido'})`);

      notificationService.error(message);
      return throwError(() => error);
    })
  );
};
