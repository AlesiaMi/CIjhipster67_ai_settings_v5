import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { IAnalysisStatus, NewAnalysisStatus } from '../analysis-status.model';

export type PartialUpdateAnalysisStatus = Partial<IAnalysisStatus> & Pick<IAnalysisStatus, 'id'>;

@Injectable()
export class AnalysisStatusesService {
  readonly analysisStatusesParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly analysisStatusesResource = httpResource<IAnalysisStatus[]>(() => {
    const params = this.analysisStatusesParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of analysisStatus that have been fetched. It is updated when the analysisStatusesResource emits a new value.
   * In case of error while fetching the analysisStatuses, the signal is set to an empty array.
   */
  readonly analysisStatuses = computed(() => (this.analysisStatusesResource.hasValue() ? this.analysisStatusesResource.value() : []));
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/analysis-statuses');
}

@Injectable({ providedIn: 'root' })
export class AnalysisStatusService extends AnalysisStatusesService {
  protected readonly http = inject(HttpClient);

  create(analysisStatus: NewAnalysisStatus): Observable<IAnalysisStatus> {
    return this.http.post<IAnalysisStatus>(this.resourceUrl, analysisStatus);
  }

  update(analysisStatus: IAnalysisStatus): Observable<IAnalysisStatus> {
    return this.http.put<IAnalysisStatus>(
      `${this.resourceUrl}/${encodeURIComponent(this.getAnalysisStatusIdentifier(analysisStatus))}`,
      analysisStatus,
    );
  }

  partialUpdate(analysisStatus: PartialUpdateAnalysisStatus): Observable<IAnalysisStatus> {
    return this.http.patch<IAnalysisStatus>(
      `${this.resourceUrl}/${encodeURIComponent(this.getAnalysisStatusIdentifier(analysisStatus))}`,
      analysisStatus,
    );
  }

  find(id: number): Observable<IAnalysisStatus> {
    return this.http.get<IAnalysisStatus>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  query(req?: any): Observable<HttpResponse<IAnalysisStatus[]>> {
    const options = createRequestOption(req);
    return this.http.get<IAnalysisStatus[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getAnalysisStatusIdentifier(analysisStatus: Pick<IAnalysisStatus, 'id'>): number {
    return analysisStatus.id;
  }

  compareAnalysisStatus(o1: Pick<IAnalysisStatus, 'id'> | null, o2: Pick<IAnalysisStatus, 'id'> | null): boolean {
    return o1 && o2 ? this.getAnalysisStatusIdentifier(o1) === this.getAnalysisStatusIdentifier(o2) : o1 === o2;
  }

  addAnalysisStatusToCollectionIfMissing<Type extends Pick<IAnalysisStatus, 'id'>>(
    analysisStatusCollection: Type[],
    ...analysisStatusesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const analysisStatuses: Type[] = analysisStatusesToCheck.filter(isPresent);
    if (analysisStatuses.length > 0) {
      const analysisStatusCollectionIdentifiers = analysisStatusCollection.map(analysisStatusItem =>
        this.getAnalysisStatusIdentifier(analysisStatusItem),
      );
      const analysisStatusesToAdd = analysisStatuses.filter(analysisStatusItem => {
        const analysisStatusIdentifier = this.getAnalysisStatusIdentifier(analysisStatusItem);
        if (analysisStatusCollectionIdentifiers.includes(analysisStatusIdentifier)) {
          return false;
        }
        analysisStatusCollectionIdentifiers.push(analysisStatusIdentifier);
        return true;
      });
      return [...analysisStatusesToAdd, ...analysisStatusCollection];
    }
    return analysisStatusCollection;
  }
}
