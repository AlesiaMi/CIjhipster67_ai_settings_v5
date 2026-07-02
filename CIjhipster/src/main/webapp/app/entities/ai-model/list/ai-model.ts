import { ChangeDetectionStrategy, Component, OnInit, effect, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Data, ParamMap, Router, RouterLink } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { NgbModal } from '@ng-bootstrap/ng-bootstrap/modal';
import { TranslateModule } from '@ngx-translate/core';
import { Subscription, combineLatest, filter, tap } from 'rxjs';

import { DEFAULT_SORT_DATA, ITEM_DELETED_EVENT, SORT } from 'app/config/navigation.constants';
import { Alert } from 'app/shared/alert/alert';
import { AlertService } from 'app/core/util/alert.service';
import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { SortByDirective, SortDirective, SortService, type SortState, sortStateSignal } from 'app/shared/sort';
import { IAiModel } from '../ai-model.model';
import { AiModelDeleteDialog } from '../delete/ai-model-delete-dialog';
import { AiModelService } from '../service/ai-model.service';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'jhi-ai-model',
  templateUrl: './ai-model.html',
  imports: [
    RouterLink,
    FormsModule,
    FontAwesomeModule,
    AlertError,
    Alert,
    SortDirective,
    SortByDirective,
    TranslateDirective,
    TranslateModule,
  ],
})
export class AiModel implements OnInit {
  subscription: Subscription | null = null;
  readonly aiModels = signal<IAiModel[]>([]);

  sortState = sortStateSignal({});

  readonly router = inject(Router);
  protected readonly aiModelService = inject(AiModelService);
  protected readonly alertService = inject(AlertService);
  // eslint-disable-next-line @typescript-eslint/member-ordering
  readonly isLoading = this.aiModelService.aiModelsResource.isLoading;
  protected readonly activatedRoute = inject(ActivatedRoute);
  protected readonly sortService = inject(SortService);
  protected modalService = inject(NgbModal);

  constructor() {
    effect(() => {
      this.aiModels.set(this.fillComponentAttributesFromResponseBody([...this.aiModelService.aiModels()]));
    });
  }

  trackId = (item: IAiModel): number => this.aiModelService.getAiModelIdentifier(item);

  ngOnInit(): void {
    this.subscription = combineLatest([this.activatedRoute.queryParamMap, this.activatedRoute.data])
      .pipe(
        tap(([params, data]) => this.fillComponentAttributeFromRoute(params, data)),
        tap(() => this.load()),
      )
      .subscribe();
  }

  testConnection(): void {
    this.aiModelService.testConnection().subscribe({
      next: message => this.alertService.addAlert({ type: message.startsWith('OK') ? 'success' : 'warning', message }),
      error: () => this.alertService.addAlert({ type: 'danger', message: 'AI connection test failed. Check backend logs.' }),
    });
  }

  delete(aiModel: IAiModel): void {
    const modalRef = this.modalService.open(AiModelDeleteDialog, { size: 'lg', backdrop: 'static' });
    modalRef.componentInstance.aiModel = aiModel;
    // unsubscribe not needed because closed completes on modal close
    modalRef.closed
      .pipe(
        filter(reason => reason === ITEM_DELETED_EVENT),
        tap(() => this.load()),
      )
      .subscribe();
  }

  load(): void {
    this.queryBackend();
  }

  navigateToWithComponentValues(event: SortState): void {
    this.handleNavigation(event);
  }

  protected fillComponentAttributeFromRoute(params: ParamMap, data: Data): void {
    this.sortState.set(this.sortService.parseSortParam(params.get(SORT) ?? data[DEFAULT_SORT_DATA]));
  }

  protected refineData(data: IAiModel[]): IAiModel[] {
    const { predicate, order } = this.sortState();
    return predicate && order ? data.sort(this.sortService.startSort({ predicate, order })) : data;
  }

  protected fillComponentAttributesFromResponseBody(data: IAiModel[]): IAiModel[] {
    return this.refineData(data);
  }

  protected queryBackend(): void {
    const queryObject: any = {
      sort: this.sortService.buildSortParam(this.sortState()),
    };
    this.aiModelService.aiModelsParams.set(queryObject);
  }

  protected handleNavigation(sortState: SortState): void {
    const queryParamsObj = {
      sort: this.sortService.buildSortParam(sortState),
    };

    this.router.navigate(['./'], {
      relativeTo: this.activatedRoute,
      queryParams: queryParamsObj,
    });
  }
}
