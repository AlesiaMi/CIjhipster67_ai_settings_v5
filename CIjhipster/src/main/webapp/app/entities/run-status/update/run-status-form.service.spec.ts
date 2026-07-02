import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../run-status.test-samples';

import { RunStatusFormService } from './run-status-form.service';

describe('RunStatus Form Service', () => {
  let service: RunStatusFormService;

  beforeEach(() => {
    service = TestBed.inject(RunStatusFormService);
  });

  describe('Service methods', () => {
    describe('createRunStatusFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createRunStatusFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            code: expect.any(Object),
            name: expect.any(Object),
          }),
        );
      });

      it('passing IRunStatus should create a new form with FormGroup', () => {
        const formGroup = service.createRunStatusFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            code: expect.any(Object),
            name: expect.any(Object),
          }),
        );
      });
    });

    describe('getRunStatus', () => {
      it('should return NewRunStatus for default RunStatus initial value', () => {
        const formGroup = service.createRunStatusFormGroup(sampleWithNewData);

        const runStatus = service.getRunStatus(formGroup);

        expect(runStatus).toMatchObject(sampleWithNewData);
      });

      it('should return NewRunStatus for empty RunStatus initial value', () => {
        const formGroup = service.createRunStatusFormGroup();

        const runStatus = service.getRunStatus(formGroup);

        expect(runStatus).toMatchObject({});
      });

      it('should return IRunStatus', () => {
        const formGroup = service.createRunStatusFormGroup(sampleWithRequiredData);

        const runStatus = service.getRunStatus(formGroup);

        expect(runStatus).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IRunStatus should not enable id FormControl', () => {
        const formGroup = service.createRunStatusFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewRunStatus should disable id FormControl', () => {
        const formGroup = service.createRunStatusFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
