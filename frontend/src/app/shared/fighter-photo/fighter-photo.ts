import { ChangeDetectionStrategy, Component, computed, input, signal } from '@angular/core';
import { Fighter } from '../../core/api.models';
import { initials } from '../../core/format';

/** Foto do lutador (56 px ou miniatura de 30 px). Se a imagem falhar, mostra as iniciais. */
@Component({
  selector: 'app-fighter-photo',
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    @if (fighter().photoUrl && !failed()) {
      <img
        [class]="classes()"
        [src]="fighter().photoUrl"
        [alt]="fighter().name"
        [title]="mini() ? fighter().name : ''"
        loading="lazy"
        (error)="failed.set(true)"
      />
    } @else {
      <div [class]="classes()" [title]="mini() ? fighter().name : ''">{{ initials() }}</div>
    }
  `,
  styles: ':host { display: contents; }',
})
export class FighterPhoto {
  readonly fighter = input.required<Fighter>();
  readonly side = input.required<'a' | 'b'>();
  readonly mini = input(false);

  protected readonly failed = signal(false);
  protected readonly initials = computed(() => initials(this.fighter().name));
  protected readonly classes = computed(
    () => `foto cor-${this.side()}${this.mini() ? ' foto-mini' : ''}`,
  );
}
