import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import AnalysisStatusResolve from './route/analysis-status-routing-resolve.service';

const analysisStatusRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/analysis-status').then(m => m.AnalysisStatus),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/analysis-status-detail').then(m => m.AnalysisStatusDetail),
    resolve: {
      analysisStatus: AnalysisStatusResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/analysis-status-update').then(m => m.AnalysisStatusUpdate),
    resolve: {
      analysisStatus: AnalysisStatusResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/analysis-status-update').then(m => m.AnalysisStatusUpdate),
    resolve: {
      analysisStatus: AnalysisStatusResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default analysisStatusRoute;
