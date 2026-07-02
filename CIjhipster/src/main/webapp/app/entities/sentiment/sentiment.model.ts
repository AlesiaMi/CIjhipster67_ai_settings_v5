export interface ISentiment {
  id: number;
  code?: string | null;
  name?: string | null;
}

export type NewSentiment = Omit<ISentiment, 'id'> & { id: null };
