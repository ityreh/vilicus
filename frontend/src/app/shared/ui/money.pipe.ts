import { Pipe, PipeTransform } from '@angular/core';

/** One money format for the whole app (EUR, two decimals). */
@Pipe({ name: 'money', standalone: true })
export class MoneyPipe implements PipeTransform {
  private readonly formatter = new Intl.NumberFormat('de-DE', {
    style: 'currency',
    currency: 'EUR',
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  });

  transform(value: number | string | null | undefined): string {
    if (value === null || value === undefined) {
      return '-';
    }
    const amount = typeof value === 'string' ? Number(value) : value;
    return Number.isNaN(amount) ? '-' : this.formatter.format(amount);
  }
}
