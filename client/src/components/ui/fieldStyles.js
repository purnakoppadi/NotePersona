// The common look of Input, Textarea and Select: hover, focus, disabled and wrong value.
export const fieldStyles = [
  'w-full min-w-0 rounded-md border border-border bg-background px-3 py-2 text-base text-foreground sm:text-sm',
  'transition-colors placeholder:text-muted-foreground hover:border-muted-foreground/60',
  'focus:border-primary focus:ring-2 focus:ring-primary/25 focus:outline-none',
  'disabled:cursor-not-allowed disabled:bg-muted disabled:text-muted-foreground disabled:hover:border-border',
  'aria-invalid:border-error aria-invalid:focus:ring-error/25',
].join(' ');
