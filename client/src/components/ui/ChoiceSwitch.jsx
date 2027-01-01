// A switch with a few choices in one row, for example Java, C++ and Python. The selected one is blue.
import { useId } from 'react';
import { cn } from 'cn';

const CHOICE =
  'relative flex flex-1 cursor-pointer items-center justify-center gap-2 rounded px-3 py-1.5 text-sm font-semibold whitespace-nowrap text-muted-foreground transition-colors hover:text-foreground';
const SELECTED = 'has-checked:bg-primary has-checked:text-primary-foreground';
const FOCUS = 'has-focus-visible:outline-2 has-focus-visible:outline-offset-2 has-focus-visible:outline-primary';

export default function ChoiceSwitch({ label, options, value, onChange, className }) {
  const name = useId();

  return (
    <div role="radiogroup" aria-label={label} className={cn('flex gap-1 rounded-md bg-muted p-1', className)}>
      {options.map(({ value: optionValue, label: text, icon: Icon }) => (
        <label key={optionValue} className={cn(CHOICE, SELECTED, FOCUS)}>
          {/* A normal radio button that nobody sees. With it, the arrow keys and screen readers work. */}
          <input
            type="radio"
            name={name}
            checked={optionValue === value}
            onChange={() => onChange(optionValue)}
            className="sr-only"
          />
          {Icon && <Icon className="size-4" aria-hidden="true" />}
          {text}
        </label>
      ))}
    </div>
  );
}
