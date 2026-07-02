import { ISentiment, NewSentiment } from './sentiment.model';

export const sampleWithRequiredData: ISentiment = {
  id: 21885,
  code: 'chow',
  name: 'fruitful even mid',
};

export const sampleWithPartialData: ISentiment = {
  id: 29462,
  code: 'phooey',
  name: 'drat',
};

export const sampleWithFullData: ISentiment = {
  id: 31537,
  code: 'sun cap mechanically',
  name: 'pry anti',
};

export const sampleWithNewData: NewSentiment = {
  code: 'gracefully appertain',
  name: 'heartfelt though',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
