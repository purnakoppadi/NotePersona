// A text field with several lines. It works like Input.
import { cn } from 'cn';
import { Loader2 } from 'lucide-react';
import { fieldStyles } from './fieldStyles';

export default function Textarea({ loading = false, disabled = false, className, ...props }) {
  return (
    <div className="relative w-full">
      <textarea
        rows={4}
        disabled={disabled || loading}
        aria-busy={loading}
        className={cn(fieldStyles, 'block leading-relaxed', loading && 'pr-10', className)}
        {...props}
      />
      {loading && (
        <Loader2 className="absolute top-3 right-3 size-4 animate-spin text-muted-foreground" aria-hidden="true" />
      )}
    </div>
  );
}
