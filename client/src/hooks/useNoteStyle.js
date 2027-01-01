// The logic of "Note style" in the Profile: change, save, and clone the style of an own note.
import { useState } from 'react';
import { useAppData } from '@/context/AppDataContext';
import { cloneStyle, updateProfile } from '@/services/api';

export function useNoteStyle() {
  const { profile, changeProfile } = useAppData();
  const [changes, setChanges] = useState({}); // changed, but not saved yet
  const [busy, setBusy] = useState(''); // '' or 'save' or 'clone'
  const [done, setDone] = useState(''); // the last action that worked: 'save' or 'clone'
  const [error, setError] = useState(null); // { name, text }

  const savedForm = {
    default_style: profile?.user.default_style,
    coding_language: profile?.user.coding_language,
    custom_instructions: profile?.custom_instructions || '',
  };
  const form = { ...savedForm, ...changes };

  const change = (newValues) => {
    setChanges((old) => ({ ...old, ...newValues }));
    setDone('');
  };

  const runAction = async (name, action) => {
    setBusy(name);
    setDone('');
    setError(null);
    try {
      await action();
      setDone(name);
    } catch (err) {
      setError({ name, text: err.message });
    } finally {
      setBusy('');
    }
  };

  return {
    form,
    change,
    busy,
    done,
    error,
    hasChanges: Object.keys(changes).some((name) => changes[name] !== savedForm[name]),
    save: () =>
      runAction('save', async () => {
        changeProfile(await updateProfile(form));
        setChanges({});
      }),
    // Gemini reads the note and writes the rules into the custom instructions. The user saves them later.
    clone: (sampleNote) =>
      runAction('clone', async () => {
        const { custom_instructions } = await cloneStyle({ sample_note: sampleNote });
        change({ custom_instructions });
      }),
  };
}
