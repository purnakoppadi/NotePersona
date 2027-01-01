// One coding platform: type a username or paste a profile link, then click Update.
import { cn } from 'cn';
import { Check, ExternalLink, Trash2 } from 'lucide-react';
import Button, { buttonStyles } from '@/components/ui/Button';
import Input from '@/components/ui/Input';
import { timeAgo } from '@/utils/timeAgo';

const MESSAGE_COLORS = { error: 'text-error', warning: 'text-warning-text', success: 'font-semibold text-success' };

export default function PlatformRow({ row, busy, message, onType, onUpdate, onRemove }) {
  const { account, text, isChanged } = row;
  const isConnected = Boolean(account.username);
  // Rows without a username keep the free space, so all inputs have the same width
  const iconButton = cn(buttonStyles('outline', 'icon'), !isConnected && 'hidden sm:invisible sm:inline-flex');

  const handleSubmit = (event) => {
    event.preventDefault();
    onUpdate();
  };

  return (
    <form onSubmit={handleSubmit} className="py-4 first:pt-0">
      <div className="flex flex-wrap items-center gap-2">
        <label htmlFor={account.platform} className="w-full text-sm font-semibold sm:w-32">
          {account.platform_name}
        </label>
        <div className="w-full sm:w-auto sm:flex-1">
          <Input
            id={account.platform}
            value={text}
            onChange={(event) => onType(event.target.value)}
            placeholder="Username or profile link"
            autoComplete="off"
            aria-invalid={message?.type === 'error'}
            aria-describedby={`${account.platform}-status`}
          />
        </div>
        <Button
          type="submit"
          variant={isChanged ? 'primary' : 'outline'}
          loading={busy === account.platform}
          disabled={busy !== '' || !text.trim()}
        >
          Update
        </Button>
        <a
          href={account.profile_url}
          target="_blank"
          rel="noreferrer"
          title="Open my profile"
          aria-label={`Open my ${account.platform_name} profile`}
          className={iconButton}
        >
          <ExternalLink className="size-4" />
        </a>
        <button
          type="button"
          onClick={onRemove}
          disabled={busy !== ''}
          title="Remove"
          aria-label={`Remove ${account.platform_name}`}
          className={iconButton}
        >
          <Trash2 className="size-4" />
        </button>
      </div>

      <div id={`${account.platform}-status`} className="mt-2 text-sm text-muted-foreground sm:pl-34">
        <p>{statusText(account)}</p>
        {account.last_error && !message && <p className="text-error">{account.last_error}</p>}
        {message && (
          <p role="alert" className={cn('flex items-center gap-1.5', MESSAGE_COLORS[message.type])}>
            {message.type === 'success' && <Check className="size-4" aria-hidden="true" />}
            {message.text}
          </p>
        )}
      </div>
    </form>
  );
}

function statusText(account) {
  if (!account.username) return 'Not connected';
  return account.last_synced_at ? `Last checked ${timeAgo(account.last_synced_at)}` : 'Not checked yet';
}
