// The first page after login. Every card has its own file in components/dashboard.
import { cn } from 'cn';
import ActivityChart from '@/components/dashboard/ActivityChart';
import ConnectFirst from '@/components/dashboard/ConnectFirst';
import DashboardHeader from '@/components/dashboard/DashboardHeader';
import DashboardNumbers from '@/components/dashboard/DashboardNumbers';
import PlatformStatus from '@/components/dashboard/PlatformStatus';
import RecentProblems from '@/components/dashboard/RecentProblems';
import TopicBars from '@/components/dashboard/TopicBars';
import ErrorMessage from '@/components/ui/ErrorMessage';
import LoadError from '@/components/ui/LoadError';
import PageSkeleton from '@/components/ui/PageSkeleton';
import { useDashboard } from '@/hooks/useDashboard';

// On large screens the left column is twice as wide as the right one
const COLUMNS = 'lg:grid-cols-[minmax(0,2fr)_minmax(0,1fr)]';

export default function DashboardPage() {
  const { dashboard, error, busy, load, syncNow, createNote } = useDashboard();

  if (!dashboard) {
    return error ? <LoadError message={error} onRetry={load} /> : <PageSkeleton />;
  }

  const isConnected = dashboard.platforms.some((platform) => platform.connected);

  return (
    <>
      <DashboardHeader
        pendingNotes={dashboard.pending_notes}
        canSync={isConnected}
        isSyncing={busy === 'sync'}
        onSync={syncNow}
      />
      <ErrorMessage className="mb-4">{error}</ErrorMessage>

      {isConnected ? (
        <div className="flex flex-col gap-4">
          <DashboardNumbers dashboard={dashboard} />
          <div className={cn('grid gap-4', COLUMNS)}>
            <div className="flex min-w-0 flex-col gap-4">
              <ActivityChart activity={dashboard.activity} />
              <RecentProblems problems={dashboard.recent_problems} busy={busy} onCreateNote={createNote} />
            </div>
            <div className="grid content-start gap-4 md:grid-cols-2 lg:grid-cols-1">
              <TopicBars topics={dashboard.topics} />
              <PlatformStatus platforms={dashboard.platforms} />
            </div>
          </div>
        </div>
      ) : (
        <div className={cn('grid gap-4', dashboard.topics.length > 0 && COLUMNS)}>
          <ConnectFirst />
          {dashboard.topics.length > 0 && <TopicBars topics={dashboard.topics} />}
        </div>
      )}
    </>
  );
}
