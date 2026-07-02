import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { IRunStatus, NewRunStatus } from '../run-status.model';

export type PartialUpdateRunStatus = Partial<IRunStatus> & Pick<IRunStatus, 'id'>;

@Injectable()
export class RunStatusesService {
  readonly runStatusesParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly runStatusesResource = httpResource<IRunStatus[]>(() => {
    const params = this.runStatusesParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of runStatus that have been fetched. It is updated when the runStatusesResource emits a new value.
   * In case of error while fetching the runStatuses, the signal is set to an empty array.
   */
  readonly runStatuses = computed(() => (this.runStatusesResource.hasValue() ? this.runStatusesResource.value() : []));
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/run-statuses');
}

@Injectable({ providedIn: 'root' })
export class RunStatusService extends RunStatusesService {
  protected readonly http = inject(HttpClient);

  create(runStatus: NewRunStatus): Observable<IRunStatus> {
    return this.http.post<IRunStatus>(this.resourceUrl, runStatus);
  }

  update(runStatus: IRunStatus): Observable<IRunStatus> {
    return this.http.put<IRunStatus>(`${this.resourceUrl}/${encodeURIComponent(this.getRunStatusIdentifier(runStatus))}`, runStatus);
  }

  partialUpdate(runStatus: PartialUpdateRunStatus): Observable<IRunStatus> {
    return this.http.patch<IRunStatus>(`${this.resourceUrl}/${encodeURIComponent(this.getRunStatusIdentifier(runStatus))}`, runStatus);
  }

  find(id: number): Observable<IRunStatus> {
    return this.http.get<IRunStatus>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  query(req?: any): Observable<HttpResponse<IRunStatus[]>> {
    const options = createRequestOption(req);
    return this.http.get<IRunStatus[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getRunStatusIdentifier(runStatus: Pick<IRunStatus, 'id'>): number {
    return runStatus.id;
  }

  compareRunStatus(o1: Pick<IRunStatus, 'id'> | null, o2: Pick<IRunStatus, 'id'> | null): boolean {
    return o1 && o2 ? this.getRunStatusIdentifier(o1) === this.getRunStatusIdentifier(o2) : o1 === o2;
  }

  addRunStatusToCollectionIfMissing<Type extends Pick<IRunStatus, 'id'>>(
    runStatusCollection: Type[],
    ...runStatusesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const runStatuses: Type[] = runStatusesToCheck.filter(isPresent);
    if (runStatuses.length > 0) {
      const runStatusCollectionIdentifiers = runStatusCollection.map(runStatusItem => this.getRunStatusIdentifier(runStatusItem));
      const runStatusesToAdd = runStatuses.filter(runStatusItem => {
        const runStatusIdentifier = this.getRunStatusIdentifier(runStatusItem);
        if (runStatusCollectionIdentifiers.includes(runStatusIdentifier)) {
          return false;
        }
        runStatusCollectionIdentifiers.push(runStatusIdentifier);
        return true;
      });
      return [...runStatusesToAdd, ...runStatusCollection];
    }
    return runStatusCollection;
  }
}
