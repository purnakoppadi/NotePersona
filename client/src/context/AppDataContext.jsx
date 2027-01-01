// Data that several pages need. It stays when the user switches pages,
// so the text in Generate and a running request are not lost.
import { createContext, useContext, useEffect, useState } from 'react';
import { useGenerator } from '@/hooks/useGenerator';
import { usePlatforms } from '@/hooks/usePlatforms';
import { fetchCategories, fetchProfile } from '@/services/api';

const AppDataContext = createContext(null);

export function AppDataProvider({ children }) {
  const [profile, setProfile] = useState(null);
  const [profileError, setProfileError] = useState('');
  const [noteCount, setNoteCount] = useState(0);
  const [revisePreset, setRevisePreset] = useState({ category: null, days: null }); // the set for Quick Revise

  const loadNoteCount = () => {
    fetchCategories()
      .then((folders) => setNoteCount(folders.reduce((total, folder) => total + folder.count, 0)))
      .catch(() => {});
  };

  const generator = useGenerator(loadNoteCount);
  const platforms = usePlatforms();

  const changeProfile = (newProfile) => {
    setProfile(newProfile);
    generator.applyProfile(newProfile);
  };

  const loadProfile = () => {
    setProfileError('');
    fetchProfile()
      .then(changeProfile)
      .catch((err) => setProfileError(err.message));
  };

  useEffect(loadProfile, []);

  // The number next to "My Notes" is loaded again when a background note is ready
  useEffect(() => {
    if (platforms.problemsKey !== null) loadNoteCount();
  }, [platforms.problemsKey]);

  return (
    <AppDataContext.Provider
      value={{
        profile,
        profileError,
        loadProfile,
        changeProfile,
        noteCount,
        setNoteCount,
        revisePreset,
        setRevisePreset,
        generator,
        ...platforms,
      }}
    >
      {children}
    </AppDataContext.Provider>
  );
}

export function useAppData() {
  const data = useContext(AppDataContext);
  if (!data) {
    throw new Error('useAppData must be used within an AppDataProvider');
  }
  return data;
}
