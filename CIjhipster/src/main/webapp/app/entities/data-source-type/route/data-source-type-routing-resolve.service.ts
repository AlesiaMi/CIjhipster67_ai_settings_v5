import { HttpErrorResponse } from '@angular/common/http';
import { inject } from '@angular/core';
import { ActivatedRouteSnapshot, Router } from '@angular/router';

import { EMPTY, Observable, catchError, of } from 'rxjs';

import { IDataSourceType } from '../data-source-type.model';
import { DataSourceTypeService } from '../service/data-source-type.service';

const dataSourceTypeResolve = (route: ActivatedRouteSnapshot): Observable<null | IDataSourceType> => {
  const { id } = route.params;
  if (id) {
    const router = inject(Router);
    const service = inject(DataSourceTypeService);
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

export default dataSourceTypeResolve;
