export interface IDataSourceType {
  id: number;
  code?: string | null;
  name?: string | null;
}

export type NewDataSourceType = Omit<IDataSourceType, 'id'> & { id: null };
