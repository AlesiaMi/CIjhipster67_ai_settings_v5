import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import DataSourceTypeResolve from './route/data-source-type-routing-resolve.service';

const dataSourceTypeRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/data-source-type').then(m => m.DataSourceType),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/data-source-type-detail').then(m => m.DataSourceTypeDetail),
    resolve: {
      dataSourceType: DataSourceTypeResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/data-source-type-update').then(m => m.DataSourceTypeUpdate),
    resolve: {
      dataSourceType: DataSourceTypeResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/data-source-type-update').then(m => m.DataSourceTypeUpdate),
    resolve: {
      dataSourceType: DataSourceTypeResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default dataSourceTypeRoute;
