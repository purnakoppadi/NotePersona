// A small label. Orange is for slow or in progress, blue for optimal or selected.
import { cn } from 'cn';

const COLORS = {
  gray: 'bg-muted text-foreground',
  blue: 'bg-primary/10 text-primary',
  orange: 'bg-slow/15 text-slow-text',
  green: 'bg-success/10 text-success',
  red: 'bg-error/10 text-error',
  yellow: 'bg-warning/20 text-warning-text',
};

export default function Badge({ color = 'gray', className, ...props }) {
  return (
    <span
      className={cn('inline-flex items-center gap-1 rounded px-2 py-0.5 text-xs font-medium', COLORS[color], className)}
      {...props}
    />
  );
}
