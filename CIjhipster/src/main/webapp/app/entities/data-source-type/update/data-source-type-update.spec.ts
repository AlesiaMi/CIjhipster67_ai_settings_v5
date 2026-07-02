import { beforeEach, describe, expect, it, vitest } from 'vitest';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';

import { TranslateModule } from '@ngx-translate/core';
import { Subject, from, of } from 'rxjs';

import { IDataSourceType } from '../data-source-type.model';
import { DataSourceTypeService } from '../service/data-source-type.service';

import { DataSourceTypeFormService } from './data-source-type-form.service';
import { DataSourceTypeUpdate } from './data-source-type-update';

describe('DataSourceType Management Update Component', () => {
  let comp: DataSourceTypeUpdate;
  let fixture: ComponentFixture<DataSourceTypeUpdate>;
  let activatedRoute: ActivatedRoute;
  let dataSourceTypeFormService: DataSourceTypeFormService;
  let dataSourceTypeService: DataSourceTypeService;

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

    fixture = TestBed.createComponent(DataSourceTypeUpdate);
    activatedRoute = TestBed.inject(ActivatedRoute);
    dataSourceTypeFormService = TestBed.inject(DataSourceTypeFormService);
    dataSourceTypeService = TestBed.inject(DataSourceTypeService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('should update editForm', () => {
      const dataSourceType: IDataSourceType = { id: 18319 };

      activatedRoute.data = of({ dataSourceType });
      comp.ngOnInit();

      expect(comp.dataSourceType).toEqual(dataSourceType);
    });
  });

  describe('save', () => {
    it('should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<IDataSourceType>();
      const dataSourceType = { id: 18906 };
      vitest.spyOn(dataSourceTypeFormService, 'getDataSourceType').mockReturnValue(dataSourceType);
      vitest.spyOn(dataSourceTypeService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ dataSourceType });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(dataSourceType);
      saveSubject.complete();

      // THEN
      expect(dataSourceTypeFormService.getDataSourceType).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(dataSourceTypeService.update).toHaveBeenCalledWith(expect.objectContaining(dataSourceType));
      expect(comp.isSaving()).toEqual(false);
    });

    it('should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<IDataSourceType>();
      const dataSourceType = { id: 18906 };
      vitest.spyOn(dataSourceTypeFormService, 'getDataSourceType').mockReturnValue({ id: null });
      vitest.spyOn(dataSourceTypeService, 'create').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ dataSourceType: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.next(dataSourceType);
      saveSubject.complete();

      // THEN
      expect(dataSourceTypeFormService.getDataSourceType).toHaveBeenCalled();
      expect(dataSourceTypeService.create).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<IDataSourceType>();
      const dataSourceType = { id: 18906 };
      vitest.spyOn(dataSourceTypeService, 'update').mockReturnValue(saveSubject);
      vitest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ dataSourceType });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving()).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(dataSourceTypeService.update).toHaveBeenCalled();
      expect(comp.isSaving()).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });
});
