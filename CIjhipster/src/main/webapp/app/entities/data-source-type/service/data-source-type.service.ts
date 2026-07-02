import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { IDataSourceType, NewDataSourceType } from '../data-source-type.model';

export type PartialUpdateDataSourceType = Partial<IDataSourceType> & Pick<IDataSourceType, 'id'>;

@Injectable()
export class DataSourceTypesService {
  readonly dataSourceTypesParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly dataSourceTypesResource = httpResource<IDataSourceType[]>(() => {
    const params = this.dataSourceTypesParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of dataSourceType that have been fetched. It is updated when the dataSourceTypesResource emits a new value.
   * In case of error while fetching the dataSourceTypes, the signal is set to an empty array.
   */
  readonly dataSourceTypes = computed(() => (this.dataSourceTypesResource.hasValue() ? this.dataSourceTypesResource.value() : []));
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/data-source-types');
}

@Injectable({ providedIn: 'root' })
export class DataSourceTypeService extends DataSourceTypesService {
  protected readonly http = inject(HttpClient);

  create(dataSourceType: NewDataSourceType): Observable<IDataSourceType> {
    return this.http.post<IDataSourceType>(this.resourceUrl, dataSourceType);
  }

  update(dataSourceType: IDataSourceType): Observable<IDataSourceType> {
    return this.http.put<IDataSourceType>(
      `${this.resourceUrl}/${encodeURIComponent(this.getDataSourceTypeIdentifier(dataSourceType))}`,
      dataSourceType,
    );
  }

  partialUpdate(dataSourceType: PartialUpdateDataSourceType): Observable<IDataSourceType> {
    return this.http.patch<IDataSourceType>(
      `${this.resourceUrl}/${encodeURIComponent(this.getDataSourceTypeIdentifier(dataSourceType))}`,
      dataSourceType,
    );
  }

  find(id: number): Observable<IDataSourceType> {
    return this.http.get<IDataSourceType>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  query(req?: any): Observable<HttpResponse<IDataSourceType[]>> {
    const options = createRequestOption(req);
    return this.http.get<IDataSourceType[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getDataSourceTypeIdentifier(dataSourceType: Pick<IDataSourceType, 'id'>): number {
    return dataSourceType.id;
  }

  compareDataSourceType(o1: Pick<IDataSourceType, 'id'> | null, o2: Pick<IDataSourceType, 'id'> | null): boolean {
    return o1 && o2 ? this.getDataSourceTypeIdentifier(o1) === this.getDataSourceTypeIdentifier(o2) : o1 === o2;
  }

  addDataSourceTypeToCollectionIfMissing<Type extends Pick<IDataSourceType, 'id'>>(
    dataSourceTypeCollection: Type[],
    ...dataSourceTypesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const dataSourceTypes: Type[] = dataSourceTypesToCheck.filter(isPresent);
    if (dataSourceTypes.length > 0) {
      const dataSourceTypeCollectionIdentifiers = dataSourceTypeCollection.map(dataSourceTypeItem =>
        this.getDataSourceTypeIdentifier(dataSourceTypeItem),
      );
      const dataSourceTypesToAdd = dataSourceTypes.filter(dataSourceTypeItem => {
        const dataSourceTypeIdentifier = this.getDataSourceTypeIdentifier(dataSourceTypeItem);
        if (dataSourceTypeCollectionIdentifiers.includes(dataSourceTypeIdentifier)) {
          return false;
        }
        dataSourceTypeCollectionIdentifiers.push(dataSourceTypeIdentifier);
        return true;
      });
      return [...dataSourceTypesToAdd, ...dataSourceTypeCollection];
    }
    return dataSourceTypeCollection;
  }
}
