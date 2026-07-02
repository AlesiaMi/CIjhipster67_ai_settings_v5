import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import AlertSeverityResolve from './route/alert-severity-routing-resolve.service';

const alertSeverityRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/alert-severity').then(m => m.AlertSeverity),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/alert-severity-detail').then(m => m.AlertSeverityDetail),
    resolve: {
      alertSeverity: AlertSeverityResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/alert-severity-update').then(m => m.AlertSeverityUpdate),
    resolve: {
      alertSeverity: AlertSeverityResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/alert-severity-update').then(m => m.AlertSeverityUpdate),
    resolve: {
      alertSeverity: AlertSeverityResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default alertSeverityRoute;
