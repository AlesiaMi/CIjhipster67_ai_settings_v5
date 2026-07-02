import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { Observable, finalize } from 'rxjs';

import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { IAlertStatus } from '../alert-status.model';
import { AlertStatusService } from '../service/alert-status.service';

import { AlertStatusFormGroup, AlertStatusFormService } from './alert-status-form.service';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'jhi-alert-status-update',
  templateUrl: './alert-status-update.html',
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class AlertStatusUpdate implements OnInit {
  readonly isSaving = signal(false);
  alertStatus: IAlertStatus | null = null;

  protected alertStatusService = inject(AlertStatusService);
  protected alertStatusFormService = inject(AlertStatusFormService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: AlertStatusFormGroup = this.alertStatusFormService.createAlertStatusFormGroup();

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ alertStatus }) => {
      this.alertStatus = alertStatus;
      if (alertStatus) {
        this.updateForm(alertStatus);
      }
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const alertStatus = this.alertStatusFormService.getAlertStatus(this.editForm);
    if (alertStatus.id === null) {
      this.subscribeToSaveResponse(this.alertStatusService.create(alertStatus));
    } else {
      this.subscribeToSaveResponse(this.alertStatusService.update(alertStatus));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IAlertStatus | null>): void {
    result.pipe(finalize(() => this.onSaveFinalize())).subscribe({
      next: () => this.onSaveSuccess(),
      error: () => this.onSaveError(),
    });
  }

  protected onSaveSuccess(): void {
    this.previousState();
  }

  protected onSaveError(): void {
    // Api for inheritance.
  }

  protected onSaveFinalize(): void {
    this.isSaving.set(false);
  }

  protected updateForm(alertStatus: IAlertStatus): void {
    this.alertStatus = alertStatus;
    this.alertStatusFormService.resetForm(this.editForm, alertStatus);
  }
}
