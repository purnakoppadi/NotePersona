// The top of the dashboard: greeting, today's date, "Sync now", and a line while notes are being written.
import { RefreshCw } from 'lucide-react';
import Button from '@/components/ui/Button';
import PageHeader from '@/components/ui/PageHeader';
import { useAuth } from '@/context/AuthContext';
import { longDate } from '@/utils/dates';

function greeting() {
  const hour = new Date().getHours();
  if (hour < 12) return 'Good morning';
  return hour < 17 ? 'Good afternoon' : 'Good evening';
}

export default function DashboardHeader({ pendingNotes, canSync, isSyncing, onSync }) {
  const { user } = useAuth();
  const firstName = (user?.name || '').split(' ')[0];

  return (
    <>
      <PageHeader title={firstName ? `${greeting()}, ${firstName}` : greeting()} description={longDate(new Date())}>
        {canSync && (
          <Button variant="outline" loading={isSyncing} onClick={onSync}>
            {!isSyncing && <RefreshCw className="size-4" aria-hidden="true" />}
            {isSyncing ? 'Checking...' : 'Sync now'}
          </Button>
        )}
      </PageHeader>

      {pendingNotes > 0 && (
        <p role="status" className="mb-4 flex items-center gap-2.5 text-sm font-semibold text-slow-text">
          <span className="size-2 animate-pulse rounded-full bg-slow" />
          Writing {pendingNotes} {pendingNotes === 1 ? 'note' : 'notes'}...
        </p>
      )}
    </>
  );
}
