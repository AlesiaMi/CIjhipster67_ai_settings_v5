import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { Observable, finalize } from 'rxjs';

import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { IAlertSeverity } from '../alert-severity.model';
import { AlertSeverityService } from '../service/alert-severity.service';

import { AlertSeverityFormGroup, AlertSeverityFormService } from './alert-severity-form.service';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'jhi-alert-severity-update',
  templateUrl: './alert-severity-update.html',
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class AlertSeverityUpdate implements OnInit {
  readonly isSaving = signal(false);
  alertSeverity: IAlertSeverity | null = null;

  protected alertSeverityService = inject(AlertSeverityService);
  protected alertSeverityFormService = inject(AlertSeverityFormService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: AlertSeverityFormGroup = this.alertSeverityFormService.createAlertSeverityFormGroup();

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ alertSeverity }) => {
      this.alertSeverity = alertSeverity;
      if (alertSeverity) {
        this.updateForm(alertSeverity);
      }
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const alertSeverity = this.alertSeverityFormService.getAlertSeverity(this.editForm);
    if (alertSeverity.id === null) {
      this.subscribeToSaveResponse(this.alertSeverityService.create(alertSeverity));
    } else {
      this.subscribeToSaveResponse(this.alertSeverityService.update(alertSeverity));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IAlertSeverity | null>): void {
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

  protected updateForm(alertSeverity: IAlertSeverity): void {
    this.alertSeverity = alertSeverity;
    this.alertSeverityFormService.resetForm(this.editForm, alertSeverity);
  }
}
