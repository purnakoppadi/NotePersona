// A gray box that shows where content will appear while it is loading.
import { cn } from 'cn';

export default function Skeleton({ className }) {
  return <div className={cn('animate-pulse rounded-md bg-muted', className)} aria-hidden="true" />;
}
