import { useEffect, useState } from 'react';
import {
  ArrowLeft,
  ArrowRight,
  BookMarked,
  Calendar,
  Clock,
  Loader2,
  Search,
  Tag,
  X,
  Zap,
} from 'lucide-react';
import { SUBJECTS, TIME_WINDOWS } from '../constants/options';
import { deleteNote, fetchNotes, regenerateNote } from '../services/api';
import NotePreview from './NotePreview';

const FILTER_SUBJECTS = ['All', ...SUBJECTS.map((s) => s.id)];

export default function NotesDashboard({
  onNotesChanged,
  onSwitchToGenerate,
  onReviseSet,
}) {
  const [subject, setSubject] = useState('All');
  const [days, setDays] = useState(null);
  const [selectedTag, setSelectedTag] = useState('');
  const [search, setSearch] = useState('');
  const [notes, setNotes] = useState([]);
  const [availableTags, setAvailableTags] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  const [selectedNote, setSelectedNote] = useState(null);
  const [regenerating, setRegenerating] = useState(false);
  const [deleting, setDeleting] = useState(false);

  const loadNotes = async (filters = { subject, days, tag: selectedTag, search }) => {
    setLoading(true);
    setError('');
    try {
      const data = await fetchNotes(filters);
      setNotes(data.notes || []);
      setAvailableTags(data.available_tags || []);
    } catch (err) {
      setError(err.message || 'Failed to load saved notes.');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    const timer = setTimeout(() => {
      loadNotes({ subject, days, tag: selectedTag, search });
    }, 180);
    return () => clearTimeout(timer);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [subject, days, selectedTag, search]);

  const handleRegenerate = async (newStyle) => {
    if (!selectedNote) return;
    setRegenerating(true);
    setError('');
    try {
      const res = await regenerateNote(selectedNote.id, { style: newStyle });
      const updated = res.note;
      setSelectedNote(updated);
      setNotes((prev) => prev.map((n) => (n.id === updated.id ? updated : n)));
      onNotesChanged?.();
    } catch (err) {
      setError(err.message || 'Failed to regenerate note.');
    } finally {
      setRegenerating(false);
    }
  };

  const handleDelete = async () => {
    if (!selectedNote) return;
    setDeleting(true);
    setError('');
    try {
      await deleteNote(selectedNote.id);
      const deletedId = selectedNote.id;
      setSelectedNote(null);
      setNotes((prev) => prev.filter((n) => n.id !== deletedId));
      onNotesChanged?.();
    } catch (err) {
      setError(err.message || 'Failed to delete note.');
    } finally {
      setDeleting(false);
    }
  };

  if (selectedNote) {
    const previewResult = {
      note: selectedNote.generated_json,
      meta: {
        subject: selectedNote.subject,
        style: selectedNote.style || 'cheat_sheet',
        coding_language:
          selectedNote.subject === 'DSA'
            ? selectedNote.coding_language || 'Java'
            : null,
      },
    };

    return (
      <div className="flex flex-col gap-4">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <button
            type="button"
            onClick={() => setSelectedNote(null)}
            className="inline-flex items-center gap-2 rounded-xl border border-[#E2E8F0] bg-white px-3.5 py-2 text-sm font-medium text-[#0F172A] transition hover:border-[#0F766E]/50 dark:border-[#1E293B] dark:bg-[#111827] dark:text-[#F1F5F9] dark:hover:border-[#14B8A6]/50"
          >
            <ArrowLeft className="h-4 w-4" />
            Back to My Notes
          </button>

          <span className="inline-flex items-center gap-1.5 text-xs text-[#475569] dark:text-[#94A3B8]">
            <Clock className="h-3.5 w-3.5" />
            Saved {new Date(selectedNote.created_at).toLocaleString()}
          </span>
        </div>

        {error && (
          <div className="rounded-xl border border-rose-500/30 bg-rose-50 px-4 py-3 text-sm text-rose-700 dark:bg-rose-950/30 dark:text-rose-300">
            {error}
          </div>
        )}

        <NotePreview
          result={previewResult}
          loading={false}
          onRegenerate={handleRegenerate}
          regenerating={regenerating}
          onDelete={handleDelete}
          deleting={deleting}
        />
      </div>
    );
  }

  const activeWindow = TIME_WINDOWS.find((w) => w.id === days) || TIME_WINDOWS[0];

  return (
    <div className="flex flex-col gap-5">
      {/* Filter Toolbar */}
      <div className="flex flex-col gap-4 rounded-2xl border border-[#E2E8F0] bg-white p-5 shadow-xs dark:border-[#1E293B] dark:bg-[#111827]">
        <div className="flex flex-col gap-3 md:flex-row md:items-center md:justify-between">
          {/* Subject Pills */}
          <div className="flex flex-wrap items-center gap-2">
            {FILTER_SUBJECTS.map((subj) => {
              const active = subject === subj;
              return (
                <button
                  key={subj}
                  type="button"
                  onClick={() => {
                    setSubject(subj);
                    setSelectedTag('');
                  }}
                  className={`rounded-full px-3.5 py-1.5 text-xs font-semibold transition ${
                    active
                      ? 'bg-[#0F766E] text-white shadow-xs dark:bg-[#14B8A6] dark:text-[#0B1120]'
                      : 'border border-[#E2E8F0] bg-[#F8FAFC] text-[#475569] hover:border-slate-300 hover:text-[#0F172A] dark:border-[#1E293B] dark:bg-[#0B1120] dark:text-[#94A3B8] dark:hover:border-slate-700 dark:hover:text-[#F1F5F9]'
                  }`}
                >
                  {subj}
                </button>
              );
            })}
          </div>

          {/* Search Input */}
          <div className="relative w-full md:w-72">
            <Search className="pointer-events-none absolute top-1/2 left-3 h-4 w-4 -translate-y-1/2 text-[#475569] dark:text-[#94A3B8]" />
            <input
              type="text"
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              placeholder="Search title or pattern..."
              className="w-full rounded-xl border border-[#E2E8F0] bg-[#F8FAFC] py-2 pr-8 pl-9 text-sm text-[#0F172A] placeholder-slate-400 focus:border-[#0F766E] focus:outline-none dark:border-[#1E293B] dark:bg-[#0B1120] dark:text-[#F1F5F9] dark:placeholder-slate-500 dark:focus:border-[#14B8A6]"
            />
            {search && (
              <button
                type="button"
                aria-label="Clear search"
                onClick={() => setSearch('')}
                className="absolute top-1/2 right-2.5 -translate-y-1/2 text-[#475569] hover:text-[#0F172A] dark:text-[#94A3B8] dark:hover:text-[#F1F5F9]"
              >
                <X className="h-3.5 w-3.5" />
              </button>
            )}
          </div>
        </div>

        {/* Time-Window Pills + Summary & Revise CTA */}
        <div className="flex flex-wrap items-center justify-between gap-3 border-t border-[#E2E8F0] pt-3 dark:border-[#1E293B]">
          <div className="flex flex-wrap items-center gap-2">
            <span className="inline-flex items-center gap-1.5 text-xs font-medium text-[#475569] dark:text-[#94A3B8]">
              <Calendar className="h-3.5 w-3.5 text-[#0F766E] dark:text-[#14B8A6]" />
              Practiced:
            </span>
            {TIME_WINDOWS.map((win) => {
              const active = days === win.id;
              return (
                <button
                  key={String(win.id)}
                  type="button"
                  onClick={() => {
                    setDays(win.id);
                    setSelectedTag('');
                  }}
                  className={`rounded-full px-3 py-1 text-xs font-medium transition ${
                    active
                      ? 'border border-[#0F766E] bg-teal-50 font-semibold text-[#0F766E] dark:border-[#14B8A6] dark:bg-teal-950/60 dark:text-[#14B8A6]'
                      : 'border border-[#E2E8F0] bg-[#F8FAFC] text-[#475569] hover:border-slate-300 hover:text-[#0F172A] dark:border-[#1E293B] dark:bg-[#0B1120] dark:text-[#94A3B8] dark:hover:border-slate-700 dark:hover:text-[#F1F5F9]'
                  }`}
                >
                  {win.label}
                </button>
              );
            })}
          </div>

          <div className="flex flex-wrap items-center gap-3">
            {!loading && (
              <span className="text-xs text-[#475569] dark:text-[#94A3B8]">
                Showing{' '}
                <strong className="font-semibold text-[#0F172A] dark:text-[#F1F5F9]">
                  {notes.length}
                </strong>{' '}
                {notes.length === 1 ? 'note' : 'notes'} practiced{' '}
                {activeWindow.summary}
              </span>
            )}

            {onReviseSet && !loading && notes.length > 0 && (
              <button
                type="button"
                onClick={() => onReviseSet({ subject, days })}
                className="inline-flex items-center gap-1.5 rounded-lg bg-[#0F766E] px-3 py-1.5 text-xs font-semibold text-white transition hover:bg-[#0D9488] dark:bg-[#14B8A6] dark:text-[#0B1120] dark:hover:bg-teal-400"
              >
                <Zap className="h-3.5 w-3.5" />
                Revise This Set
                <ArrowRight className="h-3.5 w-3.5" />
              </button>
            )}
          </div>
        </div>

        {/* Tag Filters */}
        {availableTags.length > 0 && (
          <div className="flex flex-wrap items-center gap-1.5 border-t border-[#E2E8F0] pt-3 dark:border-[#1E293B]">
            <Tag className="mr-1 h-3.5 w-3.5 text-[#475569] dark:text-[#94A3B8]" />
            {availableTags.map((tag) => {
              const active = selectedTag === tag;
              return (
                <button
                  key={tag}
                  type="button"
                  onClick={() => setSelectedTag(active ? '' : tag)}
                  className={`rounded-md px-2.5 py-1 text-xs font-medium transition ${
                    active
                      ? 'bg-teal-50 text-[#0F766E] ring-1 ring-[#0F766E]/40 dark:bg-teal-950/60 dark:text-[#14B8A6] dark:ring-[#14B8A6]/40'
                      : 'bg-[#F8FAFC] text-[#475569] ring-1 ring-[#E2E8F0] hover:text-[#0F172A] dark:bg-[#0B1120] dark:text-[#94A3B8] dark:ring-[#1E293B] dark:hover:text-[#F1F5F9]'
                  }`}
                >
                  #{tag}
                </button>
              );
            })}
          </div>
        )}
      </div>

      {error && (
        <div className="rounded-xl border border-rose-500/30 bg-rose-50 px-4 py-3 text-sm text-rose-700 dark:bg-rose-950/30 dark:text-rose-300">
          {error}
        </div>
      )}

      {/* Notes Grid */}
      {loading ? (
        <div className="flex min-h-[280px] items-center justify-center gap-2 rounded-2xl border border-[#E2E8F0] bg-white text-sm text-[#475569] dark:border-[#1E293B] dark:bg-[#111827] dark:text-[#94A3B8]">
          <Loader2 className="h-5 w-5 animate-spin text-[#0F766E] dark:text-[#14B8A6]" />
          Loading saved notes...
        </div>
      ) : notes.length === 0 ? (
        <div className="flex min-h-[300px] flex-col items-center justify-center gap-3 rounded-2xl border border-dashed border-[#CBD5E1] bg-white/60 p-8 text-center dark:border-[#1E293B] dark:bg-[#111827]/40">
          <div className="rounded-2xl bg-teal-50 p-3 text-[#0F766E] dark:bg-teal-950/50 dark:text-[#14B8A6]">
            <BookMarked className="h-7 w-7" />
          </div>
          <h2 className="text-base font-semibold text-[#0F172A] dark:text-[#F1F5F9]">
            No saved notes found
          </h2>
          <p className="max-w-md text-sm text-[#475569] dark:text-[#94A3B8]">
            {search || selectedTag || subject !== 'All' || days !== null
              ? 'Try clearing your search, subject, tag, or time-window filters.'
              : 'Generate a study note in the Generate tab and click "Save Note" to build your revision library.'}
          </p>
          {onSwitchToGenerate && !search && !selectedTag && subject === 'All' && days === null && (
            <button
              type="button"
              onClick={onSwitchToGenerate}
              className="mt-1 rounded-xl bg-[#0F766E] px-4 py-2 text-xs font-semibold text-white hover:bg-[#0D9488] dark:bg-[#14B8A6] dark:text-[#0B1120] dark:hover:bg-teal-400"
            >
              Go to Generate
            </button>
          )}
        </div>
      ) : (
        <div className="grid grid-cols-1 gap-4 md:grid-cols-2 lg:grid-cols-3">
          {notes.map((item) => (
            <button
              key={item.id}
              type="button"
              onClick={() => setSelectedNote(item)}
              className="flex flex-col items-start justify-between gap-3 rounded-2xl border border-[#E2E8F0] bg-white p-5 text-left shadow-xs transition hover:border-[#0F766E]/60 dark:border-[#1E293B] dark:bg-[#111827] dark:hover:border-[#14B8A6]/60"
            >
              <div className="w-full space-y-2.5">
                <div className="flex flex-wrap items-center justify-between gap-2 text-xs">
                  <span className="rounded-full bg-teal-50 px-2.5 py-0.5 font-semibold text-[#0F766E] dark:bg-teal-950/60 dark:text-[#14B8A6]">
                    {item.subject}
                  </span>
                  <span className="rounded-full bg-slate-100 px-2 py-0.5 text-[#475569] dark:bg-slate-800 dark:text-[#94A3B8]">
                    {item.style || 'cheat_sheet'}
                  </span>
                </div>

                <h3 className="line-clamp-2 text-base font-bold text-[#0F172A] dark:text-[#F1F5F9]">
                  {item.title}
                </h3>

                {item.generated_json?.pattern_or_topic && (
                  <p className="text-xs font-medium text-cyan-700 dark:text-cyan-300">
                    {item.generated_json.pattern_or_topic}
                  </p>
                )}

                <p className="line-clamp-2 text-xs leading-relaxed text-[#475569] dark:text-[#94A3B8]">
                  {item.generated_json?.core_intuition}
                </p>
              </div>

              <div className="flex w-full flex-col gap-2 border-t border-[#E2E8F0] pt-3 dark:border-[#1E293B]">
                {item.tags?.length > 0 && (
                  <div className="flex flex-wrap gap-1">
                    {item.tags.slice(0, 4).map((tag) => (
                      <span
                        key={tag}
                        className="rounded bg-[#F8FAFC] px-1.5 py-0.5 text-[11px] text-[#475569] ring-1 ring-[#E2E8F0] dark:bg-[#0B1120] dark:text-[#94A3B8] dark:ring-[#1E293B]"
                      >
                        #{tag}
                      </span>
                    ))}
                  </div>
                )}
                <span className="text-[11px] text-[#475569] dark:text-[#94A3B8]">
                  {new Date(item.created_at).toLocaleDateString()}
                </span>
              </div>
            </button>
          ))}
        </div>
      )}
    </div>
  );
}
