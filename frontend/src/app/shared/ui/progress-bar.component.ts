import { Component, Input } from '@angular/core';

@Component({
  selector: 'ui-progress',
  standalone: true,
  template: `
    <div class="progress" [class.over]="over">
      <span [style.width.%]="percent()"></span>
    </div>
  `
})
export class ProgressBarComponent {
  @Input({ required: true }) value = 0;
  @Input() max = 100;
  @Input() over = false;

  percent(): number {
    if (this.max <= 0) {
      return 0;
    }
    return Math.max(0, Math.min(100, (this.value / this.max) * 100));
  }
}
