import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { ApiService } from './api.service';

describe('ApiService', () => {
  let api: ApiService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    api = TestBed.inject(ApiService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('lista eventos pelo escopo', () => {
    let result: unknown;
    api.events('past').subscribe((r) => (result = r));

    const req = http.expectOne('/api/events?scope=past');
    expect(req.request.method).toBe('GET');
    req.flush([]);
    expect(result).toEqual([]);
  });

  it('busca o detalhe do evento e o desempenho', () => {
    api.event(5).subscribe();
    api.performance().subscribe();

    http.expectOne('/api/events/5').flush({});
    http.expectOne('/api/performance').flush({ evaluatedFights: 0, markets: [] });
  });
});
