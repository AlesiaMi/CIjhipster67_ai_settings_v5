import { ChangeDetectionStrategy, Component, OnInit, inject, signal } from '@angular/core';
import { ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

import { FontAwesomeModule } from '@fortawesome/angular-fontawesome';
import { TranslateModule } from '@ngx-translate/core';
import { Observable, finalize } from 'rxjs';

import { AlertError } from 'app/shared/alert/alert-error';
import { TranslateDirective } from 'app/shared/language';
import { IDataSourceType } from '../data-source-type.model';
import { DataSourceTypeService } from '../service/data-source-type.service';

import { DataSourceTypeFormGroup, DataSourceTypeFormService } from './data-source-type-form.service';

@Component({
  changeDetection: ChangeDetectionStrategy.OnPush,
  selector: 'jhi-data-source-type-update',
  templateUrl: './data-source-type-update.html',
  imports: [TranslateDirective, TranslateModule, FontAwesomeModule, AlertError, ReactiveFormsModule],
})
export class DataSourceTypeUpdate implements OnInit {
  readonly isSaving = signal(false);
  dataSourceType: IDataSourceType | null = null;

  protected dataSourceTypeService = inject(DataSourceTypeService);
  protected dataSourceTypeFormService = inject(DataSourceTypeFormService);
  protected activatedRoute = inject(ActivatedRoute);

  // eslint-disable-next-line @typescript-eslint/member-ordering
  editForm: DataSourceTypeFormGroup = this.dataSourceTypeFormService.createDataSourceTypeFormGroup();

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ dataSourceType }) => {
      this.dataSourceType = dataSourceType;
      if (dataSourceType) {
        this.updateForm(dataSourceType);
      }
    });
  }

  previousState(): void {
    globalThis.history.back();
  }

  save(): void {
    this.isSaving.set(true);
    const dataSourceType = this.dataSourceTypeFormService.getDataSourceType(this.editForm);
    if (dataSourceType.id === null) {
      this.subscribeToSaveResponse(this.dataSourceTypeService.create(dataSourceType));
    } else {
      this.subscribeToSaveResponse(this.dataSourceTypeService.update(dataSourceType));
    }
  }

  protected subscribeToSaveResponse(result: Observable<IDataSourceType | null>): void {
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

  protected updateForm(dataSourceType: IDataSourceType): void {
    this.dataSourceType = dataSourceType;
    this.dataSourceTypeFormService.resetForm(this.editForm, dataSourceType);
  }
}
