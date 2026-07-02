import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../analysis-status.test-samples';

import { AnalysisStatusFormService } from './analysis-status-form.service';

describe('AnalysisStatus Form Service', () => {
  let service: AnalysisStatusFormService;

  beforeEach(() => {
    service = TestBed.inject(AnalysisStatusFormService);
  });

  describe('Service methods', () => {
    describe('createAnalysisStatusFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createAnalysisStatusFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            code: expect.any(Object),
            name: expect.any(Object),
          }),
        );
      });

      it('passing IAnalysisStatus should create a new form with FormGroup', () => {
        const formGroup = service.createAnalysisStatusFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            code: expect.any(Object),
            name: expect.any(Object),
          }),
        );
      });
    });

    describe('getAnalysisStatus', () => {
      it('should return NewAnalysisStatus for default AnalysisStatus initial value', () => {
        const formGroup = service.createAnalysisStatusFormGroup(sampleWithNewData);

        const analysisStatus = service.getAnalysisStatus(formGroup);

        expect(analysisStatus).toMatchObject(sampleWithNewData);
      });

      it('should return NewAnalysisStatus for empty AnalysisStatus initial value', () => {
        const formGroup = service.createAnalysisStatusFormGroup();

        const analysisStatus = service.getAnalysisStatus(formGroup);

        expect(analysisStatus).toMatchObject({});
      });

      it('should return IAnalysisStatus', () => {
        const formGroup = service.createAnalysisStatusFormGroup(sampleWithRequiredData);

        const analysisStatus = service.getAnalysisStatus(formGroup);

        expect(analysisStatus).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IAnalysisStatus should not enable id FormControl', () => {
        const formGroup = service.createAnalysisStatusFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewAnalysisStatus should disable id FormControl', () => {
        const formGroup = service.createAnalysisStatusFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
