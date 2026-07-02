import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { IDataSourceType } from '../data-source-type.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../data-source-type.test-samples';

import { DataSourceTypeService } from './data-source-type.service';

const requireRestSample: IDataSourceType = {
  ...sampleWithRequiredData,
};

describe('DataSourceType Service', () => {
  let service: DataSourceTypeService;
  let httpMock: HttpTestingController;
  let expectedResult: IDataSourceType | IDataSourceType[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(DataSourceTypeService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  describe('Service methods', () => {
    it('should find an element', () => {
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.find(123).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should create a DataSourceType', () => {
      const dataSourceType = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(dataSourceType).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a DataSourceType', () => {
      const dataSourceType = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(dataSourceType).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a DataSourceType', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of DataSourceType', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a DataSourceType', () => {
      service.delete(123).subscribe();

      const requests = httpMock.match({ method: 'DELETE' });
      expect(requests.length).toBe(1);
    });

    describe('addDataSourceTypeToCollectionIfMissing', () => {
      it('should add a DataSourceType to an empty array', () => {
        const dataSourceType: IDataSourceType = sampleWithRequiredData;
        expectedResult = service.addDataSourceTypeToCollectionIfMissing([], dataSourceType);
        expect(expectedResult).toEqual([dataSourceType]);
      });

      it('should not add a DataSourceType to an array that contains it', () => {
        const dataSourceType: IDataSourceType = sampleWithRequiredData;
        const dataSourceTypeCollection: IDataSourceType[] = [
          {
            ...dataSourceType,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addDataSourceTypeToCollectionIfMissing(dataSourceTypeCollection, dataSourceType);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a DataSourceType to an array that doesn't contain it", () => {
        const dataSourceType: IDataSourceType = sampleWithRequiredData;
        const dataSourceTypeCollection: IDataSourceType[] = [sampleWithPartialData];
        expectedResult = service.addDataSourceTypeToCollectionIfMissing(dataSourceTypeCollection, dataSourceType);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(dataSourceType);
      });

      it('should add only unique DataSourceType to an array', () => {
        const dataSourceTypeArray: IDataSourceType[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const dataSourceTypeCollection: IDataSourceType[] = [sampleWithRequiredData];
        expectedResult = service.addDataSourceTypeToCollectionIfMissing(dataSourceTypeCollection, ...dataSourceTypeArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const dataSourceType: IDataSourceType = sampleWithRequiredData;
        const dataSourceType2: IDataSourceType = sampleWithPartialData;
        expectedResult = service.addDataSourceTypeToCollectionIfMissing([], dataSourceType, dataSourceType2);
        expect(expectedResult).toEqual([dataSourceType, dataSourceType2]);
      });

      it('should accept null and undefined values', () => {
        const dataSourceType: IDataSourceType = sampleWithRequiredData;
        expectedResult = service.addDataSourceTypeToCollectionIfMissing([], null, dataSourceType, undefined);
        expect(expectedResult).toEqual([dataSourceType]);
      });

      it('should return initial array if no DataSourceType is added', () => {
        const dataSourceTypeCollection: IDataSourceType[] = [sampleWithRequiredData];
        expectedResult = service.addDataSourceTypeToCollectionIfMissing(dataSourceTypeCollection, undefined, null);
        expect(expectedResult).toEqual(dataSourceTypeCollection);
      });
    });

    describe('compareDataSourceType', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareDataSourceType(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 18906 };
        const entity2 = null;

        const compareResult1 = service.compareDataSourceType(entity1, entity2);
        const compareResult2 = service.compareDataSourceType(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 18906 };
        const entity2 = { id: 18319 };

        const compareResult1 = service.compareDataSourceType(entity1, entity2);
        const compareResult2 = service.compareDataSourceType(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 18906 };
        const entity2 = { id: 18906 };

        const compareResult1 = service.compareDataSourceType(entity1, entity2);
        const compareResult2 = service.compareDataSourceType(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
