// A text field. Use aria-invalid for a wrong value, and loading while we wait for an answer.
import { cn } from 'cn';
import { Loader2 } from 'lucide-react';
import { fieldStyles } from './fieldStyles';

export default function Input({ loading = false, disabled = false, className, ...props }) {
  return (
    <div className="relative w-full">
      <input
        type="text"
        disabled={disabled || loading}
        aria-busy={loading}
        className={cn(fieldStyles, 'h-10', loading && 'pr-10', className)}
        {...props}
      />
      {loading && (
        <Loader2 className="absolute top-3 right-3 size-4 animate-spin text-muted-foreground" aria-hidden="true" />
      )}
    </div>
  );
}
