import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { IAlertSeverity } from '../alert-severity.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../alert-severity.test-samples';

import { AlertSeverityService } from './alert-severity.service';

const requireRestSample: IAlertSeverity = {
  ...sampleWithRequiredData,
};

describe('AlertSeverity Service', () => {
  let service: AlertSeverityService;
  let httpMock: HttpTestingController;
  let expectedResult: IAlertSeverity | IAlertSeverity[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(AlertSeverityService);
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

    it('should create a AlertSeverity', () => {
      const alertSeverity = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(alertSeverity).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a AlertSeverity', () => {
      const alertSeverity = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(alertSeverity).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a AlertSeverity', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of AlertSeverity', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a AlertSeverity', () => {
      service.delete(123).subscribe();

      const requests = httpMock.match({ method: 'DELETE' });
      expect(requests.length).toBe(1);
    });

    describe('addAlertSeverityToCollectionIfMissing', () => {
      it('should add a AlertSeverity to an empty array', () => {
        const alertSeverity: IAlertSeverity = sampleWithRequiredData;
        expectedResult = service.addAlertSeverityToCollectionIfMissing([], alertSeverity);
        expect(expectedResult).toEqual([alertSeverity]);
      });

      it('should not add a AlertSeverity to an array that contains it', () => {
        const alertSeverity: IAlertSeverity = sampleWithRequiredData;
        const alertSeverityCollection: IAlertSeverity[] = [
          {
            ...alertSeverity,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addAlertSeverityToCollectionIfMissing(alertSeverityCollection, alertSeverity);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a AlertSeverity to an array that doesn't contain it", () => {
        const alertSeverity: IAlertSeverity = sampleWithRequiredData;
        const alertSeverityCollection: IAlertSeverity[] = [sampleWithPartialData];
        expectedResult = service.addAlertSeverityToCollectionIfMissing(alertSeverityCollection, alertSeverity);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(alertSeverity);
      });

      it('should add only unique AlertSeverity to an array', () => {
        const alertSeverityArray: IAlertSeverity[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const alertSeverityCollection: IAlertSeverity[] = [sampleWithRequiredData];
        expectedResult = service.addAlertSeverityToCollectionIfMissing(alertSeverityCollection, ...alertSeverityArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const alertSeverity: IAlertSeverity = sampleWithRequiredData;
        const alertSeverity2: IAlertSeverity = sampleWithPartialData;
        expectedResult = service.addAlertSeverityToCollectionIfMissing([], alertSeverity, alertSeverity2);
        expect(expectedResult).toEqual([alertSeverity, alertSeverity2]);
      });

      it('should accept null and undefined values', () => {
        const alertSeverity: IAlertSeverity = sampleWithRequiredData;
        expectedResult = service.addAlertSeverityToCollectionIfMissing([], null, alertSeverity, undefined);
        expect(expectedResult).toEqual([alertSeverity]);
      });

      it('should return initial array if no AlertSeverity is added', () => {
        const alertSeverityCollection: IAlertSeverity[] = [sampleWithRequiredData];
        expectedResult = service.addAlertSeverityToCollectionIfMissing(alertSeverityCollection, undefined, null);
        expect(expectedResult).toEqual(alertSeverityCollection);
      });
    });

    describe('compareAlertSeverity', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareAlertSeverity(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 9809 };
        const entity2 = null;

        const compareResult1 = service.compareAlertSeverity(entity1, entity2);
        const compareResult2 = service.compareAlertSeverity(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 9809 };
        const entity2 = { id: 18308 };

        const compareResult1 = service.compareAlertSeverity(entity1, entity2);
        const compareResult2 = service.compareAlertSeverity(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 9809 };
        const entity2 = { id: 9809 };

        const compareResult1 = service.compareAlertSeverity(entity1, entity2);
        const compareResult2 = service.compareAlertSeverity(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
