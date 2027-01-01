// Our button. "primary" (blue) is the main action, "outline" and "ghost" are for everything else.
import { cn } from 'cn';
import { Loader2 } from 'lucide-react';

const VARIANTS = {
  primary: 'bg-primary text-primary-foreground hover:bg-primary-hover',
  outline: 'border border-border bg-card text-foreground hover:border-muted-foreground/60 hover:bg-muted',
  ghost: 'text-muted-foreground hover:bg-muted hover:text-foreground',
};

const SIZES = {
  sm: 'h-8 px-3 text-xs',
  md: 'h-10 px-4 text-sm',
  lg: 'h-12 px-6 text-base',
  icon: 'size-10',
};

// Also for links that look like a button: <Link className={buttonStyles('outline')}>
export function buttonStyles(variant = 'primary', size = 'md') {
  return cn(
    'inline-flex shrink-0 items-center justify-center gap-2 rounded-md font-semibold transition-colors',
    'disabled:cursor-not-allowed disabled:opacity-50',
    VARIANTS[variant],
    SIZES[size]
  );
}

// While it is loading, the button shows a spinner and cannot be clicked
export default function Button({ variant, size, loading = false, disabled = false, className, children, ...props }) {
  return (
    <button
      type="button"
      disabled={disabled || loading}
      aria-busy={loading}
      className={cn(buttonStyles(variant, size), className)}
      {...props}
    >
      {loading && <Loader2 className="size-4 animate-spin" aria-hidden="true" />}
      {children}
    </button>
  );
}
