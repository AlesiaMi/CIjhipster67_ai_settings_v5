import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { IAiModel } from '../ai-model.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../ai-model.test-samples';

import { AiModelService } from './ai-model.service';

const requireRestSample: IAiModel = {
  ...sampleWithRequiredData,
};

describe('AiModel Service', () => {
  let service: AiModelService;
  let httpMock: HttpTestingController;
  let expectedResult: IAiModel | IAiModel[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(AiModelService);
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

    it('should create a AiModel', () => {
      const aiModel = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(aiModel).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a AiModel', () => {
      const aiModel = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(aiModel).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a AiModel', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of AiModel', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a AiModel', () => {
      service.delete(123).subscribe();

      const requests = httpMock.match({ method: 'DELETE' });
      expect(requests.length).toBe(1);
    });

    describe('addAiModelToCollectionIfMissing', () => {
      it('should add a AiModel to an empty array', () => {
        const aiModel: IAiModel = sampleWithRequiredData;
        expectedResult = service.addAiModelToCollectionIfMissing([], aiModel);
        expect(expectedResult).toEqual([aiModel]);
      });

      it('should not add a AiModel to an array that contains it', () => {
        const aiModel: IAiModel = sampleWithRequiredData;
        const aiModelCollection: IAiModel[] = [
          {
            ...aiModel,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addAiModelToCollectionIfMissing(aiModelCollection, aiModel);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a AiModel to an array that doesn't contain it", () => {
        const aiModel: IAiModel = sampleWithRequiredData;
        const aiModelCollection: IAiModel[] = [sampleWithPartialData];
        expectedResult = service.addAiModelToCollectionIfMissing(aiModelCollection, aiModel);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(aiModel);
      });

      it('should add only unique AiModel to an array', () => {
        const aiModelArray: IAiModel[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const aiModelCollection: IAiModel[] = [sampleWithRequiredData];
        expectedResult = service.addAiModelToCollectionIfMissing(aiModelCollection, ...aiModelArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const aiModel: IAiModel = sampleWithRequiredData;
        const aiModel2: IAiModel = sampleWithPartialData;
        expectedResult = service.addAiModelToCollectionIfMissing([], aiModel, aiModel2);
        expect(expectedResult).toEqual([aiModel, aiModel2]);
      });

      it('should accept null and undefined values', () => {
        const aiModel: IAiModel = sampleWithRequiredData;
        expectedResult = service.addAiModelToCollectionIfMissing([], null, aiModel, undefined);
        expect(expectedResult).toEqual([aiModel]);
      });

      it('should return initial array if no AiModel is added', () => {
        const aiModelCollection: IAiModel[] = [sampleWithRequiredData];
        expectedResult = service.addAiModelToCollectionIfMissing(aiModelCollection, undefined, null);
        expect(expectedResult).toEqual(aiModelCollection);
      });
    });

    describe('compareAiModel', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareAiModel(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 16189 };
        const entity2 = null;

        const compareResult1 = service.compareAiModel(entity1, entity2);
        const compareResult2 = service.compareAiModel(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 16189 };
        const entity2 = { id: 13679 };

        const compareResult1 = service.compareAiModel(entity1, entity2);
        const compareResult2 = service.compareAiModel(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 16189 };
        const entity2 = { id: 16189 };

        const compareResult1 = service.compareAiModel(entity1, entity2);
        const compareResult2 = service.compareAiModel(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
