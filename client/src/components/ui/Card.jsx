// A box for content that belongs together.
import { cn } from 'cn';

export default function Card({ className, ...props }) {
  return <div className={cn('rounded-lg border border-border bg-card p-5', className)} {...props} />;
}

export function CardTitle({ className, ...props }) {
  return <h2 className={cn('text-base font-bold', className)} {...props} />;
}
