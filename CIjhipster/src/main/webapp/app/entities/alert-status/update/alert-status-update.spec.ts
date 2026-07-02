import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { TranslateModule } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { IAlertStatus } from '../alert-status.model';
import { AlertStatusService } from '../service/alert-status.service';

import { AlertStatusFormService } from './alert-status-form.service';
import { AlertStatusUpdate } from './alert-status-update';

describe('AlertStatus Management Update Component', () => {
  let comp: AlertStatusUpdate;
  let fixture: ComponentFixture<AlertStatusUpdate>;
  let activatedRoute: ActivatedRoute;
  let alertStatusFormService: AlertStatusFormService;
  let alertStatusService: AlertStatusService;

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

    fixture = TestBed.createComponent(AlertStatusUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    alertStatusFormService = TestBed.inject(AlertStatusFormService);
    alertStatusService = TestBed.inject(AlertStatusService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should update editForm', () => {
      const alertStatus: IAlertStatus = { id: 24094 };

      activatedRoute.data = of({ alertStatus });
      comp.ngOnInit();

      expect(comp.alertStatus).toEqual(alertStatus);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IAlertStatus>();
      const alertStatus = { id: 32135 };
      vitest.spyOn(alertStatusFormService, 'getAlertStatus').mockReturnValue(alertStatus);
      vitest.spyOn(alertStatusService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ alertStatus });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(alertStatus);
      saveSubject.complete();

      // THEN
      expect(alertStatusFormService.getAlertStatus).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(alertStatusService.update).toHaveBeenCalledWith(expect.objectContaining(alertStatus));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IAlertStatus>();
      const alertStatus = { id: 32135 };
      vitest.spyOn(alertStatusFormService, 'getAlertStatus').mockReturnValue({ id: null });
      vitest.spyOn(alertStatusService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ alertStatus: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(alertStatus);
      saveSubject.complete();

      // THEN
      expect(alertStatusFormService.getAlertStatus).toHaveBeenCalled();
      expect(alertStatusService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IAlertStatus>();
      const alertStatus = { id: 32135 };
      vitest.spyOn(alertStatusService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ alertStatus });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(alertStatusService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });
});
