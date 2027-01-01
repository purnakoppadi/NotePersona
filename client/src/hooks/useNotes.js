// Loads all notes of the user, and changes, regenerates or deletes one of them.
import { useEffect, useState } from 'react';
import { useAppData } from '@/context/AppDataContext';
import { deleteNote, fetchNotes, regenerateNote, updateNoteCategory } from '@/services/api';

export function useNotes() {
  const { problemsKey, setNoteCount } = useAppData();
  const [notes, setNotes] = useState(null); // null until the first answer arrives
  const [error, setError] = useState('');

  const load = async () => {
    setError('');
    try {
      const data = await fetchNotes();
      setNotes(data.notes || []);
    } catch (err) {
      setError(err.message || 'Your notes could not be loaded.');
    }
  };

  // Loads again when a background note is ready
  useEffect(() => {
    if (problemsKey !== null) load();
  }, [problemsKey]);

  // The number in the menu is always the same as the number of notes here
  useEffect(() => {
    if (notes) setNoteCount(notes.length);
  }, [notes]);

  const replaceNote = (newNote) => {
    setNotes((old) => old.map((note) => (note.id === newNote.id ? newNote : note)));
  };

  const changeCategory = async (id, category) => {
    const data = await updateNoteCategory(id, category);
    replaceNote(data.note);
  };

  const regenerate = async (id, style) => {
    const data = await regenerateNote(id, { style });
    replaceNote(data.note);
  };

  const remove = async (id) => {
    await deleteNote(id);
    setNotes((old) => old.filter((note) => note.id !== id));
  };

  return { notes, error, load, changeCategory, regenerate, remove };
}
