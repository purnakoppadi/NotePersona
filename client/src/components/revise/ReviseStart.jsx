// The start of Quick Revise: choose a folder and the days, see how many notes are in the set, and start.
import { BookMarked } from 'lucide-react';
import { Link } from 'react-router-dom';
import Button, { buttonStyles } from '@/components/ui/Button';
import Card from '@/components/ui/Card';
import EmptyState from '@/components/ui/EmptyState';
import ErrorMessage from '@/components/ui/ErrorMessage';
import LoadError from '@/components/ui/LoadError';
import PageHeader from '@/components/ui/PageHeader';
import Select from '@/components/ui/Select';
import Skeleton from '@/components/ui/Skeleton';
import { CATEGORIES, TIME_WINDOWS } from '@/constants/options';
import { MAX_CARDS } from '@/hooks/useRevision';

export default function ReviseStart({ revision }) {
  const { set, folders, loadFolders, error } = revision;

  return (
    <>
      <PageHeader title="Quick Revise" description="Try to remember the solution first. Then look at the answer." />
      {!folders && error && <LoadError message={error} onRetry={loadFolders} />}
      {!folders && !error && <Skeleton className="h-72" />}
      {folders && (folders.length > 0 || set.days ? <ChooseSet revision={revision} /> : <NoNotes />)}
    </>
  );
}

function ChooseSet({ revision }) {
  const { set, changeSet, folders, busy, error, start } = revision;
  const countOf = (name) => folders.find((folder) => folder.category === name)?.count || 0;
  const total = folders.reduce((sum, folder) => sum + folder.count, 0);
  const count = set.category ? countOf(set.category) : total;

  return (
    <Card className="flex flex-col gap-6 sm:p-8">
      <div className="grid gap-4 sm:grid-cols-2">
        <div>
          <label htmlFor="revise-folder" className="mb-1.5 block text-sm font-semibold">
            Folder
          </label>
          <Select
            id="revise-folder"
            value={set.category || ''}
            onChange={(event) => changeSet({ category: event.target.value || null })}
          >
            <option value="">All folders ({total})</option>
            {CATEGORIES.map((name) => (
              <option key={name} value={name}>
                {name} ({countOf(name)})
              </option>
            ))}
          </Select>
        </div>
        <div>
          <label htmlFor="revise-days" className="mb-1.5 block text-sm font-semibold">
            Solved
          </label>
          <Select
            id="revise-days"
            value={set.days || ''}
            onChange={(event) => changeSet({ days: Number(event.target.value) || null })}
          >
            {TIME_WINDOWS.map((option) => (
              <option key={option.label} value={option.id || ''}>
                {option.label}
              </option>
            ))}
          </Select>
        </div>
      </div>

      <div aria-live="polite">
        <p>
          <span className="mr-1 font-heading text-5xl font-bold">{count}</span>{' '}
          {count === 1 ? 'note' : 'notes'} in this set
        </p>
        <p className="mt-2 text-sm text-muted-foreground">{explain(count)}</p>
      </div>

      <ErrorMessage>{error}</ErrorMessage>
      <Button size="lg" loading={busy} disabled={count === 0} onClick={start} className="sm:self-start">
        Start
      </Button>
    </Card>
  );
}

function explain(count) {
  if (count === 0) return 'This set is empty. Choose another folder or more days.';
  if (count > MAX_CARDS) return `One round has ${MAX_CARDS} of them. Notes you never revised come first.`;
  return 'Notes you never revised come first.';
}

function NoNotes() {
  return (
    <EmptyState icon={BookMarked} title="No notes to revise yet" text="Create a note first, or connect a platform and solve a problem.">
      <Link to="/app/generate" className={buttonStyles()}>
        Create a note
      </Link>
      <Link to="/app/profile" className={buttonStyles('outline')}>
        Connect a platform
      </Link>
    </EmptyState>
  );
}
