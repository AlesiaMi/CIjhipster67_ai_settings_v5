export interface IRunStatus {
  id: number;
  code?: string | null;
  name?: string | null;
}

export type NewRunStatus = Omit<IRunStatus, 'id'> & { id: null };
