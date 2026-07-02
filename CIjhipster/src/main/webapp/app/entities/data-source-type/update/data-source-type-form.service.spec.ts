import { beforeEach, describe, expect, it } from 'vitest';
import { TestBed } from '@angular/core/testing';

import { sampleWithNewData, sampleWithRequiredData } from '../data-source-type.test-samples';

import { DataSourceTypeFormService } from './data-source-type-form.service';

describe('DataSourceType Form Service', () => {
  let service: DataSourceTypeFormService;

  beforeEach(() => {
    service = TestBed.inject(DataSourceTypeFormService);
  });

  describe('Service methods', () => {
    describe('createDataSourceTypeFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createDataSourceTypeFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            code: expect.any(Object),
            name: expect.any(Object),
          }),
        );
      });

      it('passing IDataSourceType should create a new form with FormGroup', () => {
        const formGroup = service.createDataSourceTypeFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            code: expect.any(Object),
            name: expect.any(Object),
          }),
        );
      });
    });

    describe('getDataSourceType', () => {
      it('should return NewDataSourceType for default DataSourceType initial value', () => {
        const formGroup = service.createDataSourceTypeFormGroup(sampleWithNewData);

        const dataSourceType = service.getDataSourceType(formGroup);

        expect(dataSourceType).toMatchObject(sampleWithNewData);
      });

      it('should return NewDataSourceType for empty DataSourceType initial value', () => {
        const formGroup = service.createDataSourceTypeFormGroup();

        const dataSourceType = service.getDataSourceType(formGroup);

        expect(dataSourceType).toMatchObject({});
      });

      it('should return IDataSourceType', () => {
        const formGroup = service.createDataSourceTypeFormGroup(sampleWithRequiredData);

        const dataSourceType = service.getDataSourceType(formGroup);

        expect(dataSourceType).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IDataSourceType should not enable id FormControl', () => {
        const formGroup = service.createDataSourceTypeFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewDataSourceType should disable id FormControl', () => {
        const formGroup = service.createDataSourceTypeFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
