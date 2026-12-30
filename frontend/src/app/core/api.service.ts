import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { EventDetail, EventSummary, Performance } from './api.models';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);

  events(scope: 'upcoming' | 'past'): Observable<EventSummary[]> {
    return this.http.get<EventSummary[]>('/api/events', { params: { scope } });
  }

  event(id: number): Observable<EventDetail> {
    return this.http.get<EventDetail>(`/api/events/${id}`);
  }

  performance(): Observable<Performance> {
    return this.http.get<Performance>('/api/performance');
  }
}
