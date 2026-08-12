import { HttpInterceptorFn } from '@angular/common/http';

import { environment } from '../../environments/environment';

export const authInterceptor: HttpInterceptorFn = (request, next) => {

  const credentials = btoa(
    `${environment.apiUser}:${environment.apiPassword}`
  );

  const requestAutenticada = request.clone({
    setHeaders: {
      Authorization: `Basic ${credentials}`
    }
  });

  return next(requestAutenticada);
};