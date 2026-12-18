import { useEffect, useState } from 'react';
import {
  BookMarked,
  LogOut,
  SlidersHorizontal,
  Sparkles,
  User,
  Zap,
} from 'lucide-react';
import NoteForm from '../components/NoteForm';
import NotePreview from '../components/NotePreview';
import NotesDashboard from '../components/NotesDashboard';
import QuickReviseView from '../components/QuickReviseView';
import StyleProfileView from '../components/StyleProfileView';
import { useAuth } from '../context/AuthContext';
import { ThemeToggle } from '../context/ThemeContext';
import {
  checkHealth,
  fetchNotes,
  fetchProfile,
  generateNote,
  generateNoteFromMedia,
  saveNote,
} from '../services/api';

const TABS = [
  { id: 'generate', label: 'Generate', icon: Sparkles },
  { id: 'notes', label: 'My Notes', icon: BookMarked },
  { id: 'revise', label: 'Quick Revise', icon: Zap },
  { id: 'profile', label: 'Style Profile', icon: SlidersHorizontal },
];

export default function AppPage() {
  const { user, logout } = useAuth();
  const [activeTab, setActiveTab] = useState('generate');
  const [profile, setProfile] = useState(null);
  const [savedCount, setSavedCount] = useState(0);

  const [form, setForm] = useState({
    raw_input: '',
    subject: 'DSA',
    style: 'cheat_sheet',
    coding_language: 'Java',
    topic: '',
    custom_instructions: '',
  });
  const [imageFile, setImageFile] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [result, setResult] = useState(null);
  const [savingNote, setSavingNote] = useState(false);
  const [savedCurrentNote, setSavedCurrentNote] = useState(false);
  const [revisePreset, setRevisePreset] = useState(null);

  const refreshCount = () => {
    fetchNotes()
      .then((data) => setSavedCount(data.notes?.length || 0))
      .catch(() => {});
  };

  useEffect(() => {
    let active = true;

    checkHealth().catch((err) => {
      if (active) console.warn('Health check unavailable:', err?.message || err);
    });

    fetchProfile()
      .then((data) => {
        if (!active) return;
        setProfile(data);
        setForm((prev) => ({
          ...prev,
          style: data.user?.default_style || prev.style,
          coding_language: data.user?.coding_language || prev.coding_language,
          custom_instructions:
            data.style_profiles?.[prev.subject] ?? prev.custom_instructions,
        }));
      })
      .catch(() => {});

    fetchNotes()
      .then((data) => {
        if (active) setSavedCount(data.notes?.length || 0);
      })
      .catch(() => {});

    return () => {
      active = false;
    };
  }, []);

  const handleFormChange = (patch) => {
    setForm((prev) => {
      const next = { ...prev, ...patch };
      if (patch.subject) {
        next.topic = '';
        if (profile?.style_profiles) {
          next.custom_instructions = profile.style_profiles[patch.subject] || '';
        }
      }
      return next;
    });
  };

  const handleProfileUpdated = (updated) => {
    setProfile(updated);
    setForm((prev) => ({
      ...prev,
      style: updated.user?.default_style || prev.style,
      coding_language: updated.user?.coding_language || prev.coding_language,
      custom_instructions: updated.style_profiles?.[prev.subject] ?? '',
    }));
  };

  const handleSubmit = async (event) => {
    event.preventDefault();
    setError('');
    setLoading(true);
    setSavedCurrentNote(false);

    try {
      let data;
      if (imageFile) {
        const formData = new FormData();
        formData.append('image', imageFile);
        formData.append('raw_input', form.raw_input);
        formData.append('subject', form.subject);
        formData.append('style', form.style);
        if (form.subject === 'DSA') {
          formData.append('coding_language', form.coding_language);
        } else if (form.topic) {
          formData.append('topic', form.topic);
        }
        formData.append('custom_instructions', form.custom_instructions);
        data = await generateNoteFromMedia(formData);
      } else {
        const payload = {
          raw_input: form.raw_input,
          subject: form.subject,
          style: form.style,
          custom_instructions: form.custom_instructions,
          ...(form.subject === 'DSA'
            ? { coding_language: form.coding_language }
            : {
                coding_language: null,
                ...(form.topic ? { topic: form.topic } : {}),
              }),
        };
        data = await generateNote(payload);
      }

      const fallbackRawInput =
        form.raw_input.trim() ||
        (imageFile ? `[Extracted from image: ${imageFile.name}]` : '');
      setResult({ ...data, raw_input: fallbackRawInput });
    } catch (err) {
      setError(err.message || 'Unable to generate study note.');
    } finally {
      setLoading(false);
    }
  };

  const handleSaveCurrentNote = async () => {
    if (!result?.note) return;
    setSavingNote(true);
    setError('');

    try {
      await saveNote({
        subject: result.meta.subject,
        style: result.meta.style,
        coding_language:
          result.meta.subject === 'DSA' ? result.meta.coding_language : null,
        title: result.note.title,
        raw_input: result.raw_input || form.raw_input || '[Image Note]',
        generated_json: result.note,
        tags: result.note.tags || [],
      });
      setSavedCurrentNote(true);
      refreshCount();
    } catch (err) {
      setError(err.message || 'Failed to save note.');
    } finally {
      setSavingNote(false);
    }
  };

  const displayIdentity = user?.name || user?.email || 'Account';

  return (
    <div className="min-h-screen bg-[#F8FAFC] text-[#0F172A] dark:bg-[#0B1120] dark:text-[#F1F5F9]">
      <header className="sticky top-0 z-30 border-b border-[#E2E8F0] bg-[#F8FAFC]/90 backdrop-blur dark:border-[#1E293B] dark:bg-[#0B1120]/90">
        <div className="mx-auto flex max-w-7xl flex-wrap items-center justify-between gap-3 px-4 py-3.5 sm:px-6">
          {/* Left: Brand Mark */}
          <div className="flex items-center gap-2.5">
            <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-[#0F766E] text-white shadow-xs dark:bg-[#14B8A6] dark:text-[#0B1120]">
              <Sparkles className="h-4 w-4" />
            </div>
            <h1 className="text-base font-bold tracking-tight">NotePersona</h1>
          </div>

          {/* Center: Navigation Tabs */}
          <nav className="flex flex-wrap items-center gap-1 rounded-xl border border-[#E2E8F0] bg-white p-1 dark:border-[#1E293B] dark:bg-[#111827]">
            {TABS.map((tab) => {
              const Icon = tab.icon;
              const active = activeTab === tab.id;
              return (
                <button
                  key={tab.id}
                  type="button"
                  onClick={() => setActiveTab(tab.id)}
                  className={`inline-flex items-center gap-1.5 rounded-lg px-3 py-1.5 text-xs font-semibold transition ${
                    active
                      ? 'bg-[#0F766E] text-white shadow-xs dark:bg-[#14B8A6] dark:text-[#0B1120]'
                      : 'text-[#475569] hover:text-[#0F172A] dark:text-[#94A3B8] dark:hover:text-[#F1F5F9]'
                  }`}
                >
                  <Icon className="h-3.5 w-3.5" />
                  {tab.label}
                  {tab.id === 'notes' && (
                    <span
                      className={`rounded-full px-1.5 py-0.5 text-[10px] ${
                        active
                          ? 'bg-white/20 text-white dark:bg-[#0B1120]/20 dark:text-[#0B1120]'
                          : 'bg-slate-100 text-[#475569] dark:bg-slate-800 dark:text-[#94A3B8]'
                      }`}
                    >
                      {savedCount}
                    </span>
                  )}
                </button>
              );
            })}
          </nav>

          {/* Right: Theme Toggle, User Pill & Logout */}
          <div className="flex items-center gap-2 text-xs">
            <ThemeToggle />

            <div
              title={user?.email || displayIdentity}
              className="hidden items-center gap-1.5 rounded-lg border border-[#E2E8F0] bg-white px-2.5 py-1.5 text-xs font-medium text-[#0F172A] sm:inline-flex dark:border-[#1E293B] dark:bg-[#111827] dark:text-[#F1F5F9]"
            >
              <User className="h-3.5 w-3.5 text-[#0F766E] dark:text-[#14B8A6]" />
              <span className="max-w-[140px] truncate">{displayIdentity}</span>
            </div>

            <button
              type="button"
              onClick={() => logout('/login')}
              title="Log out"
              className="inline-flex h-9 items-center gap-1.5 rounded-lg border border-[#E2E8F0] bg-white px-3 text-xs font-medium text-[#475569] transition hover:border-rose-300 hover:text-rose-600 dark:border-[#1E293B] dark:bg-[#111827] dark:text-[#94A3B8] dark:hover:border-rose-500/40 dark:hover:text-rose-300"
            >
              <LogOut className="h-3.5 w-3.5" />
              <span className="hidden sm:inline">Logout</span>
            </button>
          </div>
        </div>
      </header>

      <main className="mx-auto max-w-7xl px-4 py-6 sm:px-6">
        {activeTab === 'generate' && (
          <div className="grid grid-cols-1 gap-6 lg:grid-cols-12">
            <section className="lg:col-span-5">
              <NoteForm
                form={form}
                onChange={handleFormChange}
                imageFile={imageFile}
                onImageChange={setImageFile}
                onSubmit={handleSubmit}
                loading={loading}
                error={error}
              />
            </section>

            <section className="lg:col-span-7">
              <NotePreview
                result={result}
                loading={loading}
                onSave={result ? handleSaveCurrentNote : undefined}
                saving={savingNote}
                saved={savedCurrentNote}
              />
            </section>
          </div>
        )}

        {activeTab === 'notes' && (
          <NotesDashboard
            onNotesChanged={refreshCount}
            onSwitchToGenerate={() => setActiveTab('generate')}
            onReviseSet={({ subject, days }) => {
              setRevisePreset({ subject, days, key: Date.now() });
              setActiveTab('revise');
            }}
          />
        )}

        {activeTab === 'revise' && (
          <QuickReviseView
            initialPreset={revisePreset}
            onSwitchToGenerate={() => setActiveTab('generate')}
          />
        )}

        {activeTab === 'profile' && (
          <StyleProfileView
            profile={profile}
            onProfileUpdated={handleProfileUpdated}
          />
        )}
      </main>
    </div>
  );
}
