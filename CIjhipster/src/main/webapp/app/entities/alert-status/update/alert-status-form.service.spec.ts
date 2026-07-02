import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../alert-status.test-samples';

import { AlertStatusFormService } from './alert-status-form.service';

describe('AlertStatus Form Service', () => {
  let service: AlertStatusFormService;

  beforeEach(() => {
    service = TestBed.inject(AlertStatusFormService);
  });

  describe('Service methods', () => {
    describe('createAlertStatusFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createAlertStatusFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            code: expect.any(Object),
            name: expect.any(Object),
          }),
        );
      });

      it('passing IAlertStatus should create a new form with FormGroup', () => {
        const formGroup = service.createAlertStatusFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            code: expect.any(Object),
            name: expect.any(Object),
          }),
        );
      });
    });

    describe('getAlertStatus', () => {
      it('should return NewAlertStatus for default AlertStatus initial value', () => {
        const formGroup = service.createAlertStatusFormGroup(sampleWithNewData);

        const alertStatus = service.getAlertStatus(formGroup);

        expect(alertStatus).toMatchObject(sampleWithNewData);
      });

      it('should return NewAlertStatus for empty AlertStatus initial value', () => {
        const formGroup = service.createAlertStatusFormGroup();

        const alertStatus = service.getAlertStatus(formGroup);

        expect(alertStatus).toMatchObject({});
      });

      it('should return IAlertStatus', () => {
        const formGroup = service.createAlertStatusFormGroup(sampleWithRequiredData);

        const alertStatus = service.getAlertStatus(formGroup);

        expect(alertStatus).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IAlertStatus should not enable id FormControl', () => {
        const formGroup = service.createAlertStatusFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewAlertStatus should disable id FormControl', () => {
        const formGroup = service.createAlertStatusFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
