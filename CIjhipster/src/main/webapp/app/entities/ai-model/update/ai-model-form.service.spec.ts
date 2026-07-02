import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../ai-model.test-samples';

import { AiModelFormService } from './ai-model-form.service';

describe('AiModel Form Service', () => {
  let service: AiModelFormService;

  beforeEach(() => {
    service = TestBed.inject(AiModelFormService);
  });

  describe('Service methods', () => {
    describe('createAiModelFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createAiModelFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            provider: expect.any(Object),
            modelName: expect.any(Object),
            isActive: expect.any(Object),
          }),
        );
      });

      it('passing IAiModel should create a new form with FormGroup', () => {
        const formGroup = service.createAiModelFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            provider: expect.any(Object),
            modelName: expect.any(Object),
            isActive: expect.any(Object),
          }),
        );
      });
    });

    describe('getAiModel', () => {
      it('should return NewAiModel for default AiModel initial value', () => {
        const formGroup = service.createAiModelFormGroup(sampleWithNewData);

        const aiModel = service.getAiModel(formGroup);

        expect(aiModel).toMatchObject(sampleWithNewData);
      });

      it('should return NewAiModel for empty AiModel initial value', () => {
        const formGroup = service.createAiModelFormGroup();

        const aiModel = service.getAiModel(formGroup);

        expect(aiModel).toMatchObject({});
      });

      it('should return IAiModel', () => {
        const formGroup = service.createAiModelFormGroup(sampleWithRequiredData);

        const aiModel = service.getAiModel(formGroup);

        expect(aiModel).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IAiModel should not enable id FormControl', () => {
        const formGroup = service.createAiModelFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewAiModel should disable id FormControl', () => {
        const formGroup = service.createAiModelFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
