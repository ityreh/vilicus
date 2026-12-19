import { Component, Input } from '@angular/core';

@Component({
  selector: 'ui-page-header',
  standalone: true,
  template: `
    <header class="header">
      <div>
        <h1>{{ title }}</h1>
        @if (subtitle) { <p class="hint">{{ subtitle }}</p> }
      </div>
      <ng-content></ng-content>
    </header>
  `,
  styles: [`
    .header { display: flex; justify-content: space-between; align-items: center; gap: 1rem; flex-wrap: wrap; }
    .hint { margin: 0.15rem 0 0; }
  `]
})
export class PageHeaderComponent {
  @Input({ required: true }) title = '';
  @Input() subtitle = '';
}
