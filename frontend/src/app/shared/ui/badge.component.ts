import { Component, Input } from '@angular/core';

@Component({
  selector: 'ui-badge',
  standalone: true,
  template: `<span [class]="tone === 'neutral' ? 'badge' : 'badge badge-' + tone">{{ text }}</span>`,
})
export class BadgeComponent {
  @Input({ required: true }) text = '';
  @Input() tone: 'neutral' | 'success' | 'warning' | 'danger' = 'neutral';
}
