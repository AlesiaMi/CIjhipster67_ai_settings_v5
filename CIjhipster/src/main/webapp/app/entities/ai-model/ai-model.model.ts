export interface IAiModel {
  id: number;
  provider?: string | null;
  modelName?: string | null;
  isActive?: boolean | null;
  apiKey?: string | null;
  baseUrl?: string | null;
}

export type NewAiModel = Omit<IAiModel, 'id'> & { id: null };
