import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { TranslateModule } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { IAnalysisStatus } from '../analysis-status.model';
import { AnalysisStatusService } from '../service/analysis-status.service';

import { AnalysisStatusFormService } from './analysis-status-form.service';
import { AnalysisStatusUpdate } from './analysis-status-update';

describe('AnalysisStatus Management Update Component', () => {
  let comp: AnalysisStatusUpdate;
  let fixture: ComponentFixture<AnalysisStatusUpdate>;
  let activatedRoute: ActivatedRoute;
  let analysisStatusFormService: AnalysisStatusFormService;
  let analysisStatusService: AnalysisStatusService;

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

    fixture = TestBed.createComponent(AnalysisStatusUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    analysisStatusFormService = TestBed.inject(AnalysisStatusFormService);
    analysisStatusService = TestBed.inject(AnalysisStatusService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should update editForm', () => {
      const analysisStatus: IAnalysisStatus = { id: 16521 };

      activatedRoute.data = of({ analysisStatus });
      comp.ngOnInit();

      expect(comp.analysisStatus).toEqual(analysisStatus);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IAnalysisStatus>();
      const analysisStatus = { id: 19737 };
      vitest.spyOn(analysisStatusFormService, 'getAnalysisStatus').mockReturnValue(analysisStatus);
      vitest.spyOn(analysisStatusService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ analysisStatus });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(analysisStatus);
      saveSubject.complete();

      // THEN
      expect(analysisStatusFormService.getAnalysisStatus).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(analysisStatusService.update).toHaveBeenCalledWith(expect.objectContaining(analysisStatus));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IAnalysisStatus>();
      const analysisStatus = { id: 19737 };
      vitest.spyOn(analysisStatusFormService, 'getAnalysisStatus').mockReturnValue({ id: null });
      vitest.spyOn(analysisStatusService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ analysisStatus: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(analysisStatus);
      saveSubject.complete();

      // THEN
      expect(analysisStatusFormService.getAnalysisStatus).toHaveBeenCalled();
      expect(analysisStatusService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IAnalysisStatus>();
      const analysisStatus = { id: 19737 };
      vitest.spyOn(analysisStatusService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ analysisStatus });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(analysisStatusService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });
});
