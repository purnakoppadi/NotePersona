// The coding platforms of the user, and the problems that were solved there in the last 7 days.
import { useEffect, useState } from 'react';
import { fetchPlatforms, fetchProblems, syncPlatforms } from '@/services/api';

export function usePlatforms() {
  const [accounts, setAccounts] = useState([]); // one row for each coding platform
  const [problems, setProblems] = useState(null); // null until the first answer arrives
  const [platformError, setPlatformError] = useState('');

  const loadPlatforms = async () => {
    const [newAccounts, newProblems] = await Promise.all([fetchPlatforms(), fetchProblems()]);
    setAccounts(newAccounts);
    setProblems(newProblems);
    setPlatformError('');
  };

  // Without an answer the list is empty, because other pages wait for it
  const reloadPlatforms = () =>
    loadPlatforms().catch((err) => {
      setProblems((old) => old || []);
      setPlatformError(err.message);
    });

  // When the app opens: show the saved problems first, and look for new ones once
  useEffect(() => {
    reloadPlatforms();
    syncPlatforms().then(loadPlatforms).catch(() => {});
  }, []);

  // The server also checks every hour, so we look again when the user comes back to this page
  useEffect(() => {
    const reload = () => loadPlatforms().catch(() => {});
    window.addEventListener('focus', reload);
    return () => window.removeEventListener('focus', reload);
  }, []);

  // Notes are written in the background. While one is waiting, we look again every 10 seconds.
  const isWaiting = Boolean(problems?.some((problem) => problem.note_status === 'PENDING'));
  useEffect(() => {
    if (!isWaiting) return undefined;
    const timer = setInterval(() => {
      if (!document.hidden) loadPlatforms().catch(() => {});
    }, 10000);
    return () => clearInterval(timer);
  }, [isWaiting]);

  // This text changes when a problem is new or its note is ready. Then other numbers must be loaded again.
  const problemsKey = problems && problems.map((problem) => problem.id + problem.note_status).join();

  return { accounts, problems: problems || [], problemsKey, platformError, loadPlatforms, reloadPlatforms };
}
