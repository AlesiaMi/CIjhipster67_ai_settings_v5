import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { IAlertSeverity, NewAlertSeverity } from '../alert-severity.model';

export type PartialUpdateAlertSeverity = Partial<IAlertSeverity> & Pick<IAlertSeverity, 'id'>;

@Injectable()
export class AlertSeveritiesService {
  readonly alertSeveritiesParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly alertSeveritiesResource = httpResource<IAlertSeverity[]>(() => {
    const params = this.alertSeveritiesParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of alertSeverity that have been fetched. It is updated when the alertSeveritiesResource emits a new value.
   * In case of error while fetching the alertSeverities, the signal is set to an empty array.
   */
  readonly alertSeverities = computed(() => (this.alertSeveritiesResource.hasValue() ? this.alertSeveritiesResource.value() : []));
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/alert-severities');
}

@Injectable({ providedIn: 'root' })
export class AlertSeverityService extends AlertSeveritiesService {
  protected readonly http = inject(HttpClient);

  create(alertSeverity: NewAlertSeverity): Observable<IAlertSeverity> {
    return this.http.post<IAlertSeverity>(this.resourceUrl, alertSeverity);
  }

  update(alertSeverity: IAlertSeverity): Observable<IAlertSeverity> {
    return this.http.put<IAlertSeverity>(
      `${this.resourceUrl}/${encodeURIComponent(this.getAlertSeverityIdentifier(alertSeverity))}`,
      alertSeverity,
    );
  }

  partialUpdate(alertSeverity: PartialUpdateAlertSeverity): Observable<IAlertSeverity> {
    return this.http.patch<IAlertSeverity>(
      `${this.resourceUrl}/${encodeURIComponent(this.getAlertSeverityIdentifier(alertSeverity))}`,
      alertSeverity,
    );
  }

  find(id: number): Observable<IAlertSeverity> {
    return this.http.get<IAlertSeverity>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  query(req?: any): Observable<HttpResponse<IAlertSeverity[]>> {
    const options = createRequestOption(req);
    return this.http.get<IAlertSeverity[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getAlertSeverityIdentifier(alertSeverity: Pick<IAlertSeverity, 'id'>): number {
    return alertSeverity.id;
  }

  compareAlertSeverity(o1: Pick<IAlertSeverity, 'id'> | null, o2: Pick<IAlertSeverity, 'id'> | null): boolean {
    return o1 && o2 ? this.getAlertSeverityIdentifier(o1) === this.getAlertSeverityIdentifier(o2) : o1 === o2;
  }

  addAlertSeverityToCollectionIfMissing<Type extends Pick<IAlertSeverity, 'id'>>(
    alertSeverityCollection: Type[],
    ...alertSeveritiesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const alertSeverities: Type[] = alertSeveritiesToCheck.filter(isPresent);
    if (alertSeverities.length > 0) {
      const alertSeverityCollectionIdentifiers = alertSeverityCollection.map(alertSeverityItem =>
        this.getAlertSeverityIdentifier(alertSeverityItem),
      );
      const alertSeveritiesToAdd = alertSeverities.filter(alertSeverityItem => {
        const alertSeverityIdentifier = this.getAlertSeverityIdentifier(alertSeverityItem);
        if (alertSeverityCollectionIdentifiers.includes(alertSeverityIdentifier)) {
          return false;
        }
        alertSeverityCollectionIdentifiers.push(alertSeverityIdentifier);
        return true;
      });
      return [...alertSeveritiesToAdd, ...alertSeverityCollection];
    }
    return alertSeverityCollection;
  }
}
