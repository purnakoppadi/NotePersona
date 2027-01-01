// The latest solved problems, with the state of their notes and the next possible step.
import { Link } from 'react-router-dom';
import ProblemRow from '@/components/problems/ProblemRow';
import Card, { CardTitle } from '@/components/ui/Card';
import { timeAgo } from '@/utils/timeAgo';

export default function RecentProblems({ problems, busy, onCreateNote }) {
  return (
    <Card className="pb-2">
      <div className="mb-2 flex items-baseline justify-between gap-3">
        <CardTitle>Recent problems</CardTitle>
        <Link to="/app/problems" className="text-sm font-semibold text-primary underline-offset-4 hover:underline">
          All solved problems
        </Link>
      </div>

      {problems.length === 0 && (
        <p className="py-8 text-center text-sm text-muted-foreground">
          Solve a problem on a connected platform. It appears here within one hour, or after "Sync now".
        </p>
      )}
      <ul className="divide-y divide-border">
        {problems.map((problem) => (
          <ProblemRow
            key={problem.id}
            problem={problem}
            time={timeAgo(problem.solved_at)}
            busy={busy}
            onCreateNote={onCreateNote}
          />
        ))}
      </ul>
    </Card>
  );
}
