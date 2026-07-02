import { IAlertSeverity, NewAlertSeverity } from './alert-severity.model';

export const sampleWithRequiredData: IAlertSeverity = {
  id: 7271,
  code: 'easy upside-down dandelion',
  name: 'midst pro',
};

export const sampleWithPartialData: IAlertSeverity = {
  id: 1554,
  code: 'anticodon dispense whoever',
  name: 'retrospectivity',
};

export const sampleWithFullData: IAlertSeverity = {
  id: 10866,
  code: 'agile vary',
  name: 'though pish',
};

export const sampleWithNewData: NewAlertSeverity = {
  code: 'mozzarella',
  name: 'whenever',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
