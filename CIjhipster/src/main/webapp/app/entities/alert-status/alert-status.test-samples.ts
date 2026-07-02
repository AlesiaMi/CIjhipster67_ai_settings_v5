import { IAlertStatus, NewAlertStatus } from './alert-status.model';

export const sampleWithRequiredData: IAlertStatus = {
  id: 17772,
  code: 'toward necessary because',
  name: 'magnetize faithfully supposing',
};

export const sampleWithPartialData: IAlertStatus = {
  id: 2322,
  code: 'hopelessly',
  name: 'although without',
};

export const sampleWithFullData: IAlertStatus = {
  id: 8259,
  code: 'aha correctly',
  name: 'likewise awkwardly thigh',
};

export const sampleWithNewData: NewAlertStatus = {
  code: 'like likewise',
  name: 'oh',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
