// Everything the Solved Problems page needs: the problems with their folder, and the buttons.
import { useEffect, useState } from 'react';
import { useAppData } from '@/context/AppDataContext';
import { fetchNotes, requestProblemNote, syncPlatforms } from '@/services/api';

export function useProblems() {
  const { accounts, problems, problemsKey, loadPlatforms } = useAppData();
  const [categories, setCategories] = useState({}); // { 'id of a note': 'Array' }
  const [busy, setBusy] = useState(''); // '' or 'sync' or the id of a problem
  const [error, setError] = useState('');

  // The server sends no category for a problem, but its note has one. All problems here are from the last 7 days.
  useEffect(() => {
    if (!problemsKey) return;
    fetchNotes({ days: 7 })
      .then(({ notes }) => setCategories(Object.fromEntries(notes.map((note) => [note.id, note.category]))))
      .catch(() => {}); // the list is still useful without the category
  }, [problemsKey]);

  // Does what a button asks for, and then loads the list again
  const runAction = async (name, action) => {
    setBusy(name);
    setError('');
    try {
      await action();
      await loadPlatforms();
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy('');
    }
  };

  return {
    isConnected: accounts.some((account) => account.username),
    problems: problems.map((problem) => ({ ...problem, category: categories[problem.note_id] })),
    busy,
    error,
    syncNow: () => runAction('sync', syncPlatforms),
    createNote: (id) => runAction(id, () => requestProblemNote(id)),
  };
}
