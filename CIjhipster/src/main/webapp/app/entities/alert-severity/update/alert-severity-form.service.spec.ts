import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../alert-severity.test-samples';

import { AlertSeverityFormService } from './alert-severity-form.service';

describe('AlertSeverity Form Service', () => {
  let service: AlertSeverityFormService;

  beforeEach(() => {
    service = TestBed.inject(AlertSeverityFormService);
  });

  describe('Service methods', () => {
    describe('createAlertSeverityFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createAlertSeverityFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            code: expect.any(Object),
            name: expect.any(Object),
          }),
        );
      });

      it('passing IAlertSeverity should create a new form with FormGroup', () => {
        const formGroup = service.createAlertSeverityFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            code: expect.any(Object),
            name: expect.any(Object),
          }),
        );
      });
    });

    describe('getAlertSeverity', () => {
      it('should return NewAlertSeverity for default AlertSeverity initial value', () => {
        const formGroup = service.createAlertSeverityFormGroup(sampleWithNewData);

        const alertSeverity = service.getAlertSeverity(formGroup);

        expect(alertSeverity).toMatchObject(sampleWithNewData);
      });

      it('should return NewAlertSeverity for empty AlertSeverity initial value', () => {
        const formGroup = service.createAlertSeverityFormGroup();

        const alertSeverity = service.getAlertSeverity(formGroup);

        expect(alertSeverity).toMatchObject({});
      });

      it('should return IAlertSeverity', () => {
        const formGroup = service.createAlertSeverityFormGroup(sampleWithRequiredData);

        const alertSeverity = service.getAlertSeverity(formGroup);

        expect(alertSeverity).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IAlertSeverity should not enable id FormControl', () => {
        const formGroup = service.createAlertSeverityFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewAlertSeverity should disable id FormControl', () => {
        const formGroup = service.createAlertSeverityFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
