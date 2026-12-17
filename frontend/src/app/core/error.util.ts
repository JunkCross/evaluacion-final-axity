import { HttpErrorResponse } from '@angular/common/http';

// saca el mensaje de error que manda el backend (GlobalExceptionHandler)
export function getErrorMessage(err: HttpErrorResponse): string {
  if (err.status === 0) {
    return 'No se pudo conectar con el servidor';
  }
  const body = err.error;
  if (body?.details?.length) {
    return body.message + ': ' + body.details.join(', ');
  }
  return body?.message ?? 'Ocurrio un error';
}
