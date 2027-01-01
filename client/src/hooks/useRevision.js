// The logic of Quick Revise: choose a set of notes, go through the cards, and count the revised ones.
import { useEffect, useState } from 'react';
import { useAppData } from '@/context/AppDataContext';
import { fetchCategories, fetchRevisionDeck, markNoteRevised } from '@/services/api';

export const MAX_CARDS = 50; // the server sends at most 50 notes for one round

export function useRevision() {
  const { revisePreset, setRevisePreset } = useAppData(); // { category, days }, also filled by "Revise This Set"
  const [folders, setFolders] = useState(null); // [{ category, count }] for the chosen days, null while loading
  const [notes, setNotes] = useState(null); // the cards of this round, null on the start screen
  const [index, setIndex] = useState(0); // the card on the screen. After the last card comes the end screen.
  const [isOpen, setIsOpen] = useState(false); // true after "Show answer"
  const [revisedIds, setRevisedIds] = useState([]);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');

  const loadFolders = () => {
    let active = true; // false if the days change before the answer arrives
    setFolders(null);
    setError('');
    fetchCategories({ days: revisePreset.days })
      .then((newFolders) => active && setFolders(newFolders))
      .catch((err) => active && setError(err.message));
    return () => {
      active = false;
    };
  };

  useEffect(loadFolders, [revisePreset.days]);

  // Runs a request with a spinner on the button, and shows the error if it fails
  const runAction = async (action) => {
    setBusy(true);
    setError('');
    try {
      await action();
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  };

  const openCard = (newIndex) => {
    setIndex(newIndex);
    setIsOpen(false);
    setError('');
  };

  const start = () =>
    runAction(async () => {
      const deck = await fetchRevisionDeck({ limit: MAX_CARDS, ...revisePreset });
      setNotes(deck.notes);
      setRevisedIds([]);
      openCard(0);
    });

  const markRevised = () =>
    runAction(async () => {
      const { id } = notes[index];
      await markNoteRevised(id);
      setRevisedIds((old) => [...old, id]);
      openCard(index + 1);
    });

  return {
    set: revisePreset,
    changeSet: (change) => setRevisePreset({ ...revisePreset, ...change }),
    folders,
    loadFolders,
    notes,
    index,
    isOpen,
    toggleAnswer: () => setIsOpen(!isOpen),
    revisedIds,
    busy,
    error,
    start,
    openCard,
    markRevised,
    backToStart: () => setNotes(null),
  };
}
