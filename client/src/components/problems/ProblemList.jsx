// The solved problems, grouped by the day they were solved. The newest day comes first.
import Card from '@/components/ui/Card';
import { shortDate, timeOfDay, weekday } from '@/utils/dates';
import ProblemRow from './ProblemRow';

export default function ProblemList({ problems, busy, onCreateNote }) {
  return (
    <div className="flex flex-col gap-6">
      {groupByDay(problems).map((group) => (
        <section key={group.date}>
          <div className="mb-2 flex flex-wrap items-baseline justify-between gap-x-3">
            <h2 className="text-base font-bold">
              {group.title}{' '}
              <span className="ml-1 font-sans text-sm font-normal text-muted-foreground">{group.date}</span>
            </h2>
            <span className="text-sm text-muted-foreground">{group.problems.length} solved</span>
          </div>
          <Card className="py-1">
            <ul className="divide-y divide-border">
              {group.problems.map((problem) => (
                <ProblemRow
                  key={problem.id}
                  problem={problem}
                  time={timeOfDay(problem.solved_at)}
                  busy={busy}
                  onCreateNote={onCreateNote}
                />
              ))}
            </ul>
          </Card>
        </section>
      ))}
    </div>
  );
}

const DAY_NAMES = { TODAY: 'Today', YESTERDAY: 'Yesterday' };

// The server sends the newest problem first, so the problems of one day are next to each other
function groupByDay(problems) {
  const groups = [];
  for (const problem of problems) {
    const date = shortDate(problem.solved_at);
    const title = DAY_NAMES[problem.day] || weekday(problem.solved_at);
    if (groups.at(-1)?.date !== date) groups.push({ date, title, problems: [] });
    groups.at(-1).problems.push(problem);
  }
  return groups;
}
