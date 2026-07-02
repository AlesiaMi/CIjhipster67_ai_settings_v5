import { HttpClient, HttpResponse, httpResource } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';

import { Observable } from 'rxjs';

import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { isPresent } from 'app/core/util/operators';
import { ISentiment, NewSentiment } from '../sentiment.model';

export type PartialUpdateSentiment = Partial<ISentiment> & Pick<ISentiment, 'id'>;

@Injectable()
export class SentimentsService {
  readonly sentimentsParams = signal<Record<string, string | number | boolean | readonly (string | number | boolean)[]> | undefined>(
    undefined,
  );
  readonly sentimentsResource = httpResource<ISentiment[]>(() => {
    const params = this.sentimentsParams();
    if (!params) {
      return undefined;
    }
    return { url: this.resourceUrl, params };
  });
  /**
   * This signal holds the list of sentiment that have been fetched. It is updated when the sentimentsResource emits a new value.
   * In case of error while fetching the sentiments, the signal is set to an empty array.
   */
  readonly sentiments = computed(() => (this.sentimentsResource.hasValue() ? this.sentimentsResource.value() : []));
  protected readonly applicationConfigService = inject(ApplicationConfigService);
  protected readonly resourceUrl = this.applicationConfigService.getEndpointFor('api/sentiments');
}

@Injectable({ providedIn: 'root' })
export class SentimentService extends SentimentsService {
  protected readonly http = inject(HttpClient);

  create(sentiment: NewSentiment): Observable<ISentiment> {
    return this.http.post<ISentiment>(this.resourceUrl, sentiment);
  }

  update(sentiment: ISentiment): Observable<ISentiment> {
    return this.http.put<ISentiment>(`${this.resourceUrl}/${encodeURIComponent(this.getSentimentIdentifier(sentiment))}`, sentiment);
  }

  partialUpdate(sentiment: PartialUpdateSentiment): Observable<ISentiment> {
    return this.http.patch<ISentiment>(`${this.resourceUrl}/${encodeURIComponent(this.getSentimentIdentifier(sentiment))}`, sentiment);
  }

  find(id: number): Observable<ISentiment> {
    return this.http.get<ISentiment>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  query(req?: any): Observable<HttpResponse<ISentiment[]>> {
    const options = createRequestOption(req);
    return this.http.get<ISentiment[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<undefined> {
    return this.http.delete<undefined>(`${this.resourceUrl}/${encodeURIComponent(id)}`);
  }

  getSentimentIdentifier(sentiment: Pick<ISentiment, 'id'>): number {
    return sentiment.id;
  }

  compareSentiment(o1: Pick<ISentiment, 'id'> | null, o2: Pick<ISentiment, 'id'> | null): boolean {
    return o1 && o2 ? this.getSentimentIdentifier(o1) === this.getSentimentIdentifier(o2) : o1 === o2;
  }

  addSentimentToCollectionIfMissing<Type extends Pick<ISentiment, 'id'>>(
    sentimentCollection: Type[],
    ...sentimentsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const sentiments: Type[] = sentimentsToCheck.filter(isPresent);
    if (sentiments.length > 0) {
      const sentimentCollectionIdentifiers = sentimentCollection.map(sentimentItem => this.getSentimentIdentifier(sentimentItem));
      const sentimentsToAdd = sentiments.filter(sentimentItem => {
        const sentimentIdentifier = this.getSentimentIdentifier(sentimentItem);
        if (sentimentCollectionIdentifiers.includes(sentimentIdentifier)) {
          return false;
        }
        sentimentCollectionIdentifiers.push(sentimentIdentifier);
        return true;
      });
      return [...sentimentsToAdd, ...sentimentCollection];
    }
    return sentimentCollection;
  }
}
