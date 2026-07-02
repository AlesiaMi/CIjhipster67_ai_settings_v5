export interface IAlertStatus {
  id: number;
  code?: string | null;
  name?: string | null;
}

export type NewAlertStatus = Omit<IAlertStatus, 'id'> & { id: null };
