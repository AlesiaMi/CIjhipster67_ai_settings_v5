import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import AlertStatusResolve from './route/alert-status-routing-resolve.service';

const alertStatusRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/alert-status').then(m => m.AlertStatus),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/alert-status-detail').then(m => m.AlertStatusDetail),
    resolve: {
      alertStatus: AlertStatusResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/alert-status-update').then(m => m.AlertStatusUpdate),
    resolve: {
      alertStatus: AlertStatusResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/alert-status-update').then(m => m.AlertStatusUpdate),
    resolve: {
      alertStatus: AlertStatusResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default alertStatusRoute;
