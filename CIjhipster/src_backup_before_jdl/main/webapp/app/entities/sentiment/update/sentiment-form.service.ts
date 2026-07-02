import { Injectable } from '@angular/core';
import { FormControl, FormGroup, Validators } from '@angular/forms';

import { ISentiment, NewSentiment } from '../sentiment.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ISentiment for edit and NewSentimentFormGroupInput for create.
 */
type SentimentFormGroupInput = ISentiment | PartialWithRequiredKeyOf<NewSentiment>;

type SentimentFormDefaults = Pick<NewSentiment, 'id'>;

type SentimentFormGroupContent = {
  id: FormControl<ISentiment['id'] | NewSentiment['id']>;
  code: FormControl<ISentiment['code']>;
  name: FormControl<ISentiment['name']>;
};

export type SentimentFormGroup = FormGroup<SentimentFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class SentimentFormService {
  createSentimentFormGroup(sentiment?: SentimentFormGroupInput): SentimentFormGroup {
    const sentimentRawValue = {
      ...this.getFormDefaults(),
      ...(sentiment ?? { id: null }),
    };
    return new FormGroup<SentimentFormGroupContent>({
      id: new FormControl(
        { value: sentimentRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      code: new FormControl(sentimentRawValue.code, {
        validators: [Validators.required],
      }),
      name: new FormControl(sentimentRawValue.name, {
        validators: [Validators.required],
      }),
    });
  }

  getSentiment(form: SentimentFormGroup): ISentiment | NewSentiment {
    return form.getRawValue();
  }

  resetForm(form: SentimentFormGroup, sentiment: SentimentFormGroupInput): void {
    const sentimentRawValue = { ...this.getFormDefaults(), ...sentiment };
    form.reset({
      ...sentimentRawValue,
      id: { value: sentimentRawValue.id, disabled: true },
    });
  }

  private getFormDefaults(): SentimentFormDefaults {
    return {
      id: null,
    };
  }
}
