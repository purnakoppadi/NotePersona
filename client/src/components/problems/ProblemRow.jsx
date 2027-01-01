// One solved problem: the details, the state of its note, and the next possible step.
// The Dashboard and Solved Problems use the same row.
import { ExternalLink } from 'lucide-react';
import { Link } from 'react-router-dom';
import Button, { buttonStyles } from '@/components/ui/Button';

const STATUS = {
  READY: { label: 'Note ready', color: 'text-success' },
  PENDING: { label: 'Writing note', color: 'text-slow-text' },
  FAILED: { label: 'Failed', color: 'text-error', button: 'Retry' },
  NOT_REQUESTED: { label: 'No note', color: 'text-muted-foreground', button: 'Create note' },
};

export default function ProblemRow({ problem, time, busy, onCreateNote }) {
  const details = [problem.platform_name, problem.category, problem.difficulty, time];

  return (
    <li className="flex flex-wrap items-center gap-x-4 gap-y-2 py-3 sm:flex-nowrap">
      <div className="w-full min-w-0 sm:w-auto sm:flex-1">
        <a
          href={problem.url}
          target="_blank"
          rel="noreferrer"
          title={problem.title}
          className="flex items-center gap-1.5 font-semibold underline-offset-4 hover:underline"
        >
          <span className="truncate">{problem.title}</span>
          <ExternalLink className="size-3.5 shrink-0 text-muted-foreground" aria-label="opens the problem in a new tab" />
        </a>
        <p className="text-sm text-muted-foreground">{details.filter(Boolean).join(' · ')}</p>
        {problem.error && <p className="mt-1 text-sm text-error">{problem.error}</p>}
      </div>
      <ProblemAction problem={problem} busy={busy} onCreateNote={onCreateNote} />
    </li>
  );
}

function ProblemAction({ problem, busy, onCreateNote }) {
  const status = STATUS[problem.note_status];

  return (
    <div className="flex w-full shrink-0 items-center justify-between gap-3 sm:w-auto sm:justify-end">
      <span className={`text-sm font-semibold ${status.color}`}>{status.label}</span>
      {problem.note_id && (
        <Link to={`/app/notes/${problem.note_id}`} className={buttonStyles('outline', 'sm')}>
          Open note
        </Link>
      )}
      {status.button && (
        <Button
          variant="outline"
          size="sm"
          loading={busy === problem.id}
          disabled={busy !== ''}
          onClick={() => onCreateNote(problem.id)}
        >
          {status.button}
        </Button>
      )}
    </div>
  );
}
