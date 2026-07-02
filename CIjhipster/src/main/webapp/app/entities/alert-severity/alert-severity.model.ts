export interface IAlertSeverity {
  id: number;
  code?: string | null;
  name?: string | null;
}

export type NewAlertSeverity = Omit<IAlertSeverity, 'id'> & { id: null };
