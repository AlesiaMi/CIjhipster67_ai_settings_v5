import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import AiModelResolve from './route/ai-model-routing-resolve.service';

const aiModelRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/ai-model').then(m => m.AiModel),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/ai-model-detail').then(m => m.AiModelDetail),
    resolve: {
      aiModel: AiModelResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/ai-model-update').then(m => m.AiModelUpdate),
    resolve: {
      aiModel: AiModelResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/ai-model-update').then(m => m.AiModelUpdate),
    resolve: {
      aiModel: AiModelResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default aiModelRoute;
