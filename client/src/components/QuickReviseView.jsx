import { useEffect, useState } from 'react';
import {
  Calendar,
  CheckCircle2,
  Eye,
  Loader2,
  RefreshCw,
  SkipForward,
  Sparkles,
  Tag,
  Zap,
} from 'lucide-react';
import { CATEGORIES, TIME_WINDOWS } from '../constants/options';
import { fetchRevisionDeck, markNoteRevised } from '../services/api';
import NoteBody from './NoteBody';

export default function QuickReviseView({ initialPreset, onSwitchToGenerate }) {
  const [category, setCategory] = useState(initialPreset?.category ?? '');
  const [days, setDays] = useState(initialPreset?.days ?? null);
  const [reloadKey, setReloadKey] = useState(0);
  const [queue, setQueue] = useState([]);
  const [initialTotal, setInitialTotal] = useState(0);
  const [revisedCount, setRevisedCount] = useState(0);
  const [revealed, setRevealed] = useState(false);
  const [loading, setLoading] = useState(true);
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    if (!initialPreset) return;
    setCategory(initialPreset.category ?? '');
    setDays(initialPreset.days ?? null);
  }, [initialPreset]);

  // Loads a new deck when a filter changes or the user asks for a new deck
  useEffect(() => {
    let active = true; // becomes false if a filter changes before the answer arrives
    setLoading(true);
    setError('');
    setRevealed(false);
    setRevisedCount(0);

    fetchRevisionDeck({ limit: category || days ? 50 : 5, category, days })
      .then((data) => {
        if (!active) return;
        const deckNotes = data.notes || [];
        setQueue(deckNotes);
        setInitialTotal(deckNotes.length);
      })
      .catch((err) => {
        if (active) setError(err.message || 'Failed to load revision deck.');
      })
      .finally(() => {
        if (active) setLoading(false);
      });

    return () => {
      active = false;
    };
  }, [category, days, reloadKey]);

  const loadNewDeck = () => setReloadKey((key) => key + 1);

  const currentCard = queue[0] || null;

  // Spacebar shortcut to reveal the card
  useEffect(() => {
    const handleKeyDown = (event) => {
      if (event.code !== 'Space' || !currentCard || revealed || loading) return;
      const tagName = document.activeElement?.tagName;
      if (
        tagName === 'INPUT' ||
        tagName === 'TEXTAREA' ||
        tagName === 'SELECT' ||
        tagName === 'BUTTON'
      ) {
        return;
      }
      event.preventDefault();
      setRevealed(true);
    };

    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, [currentCard, revealed, loading]);

  const handleMarkRevised = async () => {
    if (!currentCard) return;
    setSubmitting(true);
    setError('');

    try {
      await markNoteRevised(currentCard.id);
      setRevisedCount((prev) => prev + 1);
      setQueue((prev) => prev.slice(1));
      setRevealed(false);
    } catch (err) {
      setError(err.message || 'Failed to mark note as revised.');
    } finally {
      setSubmitting(false);
    }
  };

  const handleSkip = () => {
    if (!currentCard) return;
    setQueue((prev) => prev.slice(1));
    setRevealed(false);
  };

  const progressPercent =
    initialTotal > 0 ? Math.min(100, Math.round((revisedCount / initialTotal) * 100)) : 0;
  const activeWindow = TIME_WINDOWS.find((w) => w.id === days) || TIME_WINDOWS[0];
  const notesName = category ? `${category} notes` : 'notes';

  return (
    <div className="mx-auto flex max-w-4xl flex-col gap-5">
      {/* Top Filter & Progress Bar */}
      <div className="flex flex-col gap-4 rounded-2xl border border-[#E2E8F0] bg-white p-5 shadow-xs dark:border-[#1E293B] dark:bg-[#111827]">
        {/* Time-Window Filter Pills + Category + Refresh */}
        <div className="flex flex-wrap items-center justify-between gap-3">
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
                  onClick={() => setDays(win.id)}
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

          <div className="flex flex-wrap items-center gap-2">
            <select
              aria-label="Category"
              value={category}
              onChange={(e) => setCategory(e.target.value)}
              className="rounded-xl border border-[#E2E8F0] bg-[#F8FAFC] px-3 py-1.5 text-xs font-medium text-[#0F172A] focus:border-[#0F766E] focus:outline-none dark:border-[#1E293B] dark:bg-[#0B1120] dark:text-[#F1F5F9] dark:focus:border-[#14B8A6]"
            >
              <option value="">All Categories</option>
              {CATEGORIES.map((name) => (
                <option key={name} value={name}>
                  {name}
                </option>
              ))}
            </select>

            <button
              type="button"
              onClick={loadNewDeck}
              disabled={loading}
              className="inline-flex items-center gap-1.5 rounded-xl border border-[#E2E8F0] bg-[#F8FAFC] px-3 py-1.5 text-xs font-medium text-[#0F172A] transition hover:border-[#0F766E]/50 disabled:opacity-50 dark:border-[#1E293B] dark:bg-[#0B1120] dark:text-[#F1F5F9] dark:hover:border-[#14B8A6]/50"
            >
              <RefreshCw className={`h-3.5 w-3.5 ${loading ? 'animate-spin' : ''}`} />
              Refresh Deck
            </button>
          </div>
        </div>

        {/* Progress Bar */}
        <div className="space-y-1.5">
          <div className="flex items-center justify-between text-xs">
            <span className="inline-flex items-center gap-1.5 font-medium text-[#0F172A] dark:text-[#F1F5F9]">
              <Zap className="h-3.5 w-3.5 text-amber-500" />
              5-Minute Quick Revision
              {days !== null && (
                <span className="rounded-md bg-teal-50 px-2 py-0.5 text-[11px] font-medium text-[#0F766E] dark:bg-teal-950/60 dark:text-[#14B8A6]">
                  {activeWindow.label}
                </span>
              )}
            </span>
            <span className="font-semibold text-[#0F766E] dark:text-[#14B8A6]">
              {revisedCount} / {initialTotal} revised
            </span>
          </div>
          <div className="h-2 w-full overflow-hidden rounded-full bg-slate-100 ring-1 ring-[#E2E8F0] dark:bg-[#0B1120] dark:ring-[#1E293B]">
            <div
              className="h-full rounded-full bg-gradient-to-r from-[#0F766E] to-emerald-500 transition-all duration-300 dark:from-[#14B8A6] dark:to-emerald-400"
              style={{ width: `${progressPercent}%` }}
            />
          </div>
        </div>
      </div>

      {error && (
        <div className="rounded-xl border border-rose-500/30 bg-rose-50 px-4 py-3 text-sm text-rose-700 dark:bg-rose-950/30 dark:text-rose-300">
          {error}
        </div>
      )}

      {/* Main Flashcard Area */}
      {loading ? (
        <div className="flex min-h-[360px] items-center justify-center gap-2 rounded-2xl border border-[#E2E8F0] bg-white text-sm text-[#475569] dark:border-[#1E293B] dark:bg-[#111827] dark:text-[#94A3B8]">
          <Loader2 className="h-5 w-5 animate-spin text-[#0F766E] dark:text-[#14B8A6]" />
          Building your spaced repetition deck...
        </div>
      ) : initialTotal === 0 ? (
        <div className="flex min-h-[360px] flex-col items-center justify-center gap-3 rounded-2xl border border-dashed border-[#CBD5E1] bg-white/60 p-8 text-center dark:border-[#1E293B] dark:bg-[#111827]/40">
          <div className="rounded-2xl bg-teal-50 p-3 text-[#0F766E] dark:bg-teal-950/50 dark:text-[#14B8A6]">
            <Sparkles className="h-7 w-7" />
          </div>
          <h2 className="text-base font-semibold text-[#0F172A] dark:text-[#F1F5F9]">
            {days !== null
              ? `No ${notesName} saved ${activeWindow.summary}`
              : `No saved ${notesName} to revise`}
          </h2>
          <p className="max-w-md text-sm text-[#475569] dark:text-[#94A3B8]">
            {days !== null
              ? `No ${notesName} saved ${activeWindow.summary}. Try ${days === 7 ? 'Last 30 Days' : 'All Time'} or generate a new note!`
              : 'Generate and save a few study notes first, then come back here for rapid active-recall revision.'}
          </p>
          <div className="mt-1 flex flex-wrap items-center justify-center gap-2">
            {days !== null && (
              <button
                type="button"
                onClick={() => setDays(days === 7 ? 30 : null)}
                className="rounded-xl border border-[#E2E8F0] bg-white px-4 py-2 text-xs font-semibold text-[#0F172A] hover:border-[#0F766E]/50 dark:border-[#1E293B] dark:bg-[#111827] dark:text-[#F1F5F9]"
              >
                {days === 7 ? 'Try Last 30 Days' : 'Show All Time'}
              </button>
            )}
            {onSwitchToGenerate && (
              <button
                type="button"
                onClick={onSwitchToGenerate}
                className="rounded-xl bg-[#0F766E] px-4 py-2 text-xs font-semibold text-white hover:bg-[#0D9488] dark:bg-[#14B8A6] dark:text-[#0B1120] dark:hover:bg-teal-400"
              >
                Go to Generate
              </button>
            )}
          </div>
        </div>
      ) : !currentCard ? (
        <div className="flex min-h-[360px] flex-col items-center justify-center gap-3 rounded-2xl border border-emerald-500/30 bg-emerald-50/70 p-8 text-center dark:bg-emerald-950/15">
          <div className="rounded-2xl bg-emerald-500/15 p-3 text-emerald-600 dark:text-emerald-400">
            <CheckCircle2 className="h-8 w-8" />
          </div>
          <h2 className="text-lg font-bold text-[#0F172A] dark:text-[#F1F5F9]">
            Deck Complete!
          </h2>
          <p className="max-w-md text-sm text-[#475569] dark:text-[#94A3B8]">
            You marked <strong>{revisedCount}</strong> of{' '}
            <strong>{initialTotal}</strong> notes as revised in this session.
          </p>
          <button
            type="button"
            onClick={loadNewDeck}
            className="mt-2 inline-flex items-center gap-2 rounded-xl bg-[#0F766E] px-5 py-2.5 text-sm font-semibold text-white hover:bg-[#0D9488] dark:bg-[#14B8A6] dark:text-[#0B1120] dark:hover:bg-teal-400"
          >
            <RefreshCw className="h-4 w-4" />
            Load Next Deck
          </button>
        </div>
      ) : (
        <div className="flex flex-col gap-4 rounded-2xl border border-[#E2E8F0] bg-white p-6 shadow-xs dark:border-[#1E293B] dark:bg-[#111827]">
          {/* Card Front */}
          <div className="flex flex-col gap-3">
            <div className="flex flex-wrap items-center justify-between gap-2 text-xs">
              <div className="flex flex-wrap items-center gap-2">
                <span className="rounded-full bg-teal-50 px-2.5 py-0.5 font-semibold text-[#0F766E] dark:bg-teal-950/60 dark:text-[#14B8A6]">
                  {currentCard.category}
                </span>
                <span className="rounded-full bg-slate-100 px-2.5 py-0.5 font-medium text-[#475569] dark:bg-slate-800 dark:text-[#94A3B8]">
                  {currentCard.style || 'cheat_sheet'}
                </span>
                {currentCard.generated_json?.pattern_or_topic && (
                  <span className="rounded-full border border-cyan-600/25 bg-cyan-50 px-2.5 py-0.5 font-medium text-cyan-800 dark:border-cyan-500/30 dark:bg-cyan-950/40 dark:text-cyan-300">
                    {currentCard.generated_json.pattern_or_topic}
                  </span>
                )}
              </div>

              <span className="text-[#475569] dark:text-[#94A3B8]">
                {currentCard.last_revised_at
                  ? `Last revised ${new Date(currentCard.last_revised_at).toLocaleDateString()}`
                  : 'Never revised'}
              </span>
            </div>

            <h2 className="text-2xl font-bold text-[#0F172A] dark:text-[#F1F5F9]">
              {currentCard.title}
            </h2>

            {currentCard.tags?.length > 0 && (
              <div className="flex flex-wrap items-center gap-1.5">
                <Tag className="h-3.5 w-3.5 text-[#475569] dark:text-[#94A3B8]" />
                {currentCard.tags.map((tag) => (
                  <span
                    key={tag}
                    className="rounded-md bg-[#F8FAFC] px-2 py-0.5 text-xs text-[#475569] ring-1 ring-[#E2E8F0] dark:bg-[#0B1120] dark:text-[#94A3B8] dark:ring-[#1E293B]"
                  >
                    #{tag}
                  </span>
                ))}
              </div>
            )}
          </div>

          {!revealed ? (
            <div className="mt-4 flex flex-col items-center gap-3 rounded-xl border border-dashed border-[#CBD5E1] bg-[#F8FAFC] p-8 text-center dark:border-[#1E293B] dark:bg-[#0B1120]">
              <p className="text-sm text-[#475569] dark:text-[#94A3B8]">
                Try recalling the intuition, complexity, and edge cases before revealing.
              </p>
              <button
                type="button"
                onClick={() => setRevealed(true)}
                className="inline-flex items-center gap-2 rounded-xl bg-[#0F766E] px-5 py-2.5 text-sm font-semibold text-white shadow-xs transition hover:bg-[#0D9488] dark:bg-[#14B8A6] dark:text-[#0B1120] dark:hover:bg-teal-400"
              >
                <Eye className="h-4 w-4" />
                Reveal Note
              </button>
              <span className="text-[11px] text-[#475569] dark:text-[#94A3B8]">
                Tip: Press{' '}
                <kbd className="rounded border border-[#E2E8F0] bg-white px-1.5 py-0.5 text-[#0F172A] dark:border-[#1E293B] dark:bg-[#111827] dark:text-[#F1F5F9]">
                  Space
                </kbd>{' '}
                to reveal
              </span>
            </div>
          ) : (
            <div className="mt-2 flex flex-col gap-4 border-t border-[#E2E8F0] pt-5 dark:border-[#1E293B]">
              <NoteBody note={currentCard.generated_json} />

              {/* Completion Controls */}
              <div className="flex flex-wrap items-center justify-end gap-3 border-t border-[#E2E8F0] pt-4 dark:border-[#1E293B]">
                <button
                  type="button"
                  onClick={handleSkip}
                  disabled={submitting}
                  className="inline-flex items-center gap-2 rounded-xl border border-[#E2E8F0] bg-[#F8FAFC] px-4 py-2.5 text-sm font-medium text-[#0F172A] transition hover:border-slate-300 disabled:opacity-50 dark:border-[#1E293B] dark:bg-[#0B1120] dark:text-[#F1F5F9] dark:hover:border-slate-700"
                >
                  <SkipForward className="h-4 w-4" />
                  Skip for Now
                </button>

                <button
                  type="button"
                  onClick={handleMarkRevised}
                  disabled={submitting}
                  className="inline-flex items-center gap-2 rounded-xl bg-[#0F766E] px-5 py-2.5 text-sm font-semibold text-white shadow-xs transition hover:bg-[#0D9488] disabled:opacity-50 dark:bg-[#14B8A6] dark:text-[#0B1120] dark:hover:bg-teal-400"
                >
                  {submitting ? (
                    <>
                      <Loader2 className="h-4 w-4 animate-spin" />
                      Saving Progress...
                    </>
                  ) : (
                    <>
                      <CheckCircle2 className="h-4 w-4" />
                      Got It (Mark Revised)
                    </>
                  )}
                </button>
              </div>
            </div>
          )}
        </div>
      )}
    </div>
  );
}
