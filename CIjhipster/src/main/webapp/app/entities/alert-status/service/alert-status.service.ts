import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { IAlertStatus, NewAlertStatus } from '../alert-status.model';

export type PartialUpdateAlertStatus = Partial<IAlertStatus> & Pick<IAlertStatus, 'id'>;

@Injectable()
export class AlertStatusesService {
  readonly alertStatusesParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly alertStatusesResource = httpResource<IAlertStatus[]>(() => {
    const params = this.alertStatusesParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of alertStatus that have been fetched. It is updated when the alertStatusesResource emits a new value.
   * In case of error while fetching the alertStatuses, the signal is set to an empty array.
   */
  readonly alertStatuses = computed(() => (this.alertStatusesResource.hasValue() ? this.alertStatusesResource.value() : []));
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/alert-statuses');
}

@Injectable({ providedIn: 'root' })
export class AlertStatusService extends AlertStatusesService {
  protected readonly http = inject(HttpClient);

  create(alertStatus: NewAlertStatus): Observable<IAlertStatus> {
    return this.http.post<IAlertStatus>(this.resourceUrl, alertStatus);
  }

  update(alertStatus: IAlertStatus): Observable<IAlertStatus> {
    return this.http.put<IAlertStatus>(
      `${this.resourceUrl}/${encodeURIComponent(this.getAlertStatusIdentifier(alertStatus))}`,
      alertStatus,
    );
  }

  partialUpdate(alertStatus: PartialUpdateAlertStatus): Observable<IAlertStatus> {
    return this.http.patch<IAlertStatus>(
      `${this.resourceUrl}/${encodeURIComponent(this.getAlertStatusIdentifier(alertStatus))}`,
      alertStatus,
    );
  }

  find(id: number): Observable<IAlertStatus> {
    return this.http.get<IAlertStatus>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  query(req?: any): Observable<HttpResponse<IAlertStatus[]>> {
    const options = createRequestOption(req);
    return this.http.get<IAlertStatus[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getAlertStatusIdentifier(alertStatus: Pick<IAlertStatus, 'id'>): number {
    return alertStatus.id;
  }

  compareAlertStatus(o1: Pick<IAlertStatus, 'id'> | null, o2: Pick<IAlertStatus, 'id'> | null): boolean {
    return o1 && o2 ? this.getAlertStatusIdentifier(o1) === this.getAlertStatusIdentifier(o2) : o1 === o2;
  }

  addAlertStatusToCollectionIfMissing<Type extends Pick<IAlertStatus, 'id'>>(
    alertStatusCollection: Type[],
    ...alertStatusesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const alertStatuses: Type[] = alertStatusesToCheck.filter(isPresent);
    if (alertStatuses.length > 0) {
      const alertStatusCollectionIdentifiers = alertStatusCollection.map(alertStatusItem => this.getAlertStatusIdentifier(alertStatusItem));
      const alertStatusesToAdd = alertStatuses.filter(alertStatusItem => {
        const alertStatusIdentifier = this.getAlertStatusIdentifier(alertStatusItem);
        if (alertStatusCollectionIdentifiers.includes(alertStatusIdentifier)) {
          return false;
        }
        alertStatusCollectionIdentifiers.push(alertStatusIdentifier);
        return true;
      });
      return [...alertStatusesToAdd, ...alertStatusCollection];
    }
    return alertStatusCollection;
  }
}
