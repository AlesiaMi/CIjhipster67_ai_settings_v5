import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { Observable, finalize } from 'rxjs';

import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { IAiModel } from '../ai-model.model';
import { AiModelService } from '../service/ai-model.service';

import { AiModelFormGroup, AiModelFormService } from './ai-model-form.service';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'jhi-ai-model-update',
  templateUrl: './ai-model-update.html',
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class AiModelUpdate implements OnInit {
  readonly isSaving = signal(false);
  aiModel: IAiModel | null = null;

  protected aiModelService = inject(AiModelService);
  protected aiModelFormService = inject(AiModelFormService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: AiModelFormGroup = this.aiModelFormService.createAiModelFormGroup();

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ aiModel }) => {
      this.aiModel = aiModel;
      if (aiModel) {
        this.updateForm(aiModel);
      }
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const aiModel = this.aiModelFormService.getAiModel(this.editForm);
    if (aiModel.id === null) {
      this.subscribeToSaveResponse(this.aiModelService.create(aiModel));
    } else {
      this.subscribeToSaveResponse(this.aiModelService.update(aiModel));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IAiModel | null>): void {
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

  protected updateForm(aiModel: IAiModel): void {
    this.aiModel = aiModel;
    this.aiModelFormService.resetForm(this.editForm, aiModel);
  }
}
