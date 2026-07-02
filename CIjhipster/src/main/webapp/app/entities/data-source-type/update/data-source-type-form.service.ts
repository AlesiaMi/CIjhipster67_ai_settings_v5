import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IDataSourceType, NewDataSourceType } from '../data-source-type.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IDataSourceType for edit and NewDataSourceTypeFormGroupInput for create.
 */
type DataSourceTypeFormGroupInput = IDataSourceType | PartialWithRequiredKeyOf<NewDataSourceType>;

type DataSourceTypeFormDefaults = Pick<NewDataSourceType, 'id'>;

type DataSourceTypeFormGroupContent = {
  id: FormControl<IDataSourceType['id'] | NewDataSourceType['id']>;
  code: FormControl<IDataSourceType['code']>;
  name: FormControl<IDataSourceType['name']>;
};

export type DataSourceTypeFormGroup = FormGroup<DataSourceTypeFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class DataSourceTypeFormService {
  createDataSourceTypeFormGroup(dataSourceType?: DataSourceTypeFormGroupInput): DataSourceTypeFormGroup {
    const dataSourceTypeRawValue = {
      ...this.getFormDefaults(),
      ...(dataSourceType ?? { id: null }),
    };
    return new FormGroup<DataSourceTypeFormGroupContent>({
      id: new FormControl(
        { value: dataSourceTypeRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      code: new FormControl(dataSourceTypeRawValue.code, {
        validators: [Validators.required],
      }),
      name: new FormControl(dataSourceTypeRawValue.name, {
        validators: [Validators.required],
      }),
    });
  }

  getDataSourceType(form: DataSourceTypeFormGroup): IDataSourceType | NewDataSourceType {
    return form.getRawValue();
  }

  resetForm(form: DataSourceTypeFormGroup, dataSourceType: DataSourceTypeFormGroupInput): void {
    const dataSourceTypeRawValue = { ...this.getFormDefaults(), ...dataSourceType };
    form.reset({
      ...dataSourceTypeRawValue,
      id: { value: dataSourceTypeRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): DataSourceTypeFormDefaults {
    return {
      id: null,
    };
  }
}
