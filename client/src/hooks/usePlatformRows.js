// The logic of the platform rows in the Profile: typing a username, Update, Remove and Sync now.
import { useEffect, useState } from 'react';
import { useAppData } from '@/context/AppDataContext';
import { connectPlatform, removePlatform, syncPlatforms } from '@/services/api';

export function usePlatformRows() {
  const { accounts, loadPlatforms } = useAppData();
  const [typed, setTyped] = useState({}); // typed, but not saved yet: { LEETCODE: 'asha' }
  const [busy, setBusy] = useState(''); // '' or 'sync' or the platform that is checked now
  const [message, setMessage] = useState(null); // { place, type, text }. The place is a platform or 'sync'.
  const [, setMinutes] = useState(0);

  // Draws the rows again every minute, so "Checked 25 minutes ago" stays correct
  useEffect(() => {
    const timer = setInterval(() => setMinutes((minutes) => minutes + 1), 60000);
    return () => clearInterval(timer);
  }, []);

  const type = (platform, text) => setTyped((old) => ({ ...old, [platform]: text }));
  const rows = accounts.map((account) => {
    const savedName = account.username || '';
    const text = typed[account.platform] ?? savedName;
    return { account, text, isChanged: text.trim() !== savedName };
  });

  // The action can return a message for the row
  const runAction = async (place, action) => {
    setBusy(place);
    setMessage(null);
    try {
      const answer = await action();
      await loadPlatforms();
      if (answer) setMessage({ place, ...answer });
    } catch (err) {
      setMessage({ place, type: 'error', text: err.message });
    } finally {
      setBusy('');
    }
  };

  // The input shows the saved username again
  const forgetTyped = (platform) => type(platform, undefined);

  const update = ({ account: { platform }, text }) =>
    runAction(platform, async () => {
      const { warning } = await connectPlatform(platform, text);
      forgetTyped(platform);
      return warning ? { type: 'warning', text: warning } : { type: 'success', text: 'Saved' };
    });

  const remove = ({ account: { platform, id } }) =>
    runAction(platform, async () => {
      await removePlatform(id);
      forgetTyped(platform);
    });

  const syncNow = () =>
    runAction('sync', async () => {
      await syncPlatforms();
    });

  return {
    rows,
    busy,
    message,
    hasChanges: rows.some((row) => row.isChanged),
    type,
    update,
    remove,
    syncNow,
  };
}
