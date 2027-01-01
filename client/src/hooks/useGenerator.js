// Everything the Generate page needs. AppDataContext keeps it, so the text, the photo
// and a running request are still there when the user comes back from another page.
import { useState } from 'react';
import { generateNote, generateNoteFromMedia, saveNote } from '@/services/api';

export function useGenerator(onNoteSaved) {
  const [form, setForm] = useState({
    raw_input: '',
    style: 'cheat_sheet',
    coding_language: 'Java',
    custom_instructions: '',
  });
  const [photo, setPhoto] = useState(null);
  const [inputWay, setInputWay] = useState('text'); // 'text', 'voice' or 'photo'
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [result, setResult] = useState(null);
  const [saving, setSaving] = useState(false);
  const [saved, setSaved] = useState(false);
  const [saveError, setSaveError] = useState('');

  const canSubmit = !loading && Boolean(form.raw_input.trim() || photo);

  const changeForm = (change) => setForm((old) => ({ ...old, ...change }));

  // Adds spoken words to the end of the text
  const addWords = (words) => {
    setForm((old) => {
      const space = !old.raw_input || /\s$/.test(old.raw_input) ? '' : ' ';
      return { ...old, raw_input: old.raw_input + space + words };
    });
  };

  // Fills the form with the defaults from the profile
  const applyProfile = (profile) => {
    changeForm({
      style: profile.user.default_style,
      coding_language: profile.user.coding_language,
      custom_instructions: profile.custom_instructions || '',
    });
  };

  const sendForm = () => {
    if (!photo) return generateNote(form);

    const formData = new FormData();
    formData.append('image', photo);
    Object.entries(form).forEach(([name, value]) => formData.append(name, value));
    return generateNoteFromMedia(formData);
  };

  // An old note stays until the new one is ready, so it is not lost if Gemini fails
  const submit = async () => {
    if (!canSubmit) return;
    setLoading(true);
    setError('');
    try {
      const data = await sendForm();
      setResult({ ...data, raw_input: form.raw_input.trim() || `[Extracted from image: ${photo.name}]` });
      setSaved(false);
      setSaveError('');
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const save = async () => {
    setSaving(true);
    setSaveError('');
    try {
      await saveNote({
        style: result.meta.style,
        coding_language: result.meta.coding_language,
        title: result.note.title,
        raw_input: result.raw_input,
        generated_json: result.note,
        tags: result.note.tags || [],
      });
      setSaved(true);
      onNoteSaved();
    } catch (err) {
      setSaveError(err.message);
    } finally {
      setSaving(false);
    }
  };

  return {
    form,
    changeForm,
    addWords,
    applyProfile,
    photo,
    setPhoto,
    inputWay,
    setInputWay,
    canSubmit,
    submit,
    loading,
    error,
    result,
    save,
    saving,
    saved,
    saveError,
  };
}
