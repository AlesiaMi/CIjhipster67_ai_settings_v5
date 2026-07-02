import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import RunStatusResolve from './route/run-status-routing-resolve.service';

const runStatusRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/run-status').then(m => m.RunStatus),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/run-status-detail').then(m => m.RunStatusDetail),
    resolve: {
      runStatus: RunStatusResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/run-status-update').then(m => m.RunStatusUpdate),
    resolve: {
      runStatus: RunStatusResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/run-status-update').then(m => m.RunStatusUpdate),
    resolve: {
      runStatus: RunStatusResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default runStatusRoute;
