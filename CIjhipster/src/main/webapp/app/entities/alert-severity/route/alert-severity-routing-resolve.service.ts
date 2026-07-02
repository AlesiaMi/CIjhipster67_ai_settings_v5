import { HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, Router } from '@angular/router';

import { EMPTY, Observable, catchError, of } from 'rxjs';

import { IAlertSeverity } from '../alert-severity.model';
import { AlertSeverityService } from '../service/alert-severity.service';

const alertSeverityResolve = (route: ActivatedRouteSnapshot): Observable<null | IAlertSeverity> => {
  const { id } = route.params;
  if (id) {
    const router = inject(Router);
    const service = inject(AlertSeverityService);
    return service.find(id).pipe(
      catchError((error: HttpErrorResponse) => {
        if (error.status === 404) {
          router.navigate(['404']);
        } else {
          router.navigate(['error']);
        }
        return EMPTY;
      }),
    );
  }

  return of(null);
};

export default alertSeverityResolve;
