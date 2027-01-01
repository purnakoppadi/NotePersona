// Tabs switch between parts of one screen. The selected tab is blue.
import { cn } from 'cn';
import { Tabs as RadixTabs } from 'radix-ui';

export const Tabs = RadixTabs.Root;
export const TabsContent = RadixTabs.Content;

export function TabsList({ className, ...props }) {
  return <RadixTabs.List className={cn('flex gap-1 rounded-md bg-muted p-1', className)} {...props} />;
}

export function TabsTrigger({ className, ...props }) {
  return (
    <RadixTabs.Trigger
      className={cn(
        'flex-1 rounded px-3 py-1.5 text-sm font-semibold text-muted-foreground transition-colors hover:text-foreground',
        'data-[state=active]:bg-primary data-[state=active]:text-primary-foreground disabled:opacity-50',
        className
      )}
      {...props}
    />
  );
}
