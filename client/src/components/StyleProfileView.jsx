import { useEffect, useState } from 'react';
import { Check, Loader2, Save, SlidersHorizontal, Wand2 } from 'lucide-react';
import { CODING_LANGUAGES, STYLES, SUBJECTS } from '../constants/options';
import { cloneStyle, updateProfile } from '../services/api';

const SUBJECT_PLACEHOLDERS = {
  DSA: 'e.g., Always compare brute force vs optimal, avoid recursion where iterative works, highlight off-by-one traps.',
  Aptitude:
    'e.g., Show the fastest ratio/percentage shortcut first, remind me of unit conversions (5/18 vs 18/5), keep steps crisp.',
  'Core CS':
    'e.g., Explain with real OS/DBMS examples, include a 2-line SQL or protocol snippet, and contrast similar terms.',
};

export default function StyleProfileView({ profile, onProfileUpdated }) {
  const [codingLanguage, setCodingLanguage] = useState('Java');
  const [defaultStyle, setDefaultStyle] = useState('cheat_sheet');
  const [styleProfiles, setStyleProfiles] = useState({
    DSA: '',
    Aptitude: '',
    'Core CS': '',
  });
  const [saving, setSaving] = useState(false);
  const [savedNotice, setSavedNotice] = useState(false);
  const [error, setError] = useState('');

  // Style Cloning state
  const [cloneSubject, setCloneSubject] = useState('DSA');
  const [sampleNote, setSampleNote] = useState('');
  const [cloning, setCloning] = useState(false);
  const [cloneNotice, setCloneNotice] = useState('');
  const [cloneError, setCloneError] = useState('');

  useEffect(() => {
    if (!profile) return;
    setCodingLanguage(profile.user?.coding_language || 'Java');
    setDefaultStyle(profile.user?.default_style || 'cheat_sheet');
    setStyleProfiles({
      DSA: profile.style_profiles?.DSA || '',
      Aptitude: profile.style_profiles?.Aptitude || '',
      'Core CS': profile.style_profiles?.['Core CS'] || '',
    });
  }, [profile]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setSaving(true);
    setError('');
    setSavedNotice(false);

    try {
      const updated = await updateProfile({
        coding_language: codingLanguage,
        default_style: defaultStyle,
        style_profiles: styleProfiles,
      });
      onProfileUpdated?.(updated);
      setSavedNotice(true);
      setTimeout(() => setSavedNotice(false), 2500);
    } catch (err) {
      setError(err.message || 'Failed to save profile.');
    } finally {
      setSaving(false);
    }
  };

  const handleCloneStyle = async () => {
    if (!sampleNote.trim()) return;
    setCloning(true);
    setCloneError('');
    setCloneNotice('');

    try {
      const data = await cloneStyle({
        subject: cloneSubject,
        sample_note: sampleNote,
      });
      setStyleProfiles((prev) => ({
        ...prev,
        [cloneSubject]: data.custom_instructions,
      }));
      setCloneNotice(
        `Extracted ${cloneSubject} style rules below — review or tweak, then click "Save Profile".`
      );
    } catch (err) {
      setCloneError(err.message || 'Failed to analyze sample note.');
    } finally {
      setCloning(false);
    }
  };

  return (
    <div className="mx-auto flex max-w-3xl flex-col gap-6">
      {/* Clone My Own Style Card */}
      <section className="flex flex-col gap-4 rounded-2xl border border-[#0F766E]/25 bg-teal-50/50 p-6 shadow-xs dark:border-[#14B8A6]/30 dark:bg-teal-950/20">
        <div className="flex items-start gap-3">
          <div className="rounded-xl bg-teal-100 p-2.5 text-[#0F766E] dark:bg-teal-950/60 dark:text-[#14B8A6]">
            <Wand2 className="h-5 w-5" />
          </div>
          <div>
            <h2 className="text-base font-bold text-[#0F172A] dark:text-[#F1F5F9]">
              Clone My Own Style
            </h2>
            <p className="text-xs text-[#475569] dark:text-[#94A3B8]">
              Paste one rough study note you wrote yourself. AI will extract your personal formatting rules and populate the subject instructions below.
            </p>
          </div>
        </div>

        <div className="grid grid-cols-1 gap-3 sm:grid-cols-3">
          <div>
            <label
              htmlFor="clone-subject"
              className="mb-1.5 block text-xs font-semibold tracking-wider text-[#475569] uppercase dark:text-[#94A3B8]"
            >
              Target Subject
            </label>
            <select
              id="clone-subject"
              value={cloneSubject}
              onChange={(e) => setCloneSubject(e.target.value)}
              className="w-full rounded-xl border border-[#E2E8F0] bg-white px-3 py-2.5 text-sm text-[#0F172A] focus:border-[#0F766E] focus:outline-none dark:border-[#1E293B] dark:bg-[#0B1120] dark:text-[#F1F5F9] dark:focus:border-[#14B8A6]"
            >
              {SUBJECTS.map((subj) => (
                <option key={subj.id} value={subj.id}>
                  {subj.label}
                </option>
              ))}
            </select>
          </div>

          <div className="sm:col-span-2">
            <label
              htmlFor="clone-sample"
              className="mb-1.5 block text-xs font-semibold tracking-wider text-[#475569] uppercase dark:text-[#94A3B8]"
            >
              Your Past Sample Note
            </label>
            <textarea
              id="clone-sample"
              rows={3}
              value={sampleNote}
              onChange={(e) => setSampleNote(e.target.value)}
              placeholder="Paste a short note you wrote in your own words, symbols, or bullet format..."
              className="w-full rounded-xl border border-[#E2E8F0] bg-white px-3.5 py-2.5 text-sm text-[#0F172A] placeholder-slate-400 focus:border-[#0F766E] focus:outline-none dark:border-[#1E293B] dark:bg-[#0B1120] dark:text-[#F1F5F9] dark:placeholder-slate-500 dark:focus:border-[#14B8A6]"
            />
          </div>
        </div>

        {cloneError && (
          <div className="rounded-xl border border-rose-500/30 bg-rose-50 px-4 py-2.5 text-xs text-rose-700 dark:bg-rose-950/30 dark:text-rose-300">
            {cloneError}
          </div>
        )}

        {cloneNotice && (
          <div className="rounded-xl border border-emerald-500/30 bg-emerald-50 px-4 py-2.5 text-xs text-emerald-700 dark:bg-emerald-950/30 dark:text-emerald-300">
            {cloneNotice}
          </div>
        )}

        <div className="flex justify-end">
          <button
            type="button"
            onClick={handleCloneStyle}
            disabled={cloning || !sampleNote.trim()}
            className="inline-flex items-center gap-2 rounded-xl bg-[#0F766E] px-4 py-2 text-xs font-semibold text-white transition hover:bg-[#0D9488] disabled:cursor-not-allowed disabled:opacity-50 dark:bg-[#14B8A6] dark:text-[#0B1120] dark:hover:bg-teal-400"
          >
            {cloning ? (
              <>
                <Loader2 className="h-3.5 w-3.5 animate-spin" />
                Analyzing Style...
              </>
            ) : (
              <>
                <Wand2 className="h-3.5 w-3.5" />
                Analyze &amp; Clone Style
              </>
            )}
          </button>
        </div>
      </section>

      {/* Main Profile Settings Form */}
      <form
        onSubmit={handleSubmit}
        className="flex flex-col gap-6 rounded-2xl border border-[#E2E8F0] bg-white p-6 shadow-xs dark:border-[#1E293B] dark:bg-[#111827]"
      >
        <div className="flex flex-wrap items-start justify-between gap-4 border-b border-[#E2E8F0] pb-4 dark:border-[#1E293B]">
          <div className="flex items-center gap-3">
            <div className="rounded-xl bg-teal-50 p-2.5 text-[#0F766E] dark:bg-teal-950/60 dark:text-[#14B8A6]">
              <SlidersHorizontal className="h-5 w-5" />
            </div>
            <div>
              <h2 className="text-lg font-bold text-[#0F172A] dark:text-[#F1F5F9]">
                Personal Style Profile
              </h2>
              <p className="text-xs text-[#475569] dark:text-[#94A3B8]">
                Defaults automatically pre-fill the Generate studio for each subject.
              </p>
            </div>
          </div>
          {profile?.user?.email && (
            <span className="rounded-full border border-[#E2E8F0] bg-[#F8FAFC] px-3 py-1 text-xs text-[#475569] dark:border-[#1E293B] dark:bg-[#0B1120] dark:text-[#94A3B8]">
              {profile.user.email}
            </span>
          )}
        </div>

        <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
          <div>
            <label
              htmlFor="profile-language"
              className="mb-2 block text-xs font-semibold tracking-wider text-[#475569] uppercase dark:text-[#94A3B8]"
            >
              Default Coding Language
            </label>
            <select
              id="profile-language"
              value={codingLanguage}
              onChange={(e) => setCodingLanguage(e.target.value)}
              className="w-full rounded-xl border border-[#E2E8F0] bg-[#F8FAFC] px-3.5 py-2.5 text-sm text-[#0F172A] focus:border-[#0F766E] focus:outline-none dark:border-[#1E293B] dark:bg-[#0B1120] dark:text-[#F1F5F9] dark:focus:border-[#14B8A6]"
            >
              {CODING_LANGUAGES.map((lang) => (
                <option key={lang} value={lang}>
                  {lang}
                </option>
              ))}
            </select>
          </div>

          <div>
            <label
              htmlFor="profile-style"
              className="mb-2 block text-xs font-semibold tracking-wider text-[#475569] uppercase dark:text-[#94A3B8]"
            >
              Default Learning Style
            </label>
            <select
              id="profile-style"
              value={defaultStyle}
              onChange={(e) => setDefaultStyle(e.target.value)}
              className="w-full rounded-xl border border-[#E2E8F0] bg-[#F8FAFC] px-3.5 py-2.5 text-sm text-[#0F172A] focus:border-[#0F766E] focus:outline-none dark:border-[#1E293B] dark:bg-[#0B1120] dark:text-[#F1F5F9] dark:focus:border-[#14B8A6]"
            >
              {STYLES.map((style) => (
                <option key={style.id} value={style.id}>
                  {style.label} ({style.id})
                </option>
              ))}
            </select>
          </div>
        </div>

        <div className="flex flex-col gap-4">
          <h3 className="text-xs font-semibold tracking-wider text-[#475569] uppercase dark:text-[#94A3B8]">
            Subject-Specific Formatting Rules
          </h3>

          {SUBJECTS.map((subj) => (
            <div key={subj.id}>
              <label
                htmlFor={`rules-${subj.id}`}
                className="mb-1.5 flex items-center justify-between text-sm font-medium text-[#0F172A] dark:text-[#F1F5F9]"
              >
                <span>{subj.label}</span>
                <span className="text-xs text-[#475569] dark:text-[#94A3B8]">
                  {subj.hint}
                </span>
              </label>
              <textarea
                id={`rules-${subj.id}`}
                rows={3}
                value={styleProfiles[subj.id] || ''}
                onChange={(e) =>
                  setStyleProfiles((prev) => ({
                    ...prev,
                    [subj.id]: e.target.value,
                  }))
                }
                placeholder={SUBJECT_PLACEHOLDERS[subj.id]}
                className="w-full rounded-xl border border-[#E2E8F0] bg-[#F8FAFC] px-3.5 py-2.5 text-sm text-[#0F172A] placeholder-slate-400 focus:border-[#0F766E] focus:outline-none dark:border-[#1E293B] dark:bg-[#0B1120] dark:text-[#F1F5F9] dark:placeholder-slate-500 dark:focus:border-[#14B8A6]"
              />
            </div>
          ))}
        </div>

        {error && (
          <div
            role="alert"
            className="rounded-xl border border-rose-500/30 bg-rose-50 px-4 py-3 text-sm text-rose-700 dark:bg-rose-950/30 dark:text-rose-300"
          >
            {error}
          </div>
        )}

        <div className="flex items-center justify-between gap-3">
          {savedNotice ? (
            <span className="inline-flex items-center gap-1.5 text-sm font-medium text-emerald-600 dark:text-emerald-400">
              <Check className="h-4 w-4" />
              Style profile saved!
            </span>
          ) : (
            <span />
          )}

          <button
            type="submit"
            disabled={saving}
            className="inline-flex items-center gap-2 rounded-xl bg-[#0F766E] px-5 py-2.5 text-sm font-semibold text-white shadow-xs transition hover:bg-[#0D9488] disabled:opacity-50 dark:bg-[#14B8A6] dark:text-[#0B1120] dark:hover:bg-teal-400"
          >
            {saving ? (
              <>
                <Loader2 className="h-4 w-4 animate-spin" />
                Saving...
              </>
            ) : (
              <>
                <Save className="h-4 w-4" />
                Save Profile
              </>
            )}
          </button>
        </div>
      </form>
    </div>
  );
}
