export interface IAnalysisStatus {
  id: number;
  code?: string | null;
  name?: string | null;
}

export type NewAnalysisStatus = Omit<IAnalysisStatus, 'id'> & { id: null };
