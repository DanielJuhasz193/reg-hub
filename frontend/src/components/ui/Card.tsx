import React from 'react';
import { cn } from '../../lib/utils';

export function Card({
  children,
  className,
  title,
}: {
  children: React.ReactNode;
  className?: string;
  title?: string;
}) {
  return (
    <div className={cn('bg-white border border-zinc-200 rounded-xl overflow-hidden shadow-sm', className)}>
      {title && (
        <div className="px-6 py-4 border-b border-zinc-100 bg-zinc-50/50">
          <h3 className="font-semibold text-zinc-900">{title}</h3>
        </div>
      )}
      <div className="p-6">{children}</div>
    </div>
  );
}
