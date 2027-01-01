// The Solved Problems page: problems from the connected platforms, and the state of their notes.
import { useState } from 'react';
import { Link2, ListChecks, RefreshCw } from 'lucide-react';
import { Link } from 'react-router-dom';
import ProblemList from '@/components/problems/ProblemList';
import Button, { buttonStyles } from '@/components/ui/Button';
import ChoiceSwitch from '@/components/ui/ChoiceSwitch';
import EmptyState from '@/components/ui/EmptyState';
import ErrorMessage from '@/components/ui/ErrorMessage';
import LoadError from '@/components/ui/LoadError';
import PageHeader from '@/components/ui/PageHeader';
import PageSkeleton from '@/components/ui/PageSkeleton';
import { SOLVED_DAYS } from '@/constants/options';
import { useAppData } from '@/context/AppDataContext';
import { useProblems } from '@/hooks/useProblems';

export default function ProblemsPage() {
  const { accounts, platformError, reloadPlatforms } = useAppData();
  const { isConnected, problems, busy, error, syncNow, createNote } = useProblems();
  const [filterId, setFilterId] = useState('today');

  if (accounts.length === 0) {
    return platformError ? <LoadError message={platformError} onRetry={reloadPlatforms} /> : <PageSkeleton />;
  }

  const problemsOf = (filter) => problems.filter((problem) => filter.days.includes(problem.day));
  const options = SOLVED_DAYS.map((filter) => ({ value: filter.id, label: `${filter.label} (${problemsOf(filter).length})` }));
  const filter = SOLVED_DAYS.find((option) => option.id === filterId);
  const shownProblems = problemsOf(filter);

  return (
    <>
      <PageHeader title="Solved Problems" description="Problems you solved on your connected platforms.">
        {isConnected && (
          <Button variant="outline" loading={busy === 'sync'} disabled={busy !== ''} onClick={syncNow}>
            {busy !== 'sync' && <RefreshCw className="size-4" aria-hidden="true" />}
            Sync now
          </Button>
        )}
      </PageHeader>

      {isConnected || problems.length > 0 ? (
        <>
          <ChoiceSwitch
            label="Days"
            options={options}
            value={filterId}
            onChange={setFilterId}
            className="mb-6 sm:max-w-md"
          />
          <ErrorMessage className="mb-4">{error}</ErrorMessage>
          {shownProblems.length > 0 ? (
            <ProblemList problems={shownProblems} busy={busy} onCreateNote={createNote} />
          ) : (
            <EmptyState icon={ListChecks} title={filter.empty} text="We look for new problems every hour, and when you click Sync now." />
          )}
        </>
      ) : (
        <EmptyState
          icon={Link2}
          title="No platform connected yet"
          text="Connect LeetCode, GeeksforGeeks, CodeChef, HackerRank or Codeforces. New solved problems then become notes automatically."
        >
          <Link to="/app/profile" className={buttonStyles()}>
            Connect a platform
          </Link>
        </EmptyState>
      )}
    </>
  );
}
