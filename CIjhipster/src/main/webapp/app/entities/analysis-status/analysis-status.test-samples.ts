import { IAnalysisStatus, NewAnalysisStatus } from './analysis-status.model';

export const sampleWithRequiredData: IAnalysisStatus = {
  id: 13,
  code: 'cease less',
  name: 'towards premeditation yahoo',
};

export const sampleWithPartialData: IAnalysisStatus = {
  id: 5712,
  code: 'until',
  name: 'progress disgorge',
};

export const sampleWithFullData: IAnalysisStatus = {
  id: 6156,
  code: 'electronics harmful',
  name: 'deficient among banish',
};

export const sampleWithNewData: NewAnalysisStatus = {
  code: 'enlist',
  name: 'wonderful',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
