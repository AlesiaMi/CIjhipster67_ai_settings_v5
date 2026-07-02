import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { IAnalysisStatus } from '../analysis-status.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../analysis-status.test-samples';

import { AnalysisStatusService } from './analysis-status.service';

const requireRestSample: IAnalysisStatus = {
  ...sampleWithRequiredData,
};

describe('AnalysisStatus Service', () => {
  let service: AnalysisStatusService;
  let httpMock: HttpTestingController;
  let expectedResult: IAnalysisStatus | IAnalysisStatus[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(AnalysisStatusService);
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

    it('should create a AnalysisStatus', () => {
      const analysisStatus = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(analysisStatus).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a AnalysisStatus', () => {
      const analysisStatus = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(analysisStatus).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a AnalysisStatus', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of AnalysisStatus', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a AnalysisStatus', () => {
      service.delete(123).subscribe();

      const requests = httpMock.match({ method: 'DELETE' });
      expect(requests.length).toBe(1);
    });

    describe('addAnalysisStatusToCollectionIfMissing', () => {
      it('should add a AnalysisStatus to an empty array', () => {
        const analysisStatus: IAnalysisStatus = sampleWithRequiredData;
        expectedResult = service.addAnalysisStatusToCollectionIfMissing([], analysisStatus);
        expect(expectedResult).toEqual([analysisStatus]);
      });

      it('should not add a AnalysisStatus to an array that contains it', () => {
        const analysisStatus: IAnalysisStatus = sampleWithRequiredData;
        const analysisStatusCollection: IAnalysisStatus[] = [
          {
            ...analysisStatus,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addAnalysisStatusToCollectionIfMissing(analysisStatusCollection, analysisStatus);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a AnalysisStatus to an array that doesn't contain it", () => {
        const analysisStatus: IAnalysisStatus = sampleWithRequiredData;
        const analysisStatusCollection: IAnalysisStatus[] = [sampleWithPartialData];
        expectedResult = service.addAnalysisStatusToCollectionIfMissing(analysisStatusCollection, analysisStatus);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(analysisStatus);
      });

      it('should add only unique AnalysisStatus to an array', () => {
        const analysisStatusArray: IAnalysisStatus[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const analysisStatusCollection: IAnalysisStatus[] = [sampleWithRequiredData];
        expectedResult = service.addAnalysisStatusToCollectionIfMissing(analysisStatusCollection, ...analysisStatusArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const analysisStatus: IAnalysisStatus = sampleWithRequiredData;
        const analysisStatus2: IAnalysisStatus = sampleWithPartialData;
        expectedResult = service.addAnalysisStatusToCollectionIfMissing([], analysisStatus, analysisStatus2);
        expect(expectedResult).toEqual([analysisStatus, analysisStatus2]);
      });

      it('should accept null and undefined values', () => {
        const analysisStatus: IAnalysisStatus = sampleWithRequiredData;
        expectedResult = service.addAnalysisStatusToCollectionIfMissing([], null, analysisStatus, undefined);
        expect(expectedResult).toEqual([analysisStatus]);
      });

      it('should return initial array if no AnalysisStatus is added', () => {
        const analysisStatusCollection: IAnalysisStatus[] = [sampleWithRequiredData];
        expectedResult = service.addAnalysisStatusToCollectionIfMissing(analysisStatusCollection, undefined, null);
        expect(expectedResult).toEqual(analysisStatusCollection);
      });
    });

    describe('compareAnalysisStatus', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareAnalysisStatus(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 19737 };
        const entity2 = null;

        const compareResult1 = service.compareAnalysisStatus(entity1, entity2);
        const compareResult2 = service.compareAnalysisStatus(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 19737 };
        const entity2 = { id: 16521 };

        const compareResult1 = service.compareAnalysisStatus(entity1, entity2);
        const compareResult2 = service.compareAnalysisStatus(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 19737 };
        const entity2 = { id: 19737 };

        const compareResult1 = service.compareAnalysisStatus(entity1, entity2);
        const compareResult2 = service.compareAnalysisStatus(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
