import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../sentiment.test-samples';

import { SentimentFormService } from './sentiment-form.service';

describe('Sentiment Form Service', () => {
  let service: SentimentFormService;

  beforeEach(() => {
    service = TestBed.inject(SentimentFormService);
  });

  describe('Service methods', () => {
    describe('createSentimentFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createSentimentFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            code: expect.any(Object),
            name: expect.any(Object),
          }),
        );
      });

      it('passing ISentiment should create a new form with FormGroup', () => {
        const formGroup = service.createSentimentFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            code: expect.any(Object),
            name: expect.any(Object),
          }),
        );
      });
    });

    describe('getSentiment', () => {
      it('should return NewSentiment for default Sentiment initial value', () => {
        const formGroup = service.createSentimentFormGroup(sampleWithNewData);

        const sentiment = service.getSentiment(formGroup);

        expect(sentiment).toMatchObject(sampleWithNewData);
      });

      it('should return NewSentiment for empty Sentiment initial value', () => {
        const formGroup = service.createSentimentFormGroup();

        const sentiment = service.getSentiment(formGroup);

        expect(sentiment).toMatchObject({});
      });

      it('should return ISentiment', () => {
        const formGroup = service.createSentimentFormGroup(sampleWithRequiredData);

        const sentiment = service.getSentiment(formGroup);

        expect(sentiment).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing ISentiment should not enable id FormControl', () => {
        const formGroup = service.createSentimentFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewSentiment should disable id FormControl', () => {
        const formGroup = service.createSentimentFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
