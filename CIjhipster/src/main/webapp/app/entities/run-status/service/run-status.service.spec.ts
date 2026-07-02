import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { IRunStatus } from '../run-status.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../run-status.test-samples';

import { RunStatusService } from './run-status.service';

const requireRestSample: IRunStatus = {
  ...sampleWithRequiredData,
};

describe('RunStatus Service', () => {
  let service: RunStatusService;
  let httpMock: HttpTestingController;
  let expectedResult: IRunStatus | IRunStatus[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(RunStatusService);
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

    it('should create a RunStatus', () => {
      const runStatus = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(runStatus).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a RunStatus', () => {
      const runStatus = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(runStatus).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a RunStatus', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of RunStatus', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a RunStatus', () => {
      service.delete(123).subscribe();

      const requests = httpMock.match({ method: 'DELETE' });
      expect(requests.length).toBe(1);
    });

    describe('addRunStatusToCollectionIfMissing', () => {
      it('should add a RunStatus to an empty array', () => {
        const runStatus: IRunStatus = sampleWithRequiredData;
        expectedResult = service.addRunStatusToCollectionIfMissing([], runStatus);
        expect(expectedResult).toEqual([runStatus]);
      });

      it('should not add a RunStatus to an array that contains it', () => {
        const runStatus: IRunStatus = sampleWithRequiredData;
        const runStatusCollection: IRunStatus[] = [
          {
            ...runStatus,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addRunStatusToCollectionIfMissing(runStatusCollection, runStatus);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a RunStatus to an array that doesn't contain it", () => {
        const runStatus: IRunStatus = sampleWithRequiredData;
        const runStatusCollection: IRunStatus[] = [sampleWithPartialData];
        expectedResult = service.addRunStatusToCollectionIfMissing(runStatusCollection, runStatus);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(runStatus);
      });

      it('should add only unique RunStatus to an array', () => {
        const runStatusArray: IRunStatus[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const runStatusCollection: IRunStatus[] = [sampleWithRequiredData];
        expectedResult = service.addRunStatusToCollectionIfMissing(runStatusCollection, ...runStatusArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const runStatus: IRunStatus = sampleWithRequiredData;
        const runStatus2: IRunStatus = sampleWithPartialData;
        expectedResult = service.addRunStatusToCollectionIfMissing([], runStatus, runStatus2);
        expect(expectedResult).toEqual([runStatus, runStatus2]);
      });

      it('should accept null and undefined values', () => {
        const runStatus: IRunStatus = sampleWithRequiredData;
        expectedResult = service.addRunStatusToCollectionIfMissing([], null, runStatus, undefined);
        expect(expectedResult).toEqual([runStatus]);
      });

      it('should return initial array if no RunStatus is added', () => {
        const runStatusCollection: IRunStatus[] = [sampleWithRequiredData];
        expectedResult = service.addRunStatusToCollectionIfMissing(runStatusCollection, undefined, null);
        expect(expectedResult).toEqual(runStatusCollection);
      });
    });

    describe('compareRunStatus', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareRunStatus(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 17092 };
        const entity2 = null;

        const compareResult1 = service.compareRunStatus(entity1, entity2);
        const compareResult2 = service.compareRunStatus(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 17092 };
        const entity2 = { id: 10676 };

        const compareResult1 = service.compareRunStatus(entity1, entity2);
        const compareResult2 = service.compareRunStatus(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 17092 };
        const entity2 = { id: 17092 };

        const compareResult1 = service.compareRunStatus(entity1, entity2);
        const compareResult2 = service.compareRunStatus(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
