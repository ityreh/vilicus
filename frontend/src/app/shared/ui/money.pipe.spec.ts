import { MoneyPipe } from './money.pipe';

describe('MoneyPipe', () => {
  const pipe = new MoneyPipe();

  it('formats euro amounts with two decimals', () => {
    expect(pipe.transform(1234.5)).toContain('1.234,50');
    expect(pipe.transform(1234.5)).toContain('€');
  });

  it('accepts numeric strings', () => {
    expect(pipe.transform('10')).toContain('10,00');
  });

  it('renders a dash for null, undefined and NaN', () => {
    expect(pipe.transform(null)).toBe('-');
    expect(pipe.transform(undefined)).toBe('-');
    expect(pipe.transform('not-a-number')).toBe('-');
  });
});
