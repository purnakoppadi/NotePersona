// Choices as small cards with an icon and a short explanation. The selected card is blue.
import { useId } from 'react';
import { cn } from 'cn';

const CARD =
  'relative cursor-pointer rounded-md border border-border bg-background p-3 transition-colors hover:border-muted-foreground/60';
const SELECTED = 'has-checked:border-primary has-checked:bg-primary/10 has-checked:hover:border-primary';
const FOCUS = 'has-focus-visible:outline-2 has-focus-visible:outline-offset-2 has-focus-visible:outline-primary';

export default function ChoiceCards({ label, options, value, onChange }) {
  const name = useId();

  return (
    <div role="radiogroup" aria-label={label} className="grid grid-cols-2 gap-2">
      {options.map(({ id, label: title, description, icon: Icon }) => (
        <label key={id} className={cn(CARD, SELECTED, FOCUS)}>
          <input type="radio" name={name} checked={id === value} onChange={() => onChange(id)} className="peer sr-only" />
          <span className="flex items-center gap-2 text-sm font-semibold peer-checked:text-primary">
            <Icon className="size-4 shrink-0" aria-hidden="true" />
            {title}
          </span>
          <span className="mt-1 block text-xs text-muted-foreground">{description}</span>
        </label>
      ))}
    </div>
  );
}
