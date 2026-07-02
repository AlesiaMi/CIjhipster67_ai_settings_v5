import { HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, Router } from '@angular/router';

import { EMPTY, Observable, catchError, of } from 'rxjs';

import { IAiModel } from '../ai-model.model';
import { AiModelService } from '../service/ai-model.service';

const aiModelResolve = (route: ActivatedRouteSnapshot): Observable<null | IAiModel> => {
  const { id } = route.params;
  if (id) {
    const router = inject(Router);
    const service = inject(AiModelService);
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

export default aiModelResolve;
