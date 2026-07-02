import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IAlertSeverity, NewAlertSeverity } from '../alert-severity.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IAlertSeverity for edit and NewAlertSeverityFormGroupInput for create.
 */
type AlertSeverityFormGroupInput = IAlertSeverity | PartialWithRequiredKeyOf<NewAlertSeverity>;

type AlertSeverityFormDefaults = Pick<NewAlertSeverity, 'id'>;

type AlertSeverityFormGroupContent = {
  id: FormControl<IAlertSeverity['id'] | NewAlertSeverity['id']>;
  code: FormControl<IAlertSeverity['code']>;
  name: FormControl<IAlertSeverity['name']>;
};

export type AlertSeverityFormGroup = FormGroup<AlertSeverityFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class AlertSeverityFormService {
  createAlertSeverityFormGroup(alertSeverity?: AlertSeverityFormGroupInput): AlertSeverityFormGroup {
    const alertSeverityRawValue = {
      ...this.getFormDefaults(),
      ...(alertSeverity ?? { id: null }),
    };
    return new FormGroup<AlertSeverityFormGroupContent>({
      id: new FormControl(
        { value: alertSeverityRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      code: new FormControl(alertSeverityRawValue.code, {
        validators: [Validators.required],
      }),
      name: new FormControl(alertSeverityRawValue.name, {
        validators: [Validators.required],
      }),
    });
  }

  getAlertSeverity(form: AlertSeverityFormGroup): IAlertSeverity | NewAlertSeverity {
    return form.getRawValue();
  }

  resetForm(form: AlertSeverityFormGroup, alertSeverity: AlertSeverityFormGroupInput): void {
    const alertSeverityRawValue = { ...this.getFormDefaults(), ...alertSeverity };
    form.reset({
      ...alertSeverityRawValue,
      id: { value: alertSeverityRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): AlertSeverityFormDefaults {
    return {
      id: null,
    };
  }
}
