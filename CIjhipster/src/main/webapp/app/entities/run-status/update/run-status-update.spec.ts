import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { TranslateModule } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { IRunStatus } from '../run-status.model';
import { RunStatusService } from '../service/run-status.service';

import { RunStatusFormService } from './run-status-form.service';
import { RunStatusUpdate } from './run-status-update';

describe('RunStatus Management Update Component', () => {
  let comp: RunStatusUpdate;
  let fixture: ComponentFixture<RunStatusUpdate>;
  let activatedRoute: ActivatedRoute;
  let runStatusFormService: RunStatusFormService;
  let runStatusService: RunStatusService;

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

    fixture = TestBed.createComponent(RunStatusUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    runStatusFormService = TestBed.inject(RunStatusFormService);
    runStatusService = TestBed.inject(RunStatusService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should update editForm', () => {
      const runStatus: IRunStatus = { id: 10676 };

      activatedRoute.data = of({ runStatus });
      comp.ngOnInit();

      expect(comp.runStatus).toEqual(runStatus);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IRunStatus>();
      const runStatus = { id: 17092 };
      vitest.spyOn(runStatusFormService, 'getRunStatus').mockReturnValue(runStatus);
      vitest.spyOn(runStatusService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ runStatus });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(runStatus);
      saveSubject.complete();

      // THEN
      expect(runStatusFormService.getRunStatus).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(runStatusService.update).toHaveBeenCalledWith(expect.objectContaining(runStatus));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IRunStatus>();
      const runStatus = { id: 17092 };
      vitest.spyOn(runStatusFormService, 'getRunStatus').mockReturnValue({ id: null });
      vitest.spyOn(runStatusService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ runStatus: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(runStatus);
      saveSubject.complete();

      // THEN
      expect(runStatusFormService.getRunStatus).toHaveBeenCalled();
      expect(runStatusService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IRunStatus>();
      const runStatus = { id: 17092 };
      vitest.spyOn(runStatusService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ runStatus });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(runStatusService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });
});
