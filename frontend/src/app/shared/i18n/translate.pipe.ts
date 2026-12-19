import { inject, Pipe, PipeTransform } from '@angular/core';
import { I18nService } from '@shared/i18n/i18n.service';

/** Impure on purpose: re-renders when the language signal changes. */
@Pipe({ name: 't', standalone: true, pure: false })
export class TranslatePipe implements PipeTransform {
  private i18n = inject(I18nService);

  transform(key: string): string {
    return this.i18n.translate(key);
  }
}
