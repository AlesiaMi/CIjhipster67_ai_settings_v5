import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IAnalysisStatus, NewAnalysisStatus } from '../analysis-status.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IAnalysisStatus for edit and NewAnalysisStatusFormGroupInput for create.
 */
type AnalysisStatusFormGroupInput = IAnalysisStatus | PartialWithRequiredKeyOf<NewAnalysisStatus>;

type AnalysisStatusFormDefaults = Pick<NewAnalysisStatus, 'id'>;

type AnalysisStatusFormGroupContent = {
  id: FormControl<IAnalysisStatus['id'] | NewAnalysisStatus['id']>;
  code: FormControl<IAnalysisStatus['code']>;
  name: FormControl<IAnalysisStatus['name']>;
};

export type AnalysisStatusFormGroup = FormGroup<AnalysisStatusFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class AnalysisStatusFormService {
  createAnalysisStatusFormGroup(analysisStatus?: AnalysisStatusFormGroupInput): AnalysisStatusFormGroup {
    const analysisStatusRawValue = {
      ...this.getFormDefaults(),
      ...(analysisStatus ?? { id: null }),
    };
    return new FormGroup<AnalysisStatusFormGroupContent>({
      id: new FormControl(
        { value: analysisStatusRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      code: new FormControl(analysisStatusRawValue.code, {
        validators: [Validators.required],
      }),
      name: new FormControl(analysisStatusRawValue.name, {
        validators: [Validators.required],
      }),
    });
  }

  getAnalysisStatus(form: AnalysisStatusFormGroup): IAnalysisStatus | NewAnalysisStatus {
    return form.getRawValue();
  }

  resetForm(form: AnalysisStatusFormGroup, analysisStatus: AnalysisStatusFormGroupInput): void {
    const analysisStatusRawValue = { ...this.getFormDefaults(), ...analysisStatus };
    form.reset({
      ...analysisStatusRawValue,
      id: { value: analysisStatusRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): AnalysisStatusFormDefaults {
    return {
      id: null,
    };
  }
}
