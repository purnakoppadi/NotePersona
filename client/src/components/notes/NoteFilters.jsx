// The search and the filters of My Notes: one row on large screens, a side panel on phones.
import { useEffect, useState } from 'react';
import { cn } from 'cn';
import { Search, SlidersHorizontal } from 'lucide-react';
import { buttonStyles } from '@/components/ui/Button';
import { Dialog, DialogClose, DialogContent, DialogTrigger } from '@/components/ui/Dialog';
import Input from '@/components/ui/Input';
import Select from '@/components/ui/Select';
import { DIFFICULTY_FILTERS, PLATFORM_FILTERS, TIME_WINDOWS } from '@/constants/options';

const DAY_FILTERS = TIME_WINDOWS.map((window) => ({ value: window.id || '', label: window.label }));

const SELECTS = [
  { name: 'days', label: 'Solved', options: DAY_FILTERS },
  { name: 'platform', label: 'Platform', options: PLATFORM_FILTERS },
  { name: 'difficulty', label: 'Difficulty', options: DIFFICULTY_FILTERS },
];

export default function NoteFilters({ filters, onChange, count }) {
  const activeCount = SELECTS.filter((select) => filters[select.name]).length;

  return (
    <div className="mb-5 flex gap-2">
      <SearchField value={filters.search} onChange={(text) => onChange('search', text)} />

      <div className="hidden gap-2 md:flex">
        {SELECTS.map((select) => (
          <FilterSelect key={select.name} select={select} filters={filters} onChange={onChange} className="w-40" />
        ))}
      </div>

      <Dialog>
        <DialogTrigger className={cn(buttonStyles('outline'), 'md:hidden')}>
          <SlidersHorizontal className="size-4" aria-hidden="true" />
          Filters{activeCount > 0 && ` (${activeCount})`}
        </DialogTrigger>
        <DialogContent title="Filters" position="right">
          <div className="flex flex-col gap-4">
            {SELECTS.map((select) => (
              <label key={select.name} className="block text-sm font-semibold">
                <span className="mb-1.5 block">{select.label}</span>
                <FilterSelect select={select} filters={filters} onChange={onChange} />
              </label>
            ))}
            <DialogClose className={buttonStyles()}>Show {count}</DialogClose>
          </div>
        </DialogContent>
      </Dialog>
    </div>
  );
}

function FilterSelect({ select, filters, onChange, className }) {
  const value = filters[select.name] || '';

  return (
    <Select
      aria-label={select.label}
      value={value}
      onChange={(event) => onChange(select.name, event.target.value)}
      className={cn('bg-card font-medium', value && 'border-primary text-primary', className)}
    >
      {select.options.map((option) => (
        <option key={option.value} value={option.value}>
          {option.label}
        </option>
      ))}
    </Select>
  );
}

// The text changes at once, but the list only 0.2 seconds after the last key
function SearchField({ value, onChange }) {
  const [text, setText] = useState(value);

  useEffect(() => setText(value), [value]);
  useEffect(() => {
    const timer = setTimeout(() => {
      if (text !== value) onChange(text);
    }, 200);
    return () => clearTimeout(timer);
  }, [text]);

  return (
    <div className="relative min-w-0 flex-1">
      <Search className="pointer-events-none absolute top-3 left-3 z-10 size-4 text-muted-foreground" aria-hidden="true" />
      <Input
        type="search"
        aria-label="Search notes"
        placeholder="Search title or tag"
        value={text}
        onChange={(event) => setText(event.target.value)}
        className="bg-card pl-9"
      />
    </div>
  );
}
