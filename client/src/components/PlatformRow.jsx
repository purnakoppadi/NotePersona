import { useEffect, useState } from 'react';
import { ExternalLink, Loader2, Trash2 } from 'lucide-react';
import { timeAgo } from '../utils/timeAgo';

const MESSAGE_COLORS = {
  error:
    'border-rose-500/30 bg-rose-50 text-rose-700 dark:bg-rose-950/30 dark:text-rose-300',
  warning:
    'border-amber-500/40 bg-amber-50 text-amber-800 dark:bg-amber-950/30 dark:text-amber-200',
};

const ICON_BUTTON =
  'rounded-lg border border-[#E2E8F0] bg-[#F8FAFC] p-2 text-[#475569] transition hover:border-[#0F766E]/50 hover:text-[#0F172A] disabled:opacity-50 dark:border-[#1E293B] dark:bg-[#0B1120] dark:text-[#94A3B8] dark:hover:border-[#14B8A6]/50 dark:hover:text-[#F1F5F9]';

// One coding platform: type a username or paste a profile link, then click Update.
export default function PlatformRow({ account, message, busy, onUpdate, onRemove }) {
  const [profile, setProfile] = useState('');
  const isConnected = Boolean(account.username);
  const isChecking = busy === account.platform;

  // The input shows the saved username, and it is empty again after a remove
  useEffect(() => {
    setProfile(account.username || '');
  }, [account.username]);

  const handleSubmit = (event) => {
    event.preventDefault();
    onUpdate(account.platform, profile);
  };

  return (
    <form
      onSubmit={handleSubmit}
      className="rounded-xl border border-[#E2E8F0] p-3.5 dark:border-[#1E293B]"
    >
      <div className="flex flex-wrap items-center gap-2">
        <label
          htmlFor={account.platform}
          className="w-full text-sm font-semibold text-[#0F172A] sm:w-32 dark:text-[#F1F5F9]"
        >
          {account.platform_name}
        </label>
        <input
          id={account.platform}
          type="text"
          value={profile}
          onChange={(e) => setProfile(e.target.value)}
          placeholder="Username or profile link"
          autoComplete="off"
          className="w-full min-w-0 rounded-lg border border-[#E2E8F0] bg-[#F8FAFC] px-3 py-2 text-sm text-[#0F172A] placeholder-slate-400 focus:border-[#0F766E] focus:outline-none sm:w-auto sm:flex-1 dark:border-[#1E293B] dark:bg-[#0B1120] dark:text-[#F1F5F9] dark:placeholder-slate-500 dark:focus:border-[#14B8A6]"
        />
        <button
          type="submit"
          disabled={busy !== '' || !profile.trim()}
          className="inline-flex items-center gap-1.5 rounded-lg bg-[#0F766E] px-3.5 py-2 text-xs font-semibold text-white transition hover:bg-[#0D9488] disabled:cursor-not-allowed disabled:opacity-50 dark:bg-[#14B8A6] dark:text-[#0B1120] dark:hover:bg-teal-400"
        >
          {isChecking && <Loader2 className="h-3.5 w-3.5 animate-spin" />}
          {isChecking ? 'Checking...' : 'Update'}
        </button>
        <a
          href={account.profile_url}
          target="_blank"
          rel="noreferrer"
          title="Open my profile"
          aria-label={`Open my ${account.platform_name} profile`}
          className={`${ICON_BUTTON} ${isConnected ? '' : 'pointer-events-none opacity-40'}`}
        >
          <ExternalLink className="h-4 w-4" />
        </a>
        <button
          type="button"
          onClick={() => onRemove(account.id)}
          disabled={busy !== ''}
          title="Remove"
          aria-label={`Remove ${account.platform_name}`}
          className={`${ICON_BUTTON} ${isConnected ? '' : 'invisible'}`}
        >
          <Trash2 className="h-4 w-4" />
        </button>
      </div>

      {isConnected && (
        <p className="mt-2 text-xs text-[#475569] dark:text-[#94A3B8]">
          Last checked: {account.last_synced_at ? timeAgo(account.last_synced_at) : 'not yet'}
        </p>
      )}
      {account.last_error && !message && (
        <p className="mt-1 text-xs font-medium text-rose-600 dark:text-rose-400">{account.last_error}</p>
      )}
      {message && (
        <p role="alert" className={`mt-2 rounded-xl border px-3.5 py-2.5 text-sm ${MESSAGE_COLORS[message.type]}`}>
          {message.text}
        </p>
      )}
    </form>
  );
}
