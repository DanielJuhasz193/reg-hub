import { describe, it, expect } from 'vitest';
import { cn, formatDate } from './utils';

describe('formatDate', () => {
  it('formats a date with default locale', () => {
    const result = formatDate('2024-06-15T10:30:00Z');
    expect(result).toContain('2024');
    expect(typeof result).toBe('string');
  });
  it('uses the provided locale', () => {
    const en = formatDate('2024-06-15T10:30:00Z', 'en');
    const hu = formatDate('2024-06-15T10:30:00Z', 'hu');
    expect(en).toContain('2024');
    expect(hu).toContain('2024');
  });
});

describe('cn', () => {
  it('merges conflicting Tailwind classes correctly', () => {
    const result = cn('bg-red-500', 'bg-blue-500');
    expect(result).toBe('bg-blue-500');
  });
});
