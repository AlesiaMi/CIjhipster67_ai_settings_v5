import { IAiModel, NewAiModel } from './ai-model.model';

export const sampleWithRequiredData: IAiModel = {
  id: 16056,
  provider: 'till',
  modelName: 'pitiful engage along',
  isActive: true,
};

export const sampleWithPartialData: IAiModel = {
  id: 13405,
  provider: 'excepting thump',
  modelName: 'which',
  isActive: false,
};

export const sampleWithFullData: IAiModel = {
  id: 24979,
  provider: 'mythology like',
  modelName: 'brr descriptive',
  isActive: false,
};

export const sampleWithNewData: NewAiModel = {
  provider: 'than',
  modelName: 'yowza',
  isActive: true,
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
