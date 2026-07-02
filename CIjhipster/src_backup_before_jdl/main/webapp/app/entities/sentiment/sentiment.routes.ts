import { Routes } from '@angular/router';

import { ASC } from 'app/config/navigation.constants';
import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';

import SentimentResolve from './route/sentiment-routing-resolve.service';

const sentimentRoute: Routes = [
  {
    path: '',
    loadComponent: () => import('./list/sentiment').then(m => m.Sentiment),
    data: {
      defaultSort: `id,${ASC}`,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    loadComponent: () => import('./detail/sentiment-detail').then(m => m.SentimentDetail),
    resolve: {
      sentiment: SentimentResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    loadComponent: () => import('./update/sentiment-update').then(m => m.SentimentUpdate),
    resolve: {
      sentiment: SentimentResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    loadComponent: () => import('./update/sentiment-update').then(m => m.SentimentUpdate),
    resolve: {
      sentiment: SentimentResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default sentimentRoute;
