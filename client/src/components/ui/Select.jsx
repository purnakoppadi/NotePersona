// A list to choose from. It uses the normal select of the browser, so it also works well on phones.
import { cn } from 'cn';
import { ChevronDown, Loader2 } from 'lucide-react';
import { fieldStyles } from './fieldStyles';

export default function Select({ loading = false, disabled = false, className, children, ...props }) {
  const Icon = loading ? Loader2 : ChevronDown;

  return (
    <div className="relative w-full">
      <select
        disabled={disabled || loading}
        aria-busy={loading}
        className={cn(fieldStyles, 'h-10 appearance-none pr-10', className)}
        {...props}
      >
        {children}
      </select>
      <Icon
        className={cn('pointer-events-none absolute top-3 right-3 size-4 text-muted-foreground', loading && 'animate-spin')}
        aria-hidden="true"
      />
    </div>
  );
}
