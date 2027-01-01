// A red box for an error. It shows nothing if there is no message.
import { cn } from 'cn';
import { CircleAlert } from 'lucide-react';

export default function ErrorMessage({ className, children }) {
  if (!children) return null;

  return (
    <div
      role="alert"
      className={cn('flex items-start gap-2 rounded-md border border-error/30 bg-error/10 px-4 py-3 text-sm text-error', className)}
    >
      <CircleAlert className="mt-0.5 size-4 shrink-0" aria-hidden="true" />
      <div>{children}</div>
    </div>
  );
}
