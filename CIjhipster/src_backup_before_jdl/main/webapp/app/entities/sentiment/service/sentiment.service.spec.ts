import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';

import { ISentiment } from '../sentiment.model';
import { sampleWithFullData, sampleWithNewData, sampleWithPartialData, sampleWithRequiredData } from '../sentiment.test-samples';

import { SentimentService } from './sentiment.service';

const requireRestSample: ISentiment = {
  ...sampleWithRequiredData,
};

describe('Sentiment Service', () => {
  let service: SentimentService;
  let httpMock: HttpTestingController;
  let expectedResult: ISentiment | ISentiment[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClientTesting()],
    });
    expectedResult = null;
    service = TestBed.inject(SentimentService);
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

    it('should create a Sentiment', () => {
      const sentiment = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(sentiment).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a Sentiment', () => {
      const sentiment = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(sentiment).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a Sentiment', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of Sentiment', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a Sentiment', () => {
      service.delete(123).subscribe();

      const requests = httpMock.match({ method: 'DELETE' });
      expect(requests.length).toBe(1);
    });

    describe('addSentimentToCollectionIfMissing', () => {
      it('should add a Sentiment to an empty array', () => {
        const sentiment: ISentiment = sampleWithRequiredData;
        expectedResult = service.addSentimentToCollectionIfMissing([], sentiment);
        expect(expectedResult).toEqual([sentiment]);
      });

      it('should not add a Sentiment to an array that contains it', () => {
        const sentiment: ISentiment = sampleWithRequiredData;
        const sentimentCollection: ISentiment[] = [
          {
            ...sentiment,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addSentimentToCollectionIfMissing(sentimentCollection, sentiment);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a Sentiment to an array that doesn't contain it", () => {
        const sentiment: ISentiment = sampleWithRequiredData;
        const sentimentCollection: ISentiment[] = [sampleWithPartialData];
        expectedResult = service.addSentimentToCollectionIfMissing(sentimentCollection, sentiment);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(sentiment);
      });

      it('should add only unique Sentiment to an array', () => {
        const sentimentArray: ISentiment[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const sentimentCollection: ISentiment[] = [sampleWithRequiredData];
        expectedResult = service.addSentimentToCollectionIfMissing(sentimentCollection, ...sentimentArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const sentiment: ISentiment = sampleWithRequiredData;
        const sentiment2: ISentiment = sampleWithPartialData;
        expectedResult = service.addSentimentToCollectionIfMissing([], sentiment, sentiment2);
        expect(expectedResult).toEqual([sentiment, sentiment2]);
      });

      it('should accept null and undefined values', () => {
        const sentiment: ISentiment = sampleWithRequiredData;
        expectedResult = service.addSentimentToCollectionIfMissing([], null, sentiment, undefined);
        expect(expectedResult).toEqual([sentiment]);
      });

      it('should return initial array if no Sentiment is added', () => {
        const sentimentCollection: ISentiment[] = [sampleWithRequiredData];
        expectedResult = service.addSentimentToCollectionIfMissing(sentimentCollection, undefined, null);
        expect(expectedResult).toEqual(sentimentCollection);
      });
    });

    describe('compareSentiment', () => {
      it('should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareSentiment(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('should return false if one entity is null', () => {
        const entity1 = { id: 6428 };
        const entity2 = null;

        const compareResult1 = service.compareSentiment(entity1, entity2);
        const compareResult2 = service.compareSentiment(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey differs', () => {
        const entity1 = { id: 6428 };
        const entity2 = { id: 26732 };

        const compareResult1 = service.compareSentiment(entity1, entity2);
        const compareResult2 = service.compareSentiment(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('should return false if primaryKey matches', () => {
        const entity1 = { id: 6428 };
        const entity2 = { id: 6428 };

        const compareResult1 = service.compareSentiment(entity1, entity2);
        const compareResult2 = service.compareSentiment(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
