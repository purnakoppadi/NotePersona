// The last 30 days as bars. The mouse, a tap or the arrow keys select a day and show its number.
import { useRef, useState } from 'react';
import { cn } from 'cn';
import Card, { CardTitle } from '@/components/ui/Card';
import { dayLabel } from '@/utils/dates';

export default function ActivityChart({ activity }) {
  const today = activity.length - 1;
  const [selected, setSelected] = useState(today);
  const bars = useRef([]);

  const highest = Math.max(...activity.map((day) => day.solved_count), 1);
  const label = (index) => (index === today ? 'Today' : dayLabel(activity[index].date));
  const text = (index) => `${label(index)}: ${activity[index].solved_count} solved`;

  const handleKeyDown = (event) => {
    const step = { ArrowLeft: -1, ArrowRight: 1 }[event.key];
    if (!step) return;
    event.preventDefault();
    bars.current[selected + step]?.focus();
  };

  return (
    <Card>
      <div className="mb-5 flex items-baseline justify-between gap-3">
        <CardTitle>Last 30 days</CardTitle>
        <p className="text-sm font-semibold">{text(selected)}</p>
      </div>

      <div
        role="group"
        aria-label="Solved problems for each day. Use the arrow keys."
        className="flex h-32 gap-0.5 sm:gap-1.5"
        onKeyDown={handleKeyDown}
        onMouseLeave={() => setSelected(today)}
      >
        {activity.map((day, index) => (
          <button
            key={day.date}
            ref={(element) => {
              bars.current[index] = element;
            }}
            type="button"
            tabIndex={index === selected ? 0 : -1}
            aria-label={text(index)}
            onFocus={() => setSelected(index)}
            onMouseEnter={() => setSelected(index)}
            className="flex min-w-0 flex-1 items-end rounded-sm"
          >
            <span
              style={{ height: `${(day.solved_count / highest) * 100}%` }}
              className={cn('min-h-1 w-full rounded-sm', barColor(day, index, selected, today))}
            />
          </button>
        ))}
      </div>

      <div className="mt-2 flex justify-between text-xs text-muted-foreground" aria-hidden="true">
        <span>{label(0)}</span>
        <span className="font-semibold text-primary">Today</span>
      </div>
    </Card>
  );
}

function barColor(day, index, selected, today) {
  if (index === today) return 'bg-primary';
  if (index === selected) return 'bg-foreground';
  return day.solved_count > 0 ? 'bg-muted-foreground/60' : 'bg-border';
}
