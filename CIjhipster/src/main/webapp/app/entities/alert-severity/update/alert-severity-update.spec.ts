import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { TranslateModule } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { IAlertSeverity } from '../alert-severity.model';
import { AlertSeverityService } from '../service/alert-severity.service';

import { AlertSeverityFormService } from './alert-severity-form.service';
import { AlertSeverityUpdate } from './alert-severity-update';

describe('AlertSeverity Management Update Component', () => {
  let comp: AlertSeverityUpdate;
  let fixture: ComponentFixture<AlertSeverityUpdate>;
  let activatedRoute: ActivatedRoute;
  let alertSeverityFormService: AlertSeverityFormService;
  let alertSeverityService: AlertSeverityService;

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

    fixture = TestBed.createComponent(AlertSeverityUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    alertSeverityFormService = TestBed.inject(AlertSeverityFormService);
    alertSeverityService = TestBed.inject(AlertSeverityService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should update editForm', () => {
      const alertSeverity: IAlertSeverity = { id: 18308 };

      activatedRoute.data = of({ alertSeverity });
      comp.ngOnInit();

      expect(comp.alertSeverity).toEqual(alertSeverity);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IAlertSeverity>();
      const alertSeverity = { id: 9809 };
      vitest.spyOn(alertSeverityFormService, 'getAlertSeverity').mockReturnValue(alertSeverity);
      vitest.spyOn(alertSeverityService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ alertSeverity });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(alertSeverity);
      saveSubject.complete();

      // THEN
      expect(alertSeverityFormService.getAlertSeverity).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(alertSeverityService.update).toHaveBeenCalledWith(expect.objectContaining(alertSeverity));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IAlertSeverity>();
      const alertSeverity = { id: 9809 };
      vitest.spyOn(alertSeverityFormService, 'getAlertSeverity').mockReturnValue({ id: null });
      vitest.spyOn(alertSeverityService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ alertSeverity: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(alertSeverity);
      saveSubject.complete();

      // THEN
      expect(alertSeverityFormService.getAlertSeverity).toHaveBeenCalled();
      expect(alertSeverityService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IAlertSeverity>();
      const alertSeverity = { id: 9809 };
      vitest.spyOn(alertSeverityService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ alertSeverity });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(alertSeverityService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });
});
