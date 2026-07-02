import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { Observable, finalize } from 'rxjs';

import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { IRunStatus } from '../run-status.model';
import { RunStatusService } from '../service/run-status.service';

import { RunStatusFormGroup, RunStatusFormService } from './run-status-form.service';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'jhi-run-status-update',
  templateUrl: './run-status-update.html',
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class RunStatusUpdate implements OnInit {
  readonly isSaving = signal(false);
  runStatus: IRunStatus | null = null;

  protected runStatusService = inject(RunStatusService);
  protected runStatusFormService = inject(RunStatusFormService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: RunStatusFormGroup = this.runStatusFormService.createRunStatusFormGroup();

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ runStatus }) => {
      this.runStatus = runStatus;
      if (runStatus) {
        this.updateForm(runStatus);
      }
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const runStatus = this.runStatusFormService.getRunStatus(this.editForm);
    if (runStatus.id === null) {
      this.subscribeToSaveResponse(this.runStatusService.create(runStatus));
    } else {
      this.subscribeToSaveResponse(this.runStatusService.update(runStatus));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IRunStatus | null>): void {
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

  protected updateForm(runStatus: IRunStatus): void {
    this.runStatus = runStatus;
    this.runStatusFormService.resetForm(this.editForm, runStatus);
  }
}
