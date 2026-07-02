import { IDataSourceType, NewDataSourceType } from './data-source-type.model';

export const sampleWithRequiredData: IDataSourceType = {
  id: 1849,
  code: 'blind whereas unimpressively',
  name: 'unlike object',
};

export const sampleWithPartialData: IDataSourceType = {
  id: 18091,
  code: 'ostrich',
  name: 'brightly',
};

export const sampleWithFullData: IDataSourceType = {
  id: 30175,
  code: 'unfortunately aside',
  name: 'long-term',
};

export const sampleWithNewData: NewDataSourceType = {
  code: 'language hm bleach',
  name: 'hopelessly log',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
