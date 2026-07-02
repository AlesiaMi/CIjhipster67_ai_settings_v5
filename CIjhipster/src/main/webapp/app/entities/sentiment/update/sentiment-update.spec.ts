import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { TranslateModule } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { ISentiment } from '../sentiment.model';
import { SentimentService } from '../service/sentiment.service';

import { SentimentFormService } from './sentiment-form.service';
import { SentimentUpdate } from './sentiment-update';

describe('Sentiment Management Update Component', () => {
  let comp: SentimentUpdate;
  let fixture: ComponentFixture<SentimentUpdate>;
  let activatedRoute: ActivatedRoute;
  let sentimentFormService: SentimentFormService;
  let sentimentService: SentimentService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [TranslateModule.forRoot()],
      providers: [
        provideHttpClientTesting(),
        {
          provide: ActivatedRoute,
          useValue: {
            params: from([{}]),
          },
        },
      ],
    });

    fixture = TestBed.createComponent(SentimentUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    sentimentFormService = TestBed.inject(SentimentFormService);
    sentimentService = TestBed.inject(SentimentService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should update editForm', () => {
      const sentiment: ISentiment = { id: 26732 };

      activatedRoute.data = of({ sentiment });
      comp.ngOnInit();

      expect(comp.sentiment).toEqual(sentiment);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<ISentiment>();
      const sentiment = { id: 6428 };
      vitest.spyOn(sentimentFormService, 'getSentiment').mockReturnValue(sentiment);
      vitest.spyOn(sentimentService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ sentiment });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(sentiment);
      saveSubject.complete();

      // THEN
      expect(sentimentFormService.getSentiment).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(sentimentService.update).toHaveBeenCalledWith(expect.objectContaining(sentiment));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<ISentiment>();
      const sentiment = { id: 6428 };
      vitest.spyOn(sentimentFormService, 'getSentiment').mockReturnValue({ id: null });
      vitest.spyOn(sentimentService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ sentiment: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(sentiment);
      saveSubject.complete();

      // THEN
      expect(sentimentFormService.getSentiment).toHaveBeenCalled();
      expect(sentimentService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<ISentiment>();
      const sentiment = { id: 6428 };
      vitest.spyOn(sentimentService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ sentiment });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(sentimentService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });
});
