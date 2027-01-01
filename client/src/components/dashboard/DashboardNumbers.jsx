// The numbers of the dashboard. Solved today and the streak are the most important, so they are the biggest.
import Card from '@/components/ui/Card';

const SMALL_NUMBERS = [
  { id: 'best_streak', label: 'Best streak' },
  { id: 'solved_this_week', label: 'Solved in 7 days' },
  { id: 'total_notes', label: 'Total notes' },
  { id: 'not_revised', label: 'Not revised' },
];

export default function DashboardNumbers({ dashboard }) {
  const streak = dashboard.current_streak;

  return (
    <div className="grid gap-4 lg:grid-cols-2">
      <Card className="grid grid-cols-2 divide-x divide-border p-0">
        <BigNumber label="Solved today" value={dashboard.solved_today} />
        <BigNumber label="Current streak" value={streak} unit={streak === 1 ? 'day' : 'days'} />
      </Card>

      <Card className="grid grid-cols-2 gap-px overflow-hidden bg-border p-0">
        {SMALL_NUMBERS.map((number) => (
          <div key={number.id} className="bg-card px-5 py-4">
            <p className="text-sm text-muted-foreground">{number.label}</p>
            <p className="font-heading text-2xl font-bold">{dashboard[number.id]}</p>
          </div>
        ))}
      </Card>
    </div>
  );
}

function BigNumber({ label, value, unit }) {
  return (
    <div className="flex flex-col justify-center px-5 py-6">
      <p className="text-sm text-muted-foreground">{label}</p>
      <p className="mt-1 font-heading text-5xl font-bold sm:text-6xl">
        {value}
        {unit && <span className="ml-2 font-sans text-base font-normal text-muted-foreground">{unit}</span>}
      </p>
    </div>
  );
}
