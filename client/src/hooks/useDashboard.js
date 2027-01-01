// Loads the dashboard, and loads it again every 8 seconds while notes are being written.
import { useEffect, useState } from 'react';
import { useAppData } from '@/context/AppDataContext';
import { fetchDashboard, requestProblemNote, syncPlatforms } from '@/services/api';

export function useDashboard() {
  const { problemsKey, loadPlatforms } = useAppData();
  const [dashboard, setDashboard] = useState(null); // null until the first answer arrives
  const [error, setError] = useState('');
  const [busy, setBusy] = useState(''); // '' or 'sync' or the id of a problem

  const load = async () => {
    try {
      setDashboard(await fetchDashboard());
      setError('');
    } catch (err) {
      setError(err.message || 'The dashboard could not be loaded.');
    }
  };

  // Loads again when a problem is new or its note is ready
  useEffect(() => {
    if (problemsKey !== null) load();
  }, [problemsKey]);

  const isWriting = dashboard?.pending_notes > 0;
  useEffect(() => {
    if (!isWriting) return undefined;
    const timer = setInterval(() => {
      if (!document.hidden) load();
    }, 8000);
    return () => clearInterval(timer);
  }, [isWriting]);

  // Does what a button asks for, and then loads everything again
  const runAction = async (name, action) => {
    setBusy(name);
    try {
      await action();
      await Promise.all([loadPlatforms(), load()]);
    } catch (err) {
      setError(err.message || 'Something went wrong. Please try again.');
    } finally {
      setBusy('');
    }
  };

  return {
    dashboard,
    error,
    busy,
    load,
    syncNow: () => runAction('sync', syncPlatforms),
    createNote: (id) => runAction(id, () => requestProblemNote(id)),
  };
}
