// A window above the page. The X button, the Esc key and a click next to it close it.
import { cn } from 'cn';
import { X } from 'lucide-react';
import { Dialog as RadixDialog } from 'radix-ui';

export const Dialog = RadixDialog.Root;
export const DialogTrigger = RadixDialog.Trigger;
export const DialogClose = RadixDialog.Close;

const POSITIONS = {
  center:
    'top-1/2 left-1/2 max-h-[85dvh] w-[calc(100%-2rem)] max-w-lg -translate-x-1/2 -translate-y-1/2 rounded-lg border border-border p-6 data-[state=open]:zoom-in-95 data-[state=closed]:zoom-out-95',
  left: 'inset-y-0 left-0 w-72 max-w-[85%] border-r border-border data-[state=open]:slide-in-from-left data-[state=closed]:slide-out-to-left',
  right:
    'inset-y-0 right-0 w-80 max-w-[85%] border-l border-border p-6 data-[state=open]:slide-in-from-right data-[state=closed]:slide-out-to-right',
};

// With hideTitle only screen readers get the title
export function DialogContent({ title, hideTitle = false, position = 'center', className, children }) {
  return (
    <RadixDialog.Portal>
      <RadixDialog.Overlay className="fixed inset-0 z-40 bg-overlay duration-200 data-[state=closed]:animate-out data-[state=closed]:fade-out-0 data-[state=open]:animate-in data-[state=open]:fade-in-0" />
      <RadixDialog.Content
        aria-describedby={undefined}
        className={cn(
          'fixed z-50 overflow-y-auto bg-card duration-200 outline-none data-[state=closed]:animate-out data-[state=open]:animate-in',
          POSITIONS[position],
          className
        )}
      >
        <RadixDialog.Title className={hideTitle ? 'sr-only' : 'mb-3 pr-8 text-lg font-bold'}>{title}</RadixDialog.Title>
        {children}
        <RadixDialog.Close
          aria-label="Close"
          className="absolute top-4 right-4 rounded p-1 text-muted-foreground transition-colors hover:bg-muted hover:text-foreground"
        >
          <X className="size-5" />
        </RadixDialog.Close>
      </RadixDialog.Content>
    </RadixDialog.Portal>
  );
}
