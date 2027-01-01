// The five platforms: solved problems and the last check, or a link to connect them.
import { Link } from 'react-router-dom';
import Card, { CardTitle } from '@/components/ui/Card';
import { timeAgo } from '@/utils/timeAgo';

export default function PlatformStatus({ platforms }) {
  return (
    <Card className="pb-2">
      <CardTitle className="mb-1">Platforms</CardTitle>
      <ul className="divide-y divide-border">
        {platforms.map((platform) => (
          <li key={platform.platform} className="flex items-center justify-between gap-3 py-2.5">
            <div className="min-w-0">
              <p className="text-sm font-semibold">{platform.platform_name}</p>
              <p className="truncate text-sm text-muted-foreground">{statusText(platform)}</p>
              {platform.last_error && <p className="text-sm text-error">{platform.last_error}</p>}
            </div>
            {platform.connected ? (
              <p className="shrink-0 text-sm font-semibold">{platform.solved_count} solved</p>
            ) : (
              <Link
                to="/app/profile"
                aria-label={`Connect ${platform.platform_name}`}
                className="shrink-0 text-sm font-semibold text-primary underline-offset-4 hover:underline"
              >
                Connect
              </Link>
            )}
          </li>
        ))}
      </ul>
    </Card>
  );
}

function statusText(platform) {
  if (!platform.connected) return 'Not connected';
  return platform.last_checked_at ? `Checked ${timeAgo(platform.last_checked_at)}` : 'Not checked yet';
}
