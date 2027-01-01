// A small menu that opens from a button. It also works with the arrow keys, Enter and Esc.
import { cn } from 'cn';
import { DropdownMenu } from 'radix-ui';

// modal={false}, because an item of the menu can open a Dialog
export function Menu({ children }) {
  return <DropdownMenu.Root modal={false}>{children}</DropdownMenu.Root>;
}

export const MenuTrigger = DropdownMenu.Trigger;

export function MenuContent({ children }) {
  return (
    <DropdownMenu.Portal>
      <DropdownMenu.Content
        align="end"
        sideOffset={6}
        className="z-40 min-w-56 rounded-md border border-border bg-card p-1 shadow-lg duration-150 data-[state=open]:animate-in data-[state=open]:fade-in-0"
      >
        {children}
      </DropdownMenu.Content>
    </DropdownMenu.Portal>
  );
}

export function MenuItem({ icon: Icon, className, children, ...props }) {
  return (
    <DropdownMenu.Item
      className={cn(
        'flex cursor-pointer items-center gap-2.5 rounded px-3 py-2 text-sm font-medium outline-none data-[highlighted]:bg-muted',
        className
      )}
      {...props}
    >
      {Icon && <Icon className="size-4 text-muted-foreground" aria-hidden="true" />}
      {children}
    </DropdownMenu.Item>
  );
}
