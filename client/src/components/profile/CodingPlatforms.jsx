// The five coding platforms of the user, one row for each.
import { RefreshCw } from 'lucide-react';
import Button from '@/components/ui/Button';
import ErrorMessage from '@/components/ui/ErrorMessage';
import LoadError from '@/components/ui/LoadError';
import Skeleton from '@/components/ui/Skeleton';
import { useAppData } from '@/context/AppDataContext';
import PlatformRow from './PlatformRow';

export default function CodingPlatforms({ platformRows }) {
  const { platformError, reloadPlatforms } = useAppData();
  const { rows, busy, message, type, update, remove, syncNow } = platformRows;

  if (rows.length === 0) {
    return platformError ? <LoadError message={platformError} onRetry={reloadPlatforms} /> : <Skeleton className="h-80" />;
  }

  return (
    <>
      <div className="divide-y divide-border">
        {rows.map((row) => (
          <PlatformRow
            key={row.account.platform}
            row={row}
            busy={busy}
            message={message?.place === row.account.platform ? message : null}
            onType={(text) => type(row.account.platform, text)}
            onUpdate={() => update(row)}
            onRemove={() => remove(row)}
          />
        ))}
      </div>

      <div className="mt-2 flex flex-wrap items-center justify-between gap-3 border-t border-border pt-5">
        <p className="text-sm text-muted-foreground">Your profile must be public. We never ask for your password.</p>
        {rows.some((row) => row.account.username) && (
          <Button variant="outline" loading={busy === 'sync'} disabled={busy !== ''} onClick={syncNow}>
            {busy !== 'sync' && <RefreshCw className="size-4" aria-hidden="true" />}
            Sync now
          </Button>
        )}
      </div>
      {message?.place === 'sync' && <ErrorMessage className="mt-4">{message.text}</ErrorMessage>}
    </>
  );
}
