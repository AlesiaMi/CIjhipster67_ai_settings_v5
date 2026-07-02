import { IRunStatus, NewRunStatus } from './run-status.model';

export const sampleWithRequiredData: IRunStatus = {
  id: 6388,
  code: 'clearly huzzah phooey',
  name: 'fatally',
};

export const sampleWithPartialData: IRunStatus = {
  id: 18681,
  code: 'swiftly around',
  name: 'lieu',
};

export const sampleWithFullData: IRunStatus = {
  id: 41,
  code: 'yum offensively gee',
  name: 'stealthily final',
};

export const sampleWithNewData: NewRunStatus = {
  code: 'charlatan',
  name: 'sans appertain appertain',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
