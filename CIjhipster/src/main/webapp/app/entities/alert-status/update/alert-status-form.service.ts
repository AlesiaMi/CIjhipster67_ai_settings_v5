import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IAlertStatus, NewAlertStatus } from '../alert-status.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IAlertStatus for edit and NewAlertStatusFormGroupInput for create.
 */
type AlertStatusFormGroupInput = IAlertStatus | PartialWithRequiredKeyOf<NewAlertStatus>;

type AlertStatusFormDefaults = Pick<NewAlertStatus, 'id'>;

type AlertStatusFormGroupContent = {
  id: FormControl<IAlertStatus['id'] | NewAlertStatus['id']>;
  code: FormControl<IAlertStatus['code']>;
  name: FormControl<IAlertStatus['name']>;
};

export type AlertStatusFormGroup = FormGroup<AlertStatusFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class AlertStatusFormService {
  createAlertStatusFormGroup(alertStatus?: AlertStatusFormGroupInput): AlertStatusFormGroup {
    const alertStatusRawValue = {
      ...this.getFormDefaults(),
      ...(alertStatus ?? { id: null }),
    };
    return new FormGroup<AlertStatusFormGroupContent>({
      id: new FormControl(
        { value: alertStatusRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      code: new FormControl(alertStatusRawValue.code, {
        validators: [Validators.required],
      }),
      name: new FormControl(alertStatusRawValue.name, {
        validators: [Validators.required],
      }),
    });
  }

  getAlertStatus(form: AlertStatusFormGroup): IAlertStatus | NewAlertStatus {
    return form.getRawValue();
  }

  resetForm(form: AlertStatusFormGroup, alertStatus: AlertStatusFormGroupInput): void {
    const alertStatusRawValue = { ...this.getFormDefaults(), ...alertStatus };
    form.reset({
      ...alertStatusRawValue,
      id: { value: alertStatusRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): AlertStatusFormDefaults {
    return {
      id: null,
    };
  }
}
