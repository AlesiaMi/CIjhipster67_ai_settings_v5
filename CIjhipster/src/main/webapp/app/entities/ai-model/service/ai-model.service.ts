import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { IAiModel, NewAiModel } from '../ai-model.model';

export type PartialUpdateAiModel = Partial<IAiModel> & Pick<IAiModel, 'id'>;

@Injectable()
export class AiModelsService {
  readonly aiModelsParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly aiModelsResource = httpResource<IAiModel[]>(() => {
    const params = this.aiModelsParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of aiModel that have been fetched. It is updated when the aiModelsResource emits a new value.
   * In case of error while fetching the aiModels, the signal is set to an empty array.
   */
  readonly aiModels = computed(() => (this.aiModelsResource.hasValue() ? this.aiModelsResource.value() : []));
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/ai-models');
}

@Injectable({ providedIn: 'root' })
export class AiModelService extends AiModelsService {
  protected readonly http = inject(HttpClient);

  create(aiModel: NewAiModel): Observable<IAiModel> {
    return this.http.post<IAiModel>(this.resourceUrl, aiModel);
  }

  update(aiModel: IAiModel): Observable<IAiModel> {
    return this.http.put<IAiModel>(`${this.resourceUrl}/${encodeURIComponent(this.getAiModelIdentifier(aiModel))}`, aiModel);
  }

  partialUpdate(aiModel: PartialUpdateAiModel): Observable<IAiModel> {
    return this.http.patch<IAiModel>(`${this.resourceUrl}/${encodeURIComponent(this.getAiModelIdentifier(aiModel))}`, aiModel);
  }

  find(id: number): Observable<IAiModel> {
    return this.http.get<IAiModel>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  query(req?: any): Observable<HttpResponse<IAiModel[]>> {
    const options = createRequestOption(req);
    return this.http.get<IAiModel[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  testConnection(): Observable<string> {
    return this.http.post(`${this.resourceUrl}/test-connection`, null, { responseType: 'text' });
  }

  getAiModelIdentifier(aiModel: Pick<IAiModel, 'id'>): number {
    return aiModel.id;
  }

  compareAiModel(o1: Pick<IAiModel, 'id'> | null, o2: Pick<IAiModel, 'id'> | null): boolean {
    return o1 && o2 ? this.getAiModelIdentifier(o1) === this.getAiModelIdentifier(o2) : o1 === o2;
  }

  addAiModelToCollectionIfMissing<Type extends Pick<IAiModel, 'id'>>(
    aiModelCollection: Type[],
    ...aiModelsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const aiModels: Type[] = aiModelsToCheck.filter(isPresent);
    if (aiModels.length > 0) {
      const aiModelCollectionIdentifiers = aiModelCollection.map(aiModelItem => this.getAiModelIdentifier(aiModelItem));
      const aiModelsToAdd = aiModels.filter(aiModelItem => {
        const aiModelIdentifier = this.getAiModelIdentifier(aiModelItem);
        if (aiModelCollectionIdentifiers.includes(aiModelIdentifier)) {
          return false;
        }
        aiModelCollectionIdentifiers.push(aiModelIdentifier);
        return true;
      });
      return [...aiModelsToAdd, ...aiModelCollection];
    }
    return aiModelCollection;
  }
}
