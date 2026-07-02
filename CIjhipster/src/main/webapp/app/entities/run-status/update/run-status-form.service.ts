import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IRunStatus, NewRunStatus } from '../run-status.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IRunStatus for edit and NewRunStatusFormGroupInput for create.
 */
type RunStatusFormGroupInput = IRunStatus | PartialWithRequiredKeyOf<NewRunStatus>;

type RunStatusFormDefaults = Pick<NewRunStatus, 'id'>;

type RunStatusFormGroupContent = {
  id: FormControl<IRunStatus['id'] | NewRunStatus['id']>;
  code: FormControl<IRunStatus['code']>;
  name: FormControl<IRunStatus['name']>;
};

export type RunStatusFormGroup = FormGroup<RunStatusFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class RunStatusFormService {
  createRunStatusFormGroup(runStatus?: RunStatusFormGroupInput): RunStatusFormGroup {
    const runStatusRawValue = {
      ...this.getFormDefaults(),
      ...(runStatus ?? { id: null }),
    };
    return new FormGroup<RunStatusFormGroupContent>({
      id: new FormControl(
        { value: runStatusRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      code: new FormControl(runStatusRawValue.code, {
        validators: [Validators.required],
      }),
      name: new FormControl(runStatusRawValue.name, {
        validators: [Validators.required],
      }),
    });
  }

  getRunStatus(form: RunStatusFormGroup): IRunStatus | NewRunStatus {
    return form.getRawValue();
  }

  resetForm(form: RunStatusFormGroup, runStatus: RunStatusFormGroupInput): void {
    const runStatusRawValue = { ...this.getFormDefaults(), ...runStatus };
    form.reset({
      ...runStatusRawValue,
      id: { value: runStatusRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): RunStatusFormDefaults {
    return {
      id: null,
    };
  }
}
