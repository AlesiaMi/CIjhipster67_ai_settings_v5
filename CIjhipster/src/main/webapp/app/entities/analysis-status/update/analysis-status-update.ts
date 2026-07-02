import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { Observable, finalize } from 'rxjs';

import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { IAnalysisStatus } from '../analysis-status.model';
import { AnalysisStatusService } from '../service/analysis-status.service';

import { AnalysisStatusFormGroup, AnalysisStatusFormService } from './analysis-status-form.service';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'jhi-analysis-status-update',
  templateUrl: './analysis-status-update.html',
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class AnalysisStatusUpdate implements OnInit {
  readonly isSaving = signal(false);
  analysisStatus: IAnalysisStatus | null = null;

  protected analysisStatusService = inject(AnalysisStatusService);
  protected analysisStatusFormService = inject(AnalysisStatusFormService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: AnalysisStatusFormGroup = this.analysisStatusFormService.createAnalysisStatusFormGroup();

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ analysisStatus }) => {
      this.analysisStatus = analysisStatus;
      if (analysisStatus) {
        this.updateForm(analysisStatus);
      }
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const analysisStatus = this.analysisStatusFormService.getAnalysisStatus(this.editForm);
    if (analysisStatus.id === null) {
      this.subscribeToSaveResponse(this.analysisStatusService.create(analysisStatus));
    } else {
      this.subscribeToSaveResponse(this.analysisStatusService.update(analysisStatus));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IAnalysisStatus | null>): void {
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

  protected updateForm(analysisStatus: IAnalysisStatus): void {
    this.analysisStatus = analysisStatus;
    this.analysisStatusFormService.resetForm(this.editForm, analysisStatus);
  }
}
