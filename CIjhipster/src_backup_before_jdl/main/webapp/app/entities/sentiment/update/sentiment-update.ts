import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { Observable, finalize } from 'rxjs';

import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { ISentiment } from '../sentiment.model';
import { SentimentService } from '../service/sentiment.service';

import { SentimentFormGroup, SentimentFormService } from './sentiment-form.service';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'jhi-sentiment-update',
  templateUrl: './sentiment-update.html',
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class SentimentUpdate implements OnInit {
  readonly isSaving = signal(false);
  sentiment: ISentiment | null = null;

  protected sentimentService = inject(SentimentService);
  protected sentimentFormService = inject(SentimentFormService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: SentimentFormGroup = this.sentimentFormService.createSentimentFormGroup();

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ sentiment }) => {
      this.sentiment = sentiment;
      if (sentiment) {
        this.updateForm(sentiment);
      }
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const sentiment = this.sentimentFormService.getSentiment(this.editForm);
    if (sentiment.id === null) {
      this.subscribeToSaveResponse(this.sentimentService.create(sentiment));
    } else {
      this.subscribeToSaveResponse(this.sentimentService.update(sentiment));
    }
  }

  protected subscribeToSaveResponse(result: Observable<ISentiment | null>): void {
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

  protected updateForm(sentiment: ISentiment): void {
    this.sentiment = sentiment;
    this.sentimentFormService.resetForm(this.editForm, sentiment);
  }
}
