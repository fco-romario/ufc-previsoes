import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { describe, expect, it } from 'vitest';
import { App } from './app';

describe('App', () => {
  it('mostra a navegação do topo', async () => {
    TestBed.configureTestingModule({ imports: [App], providers: [provideRouter([])] });
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    const links = [...fixture.nativeElement.querySelectorAll('nav.topo a')].map((a: HTMLElement) =>
      a.textContent?.trim(),
    );
    expect(links).toEqual(['UFC Previsões', 'Eventos', 'Desempenho']);
  });
});
