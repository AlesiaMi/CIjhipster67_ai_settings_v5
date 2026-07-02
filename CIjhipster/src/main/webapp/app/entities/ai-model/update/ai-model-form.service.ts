import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { IAiModel, NewAiModel } from '../ai-model.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IAiModel for edit and NewAiModelFormGroupInput for create.
 */
type AiModelFormGroupInput = IAiModel | PartialWithRequiredKeyOf<NewAiModel>;

type AiModelFormDefaults = Pick<NewAiModel, 'id' | 'isActive'>;

type AiModelFormGroupContent = {
  id: FormControl<IAiModel['id'] | NewAiModel['id']>;
  provider: FormControl<IAiModel['provider']>;
  modelName: FormControl<IAiModel['modelName']>;
  isActive: FormControl<IAiModel['isActive']>;
  apiKey: FormControl<IAiModel['apiKey']>;
  baseUrl: FormControl<IAiModel['baseUrl']>;
};

export type AiModelFormGroup = FormGroup<AiModelFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class AiModelFormService {
  createAiModelFormGroup(aiModel?: AiModelFormGroupInput): AiModelFormGroup {
    const aiModelRawValue = {
      ...this.getFormDefaults(),
      ...(aiModel ?? { id: null }),
    };
    return new FormGroup<AiModelFormGroupContent>({
      id: new FormControl(
        { value: aiModelRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      provider: new FormControl(aiModelRawValue.provider, {
        validators: [Validators.required],
      }),
      modelName: new FormControl(aiModelRawValue.modelName, {
        validators: [Validators.required],
      }),
      isActive: new FormControl(aiModelRawValue.isActive, {
        validators: [Validators.required],
      }),
      apiKey: new FormControl(aiModelRawValue.apiKey),
      baseUrl: new FormControl(aiModelRawValue.baseUrl),
    });
  }

  getAiModel(form: AiModelFormGroup): IAiModel | NewAiModel {
    return form.getRawValue();
  }

  resetForm(form: AiModelFormGroup, aiModel: AiModelFormGroupInput): void {
    const aiModelRawValue = { ...this.getFormDefaults(), ...aiModel };
    form.reset({
      ...aiModelRawValue,
      id: { value: aiModelRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): AiModelFormDefaults {
    return {
      id: null,
      isActive: false,
    };
  }
}
