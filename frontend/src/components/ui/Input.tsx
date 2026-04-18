import React from 'react';
import { cn } from '../../lib/utils';

export function Input({
  label,
  error,
  rightElement,
  ...props
}: React.InputHTMLAttributes<HTMLInputElement> & {
  label?: string;
  error?: string;
  rightElement?: React.ReactNode;
}) {
  return (
    <div className="space-y-1.5 w-full">
      {label && <label className="text-sm font-medium text-zinc-700">{label}</label>}
      <div className="relative">
        <input
          className={cn(
            'w-full px-3 py-2 bg-white border border-zinc-200 rounded-lg focus:outline-none focus:ring-2 focus:ring-black/5 focus:border-black transition-all',
            error && 'border-red-500 focus:border-red-500 focus:ring-red-500/5',
            rightElement && 'pr-10'
          )}
          {...props}
        />
        {rightElement && (
          <div className="absolute inset-y-0 right-0 flex items-center pr-3">
            {rightElement}
          </div>
        )}
      </div>
      {error && <p className="text-xs text-red-500">{error}</p>}
    </div>
  );
}
