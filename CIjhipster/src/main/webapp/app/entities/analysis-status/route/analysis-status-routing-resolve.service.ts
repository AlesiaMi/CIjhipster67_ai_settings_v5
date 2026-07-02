import { HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, Router } from '@angular/router';

import { EMPTY, Observable, catchError, of } from 'rxjs';

import { IAnalysisStatus } from '../analysis-status.model';
import { AnalysisStatusService } from '../service/analysis-status.service';

const analysisStatusResolve = (route: ActivatedRouteSnapshot): Observable<null | IAnalysisStatus> => {
  const { id } = route.params;
  if (id) {
    const router = inject(Router);
    const service = inject(AnalysisStatusService);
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

export default analysisStatusResolve;
