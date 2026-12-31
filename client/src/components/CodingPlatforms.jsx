import { useEffect, useState } from 'react';
import { Link2, RefreshCw } from 'lucide-react';
import { connectPlatform, removePlatform, requestProblemNote, syncPlatforms } from '../services/api';
import PlatformRow from './PlatformRow';
import SolvedProblems from './SolvedProblems';

// Connects public coding profiles, and shows the problems that were solved there.
export default function CodingPlatforms({ accounts, problems, onReload }) {
  const [message, setMessage] = useState(null); // { place, type: 'error' or 'warning', text }
  const [busy, setBusy] = useState(''); // '' or the place of the running action
  const [, setMinutes] = useState(0);

  // The place is the platform of a row, or the name of another action like "sync"
  const runAction = async (place, action) => {
    setBusy(place);
    setMessage(null);
    try {
      const warning = await action();
      if (warning) setMessage({ place, type: 'warning', text: warning });
      await onReload();
    } catch (err) {
      setMessage({ place, type: 'error', text: err.message || 'Something went wrong. Please try again.' });
    } finally {
      setBusy('');
    }
  };

  useEffect(() => {
    runAction('load', async () => {});
    // Draws the rows again every minute, so "Last checked: 25 minutes ago" stays correct
    const timer = setInterval(() => setMinutes((minutes) => minutes + 1), 60000);
    return () => clearInterval(timer);
  }, []);

  const handleUpdate = (platform, profile) =>
    runAction(platform, async () => {
      const data = await connectPlatform(platform, profile);
      return data.warning;
    });
  const handleSync = () => runAction('sync', async () => { await syncPlatforms(); });
  const handleRemove = (id) => runAction('remove', async () => { await removePlatform(id); });
  const handleCreateNote = (id) => runAction('note', async () => { await requestProblemNote(id); });

  const isConnected = accounts.some((account) => account.username);
  const isRowMessage = accounts.some((account) => account.platform === message?.place);

  return (
    <section className="mx-auto mt-6 flex max-w-3xl flex-col gap-5 rounded-2xl border border-[#E2E8F0] bg-white p-6 shadow-xs dark:border-[#1E293B] dark:bg-[#111827]">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div className="flex items-center gap-3">
          <div className="rounded-xl bg-teal-50 p-2.5 text-[#0F766E] dark:bg-teal-950/60 dark:text-[#14B8A6]">
            <Link2 className="h-5 w-5" />
          </div>
          <div>
            <h2 className="text-lg font-bold text-[#0F172A] dark:text-[#F1F5F9]">Coding Platforms</h2>
            <p className="text-xs text-[#475569] dark:text-[#94A3B8]">
              Problems that you solve from the day you connect become notes automatically.
            </p>
          </div>
        </div>
        {isConnected && (
          <button
            type="button"
            onClick={handleSync}
            disabled={busy !== ''}
            className="inline-flex items-center gap-1.5 rounded-lg border border-[#E2E8F0] bg-[#F8FAFC] px-3 py-2 text-xs font-medium text-[#0F172A] transition hover:border-[#0F766E]/50 disabled:opacity-50 dark:border-[#1E293B] dark:bg-[#0B1120] dark:text-[#F1F5F9] dark:hover:border-[#14B8A6]/50"
          >
            <RefreshCw className={`h-3.5 w-3.5 ${busy === 'sync' ? 'animate-spin' : ''}`} />
            Sync now
          </button>
        )}
      </div>

      {message && !isRowMessage && (
        <p role="alert" className="rounded-xl border border-rose-500/30 bg-rose-50 px-4 py-2.5 text-sm text-rose-700 dark:bg-rose-950/30 dark:text-rose-300">
          {message.text}
        </p>
      )}

      <div className="flex flex-col gap-3">
        {accounts.map((account) => (
          <PlatformRow
            key={account.platform}
            account={account}
            message={message?.place === account.platform ? message : null}
            busy={busy}
            onUpdate={handleUpdate}
            onRemove={handleRemove}
          />
        ))}
        <p className="text-xs text-[#475569] dark:text-[#94A3B8]">
          Your profile must be public. We only read your solved problems. We never ask for your password.
        </p>
      </div>

      {isConnected && (
        <SolvedProblems problems={problems} onCreateNote={handleCreateNote} disabled={busy !== ''} />
      )}
    </section>
  );
}
