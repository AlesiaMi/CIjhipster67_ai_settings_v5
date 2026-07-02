import { Routes } from '@angular/router';

const routes: Routes = [
  {
    path: 'authority',
    data: { pageTitle: 'cIjhipsterApp.adminAuthority.home.title' },
    loadChildren: () => import('./admin/authority/authority.routes'),
  },
  {
    path: 'user-management',
    data: { pageTitle: 'userManagement.home.title' },
    loadChildren: () => import('./admin/user-management/user-management.routes'),
  },
  {
    path: 'competitor',
    data: { pageTitle: 'cIjhipsterApp.competitor.home.title' },
    loadChildren: () => import('./competitor/competitor.routes'),
  },
  {
    path: 'data-source',
    data: { pageTitle: 'cIjhipsterApp.dataSource.home.title' },
    loadChildren: () => import('./data-source/data-source.routes'),
  },

  {
    path: 'collection-run',
    data: { pageTitle: 'cIjhipsterApp.collectionRun.home.title' },
    loadChildren: () => import('./collection-run/collection-run.routes'),
  },
  {
    path: 'news-item',
    data: { pageTitle: 'cIjhipsterApp.newsItem.home.title' },
    loadChildren: () => import('./news-item/news-item.routes'),
  },
  {
    path: 'analysis-result',
    data: { pageTitle: 'cIjhipsterApp.analysisResult.home.title' },
    loadChildren: () => import('./analysis-result/analysis-result.routes'),
  },
  {
    path: 'ci-alert',
    data: { pageTitle: 'cIjhipsterApp.ciAlert.home.title' },
    loadChildren: () => import('./ci-alert/ci-alert.routes'),
  },
  {
    path: 'analyst-profile',
    data: { pageTitle: 'cIjhipsterApp.analystProfile.home.title' },
    loadChildren: () => import('./analyst-profile/analyst-profile.routes'),
  },
  {
    path: 'keyword',
    data: { pageTitle: 'cIjhipsterApp.keyword.home.title' },
    loadChildren: () => import('./keyword/keyword.routes'),
  },
  {
    path: 'sentiment',
    data: { pageTitle: 'cIjhipsterApp.sentiment.home.title' },
    loadChildren: () => import('./sentiment/sentiment.routes'),
  },
{
  path: 'analysis-status',
  data: { pageTitle: 'cIjhipsterApp.analysisStatus.home.title' },
  loadChildren: () => import('./analysis-status/analysis-status.routes'),
},
{
  path: 'ai-model',
  data: { pageTitle: 'cIjhipsterApp.aiModel.home.title' },
  loadChildren: () => import('./ai-model/ai-model.routes'),
},
{
  path: 'alert-severity',
  data: { pageTitle: 'cIjhipsterApp.alertSeverity.home.title' },
  loadChildren: () => import('./alert-severity/alert-severity.routes'),
},
{
  path: 'alert-status',
  data: { pageTitle: 'cIjhipsterApp.alertStatus.home.title' },
  loadChildren: () => import('./alert-status/alert-status.routes'),
},
{
  path: 'run-status',
  data: { pageTitle: 'cIjhipsterApp.runStatus.home.title' },
  loadChildren: () => import('./run-status/run-status.routes'),
},
{
  path: 'data-source-type',
  data: { pageTitle: 'cIjhipsterApp.dataSourceType.home.title' },
  loadChildren: () => import('./data-source-type/data-source-type.routes'),
},
  /* jhipster-needle-add-entity-route - JHipster will add entity modules routes here */
];

export default routes;
