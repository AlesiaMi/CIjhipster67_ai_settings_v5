import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { TranslateModule } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { IAiModel } from '../ai-model.model';
import { AiModelService } from '../service/ai-model.service';

import { AiModelFormService } from './ai-model-form.service';
import { AiModelUpdate } from './ai-model-update';

describe('AiModel Management Update Component', () => {
  let comp: AiModelUpdate;
  let fixture: ComponentFixture<AiModelUpdate>;
  let activatedRoute: ActivatedRoute;
  let aiModelFormService: AiModelFormService;
  let aiModelService: AiModelService;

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

    fixture = TestBed.createComponent(AiModelUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    aiModelFormService = TestBed.inject(AiModelFormService);
    aiModelService = TestBed.inject(AiModelService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should update editForm', () => {
      const aiModel: IAiModel = { id: 13679 };

      activatedRoute.data = of({ aiModel });
      comp.ngOnInit();

      expect(comp.aiModel).toEqual(aiModel);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IAiModel>();
      const aiModel = { id: 16189 };
      vitest.spyOn(aiModelFormService, 'getAiModel').mockReturnValue(aiModel);
      vitest.spyOn(aiModelService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ aiModel });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(aiModel);
      saveSubject.complete();

      // THEN
      expect(aiModelFormService.getAiModel).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(aiModelService.update).toHaveBeenCalledWith(expect.objectContaining(aiModel));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IAiModel>();
      const aiModel = { id: 16189 };
      vitest.spyOn(aiModelFormService, 'getAiModel').mockReturnValue({ id: null });
      vitest.spyOn(aiModelService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ aiModel: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(aiModel);
      saveSubject.complete();

      // THEN
      expect(aiModelFormService.getAiModel).toHaveBeenCalled();
      expect(aiModelService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IAiModel>();
      const aiModel = { id: 16189 };
      vitest.spyOn(aiModelService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ aiModel });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(aiModelService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });
});
