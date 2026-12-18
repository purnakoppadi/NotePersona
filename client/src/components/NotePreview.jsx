import { useEffect, useState } from 'react';
import {
  AlertTriangle,
  BookmarkCheck,
  BookmarkPlus,
  BookOpenCheck,
  Check,
  Code2,
  Compass,
  Copy,
  Gauge,
  GitBranch,
  Lightbulb,
  Loader2,
  RefreshCw,
  Tag,
  Trash2,
} from 'lucide-react';
import {
  STYLES,
  getSubjectCardLabels,
  shouldShowComplexity,
} from '../constants/options';

function cleanBulletText(text) {
  if (typeof text !== 'string') return '';
  return text.replace(/^\s*(?:[-*•]+)\s+/, '').trim();
}

function formatMultilineText(text) {
  if (typeof text !== 'string') return '';
  return text
    .replace(/\r\n/g, '\n')
    .replace(/\s+-\s+(?=[A-Z0-9`(*\[])/g, '\n• ')
    .replace(/^\s*[-*]\s+/gm, '• ')
    .trim();
}

function noteToMarkdown(note, meta) {
  const labels = getSubjectCardLabels(meta?.subject);
  const showComplexity = shouldShowComplexity(meta?.subject, note.time_space_complexity);
  const lines = [`# ${note.title}`, ''];
  lines.push(`**Pattern / Topic:** ${note.pattern_or_topic}`);
  if (meta) {
    const metaParts = [
      `**Subject:** ${meta.subject}`,
      `**Style:** ${meta.style}`,
    ];
    if (meta.subject === 'DSA' && meta.coding_language) {
      metaParts.push(`**Language:** ${meta.coding_language}`);
    }
    lines.push(metaParts.join(' | '));
  }
  if (note.tags?.length) {
    lines.push(`**Tags:** ${note.tags.map((t) => `#${t}`).join(', ')}`);
  }
  lines.push(
    '',
    `## ${labels.intuition}`,
    note.core_intuition,
    '',
    `## ${labels.approach}`,
    note.key_formula_or_approach,
    ''
  );

  if (showComplexity) {
    lines.push(`## ${labels.complexity}`, note.time_space_complexity, '');
  }

  if (note.edge_cases_or_traps?.length) {
    lines.push(`## ${labels.traps}`);
    for (const trap of note.edge_cases_or_traps) {
      lines.push(`- ${cleanBulletText(trap)}`);
    }
    lines.push('');
  }

  if (note.code_or_example) {
    lines.push(`## ${labels.example}`, '```', note.code_or_example, '```', '');
  }

  if (note.mermaid_diagram) {
    lines.push('## Visual Flow (Mermaid)', '```mermaid', note.mermaid_diagram, '```');
  }

  return lines.join('\n');
}

export default function NotePreview({
  result,
  loading,
  onSave,
  saving = false,
  saved = false,
  onRegenerate,
  regenerating = false,
  onDelete,
  deleting = false,
}) {
  const [copiedMd, setCopiedMd] = useState(false);
  const [copiedCode, setCopiedCode] = useState(false);
  const [targetStyle, setTargetStyle] = useState('visual');

  useEffect(() => {
    if (result?.meta?.style) {
      const alt = STYLES.find((s) => s.id !== result.meta.style)?.id || 'visual';
      setTargetStyle(alt);
    }
  }, [result?.meta?.style, result?.note?.title]);

  if (loading) {
    return (
      <div className="flex min-h-[520px] flex-col items-center justify-center gap-3 rounded-2xl border border-[#E2E8F0] bg-white p-8 text-center dark:border-[#1E293B] dark:bg-[#111827]">
        <div className="h-10 w-10 animate-spin rounded-full border-2 border-[#0F766E] border-t-transparent dark:border-[#14B8A6] dark:border-t-transparent" />
        <p className="text-sm font-medium text-[#0F172A] dark:text-[#F1F5F9]">
          Structuring your study note...
        </p>
        <p className="max-w-sm text-xs text-[#475569] dark:text-[#94A3B8]">
          Applying your selected style rules and generating structured JSON cards.
        </p>
      </div>
    );
  }

  if (!result) {
    return (
      <div className="flex min-h-[520px] flex-col items-center justify-center gap-3 rounded-2xl border border-dashed border-[#CBD5E1] bg-white/60 p-8 text-center dark:border-[#1E293B] dark:bg-[#111827]/40">
        <div className="rounded-2xl bg-teal-50 p-3 text-[#0F766E] dark:bg-teal-950/50 dark:text-[#14B8A6]">
          <BookOpenCheck className="h-7 w-7" />
        </div>
        <h2 className="text-base font-semibold text-[#0F172A] dark:text-[#F1F5F9]">
          Structured Note Cards
        </h2>
        <p className="max-w-md text-sm text-[#475569] dark:text-[#94A3B8]">
          Type, dictate by voice, or upload a screenshot on the left, then click{' '}
          <strong>Generate Note</strong> to inspect the structured output.
        </p>
      </div>
    );
  }

  const { note, meta } = result;
  const labels = getSubjectCardLabels(meta?.subject);
  const showComplexity = shouldShowComplexity(meta?.subject, note.time_space_complexity);

  const copyText = async (text, setter) => {
    try {
      await navigator.clipboard.writeText(text);
      setter(true);
      setTimeout(() => setter(false), 1800);
    } catch {
      // Clipboard API may be unavailable in restricted contexts
    }
  };

  return (
    <div className="flex flex-col gap-4">
      {/* Card 1: Title, Pattern/Topic, Tags & Actions */}
      <section className="rounded-2xl border border-[#E2E8F0] bg-white p-5 shadow-xs dark:border-[#1E293B] dark:bg-[#111827]">
        <div className="flex flex-wrap items-start justify-between gap-3">
          <div className="space-y-2">
            <div className="flex flex-wrap items-center gap-2 text-xs">
              <span className="rounded-full bg-teal-50 px-2.5 py-0.5 font-semibold text-[#0F766E] dark:bg-teal-950/60 dark:text-[#14B8A6]">
                {meta.subject}
              </span>
              <span className="rounded-full bg-slate-100 px-2.5 py-0.5 font-medium text-[#475569] dark:bg-slate-800 dark:text-[#94A3B8]">
                {meta.style}
              </span>
              {meta.subject === 'DSA' && meta.coding_language && (
                <span className="rounded-full bg-emerald-50 px-2.5 py-0.5 font-medium text-emerald-700 dark:bg-emerald-950/50 dark:text-emerald-300">
                  {meta.coding_language}
                </span>
              )}
              {note.pattern_or_topic && (
                <span className="rounded-full border border-cyan-600/25 bg-cyan-50 px-2.5 py-0.5 font-medium text-cyan-800 dark:border-cyan-500/30 dark:bg-cyan-950/40 dark:text-cyan-300">
                  {note.pattern_or_topic}
                </span>
              )}
            </div>
            <h2 className="text-xl font-bold text-[#0F172A] dark:text-[#F1F5F9]">
              {note.title}
            </h2>
          </div>

          <div className="flex flex-wrap items-center gap-2">
            {onSave && (
              <button
                type="button"
                onClick={onSave}
                disabled={saving || saved}
                className={`inline-flex items-center gap-1.5 rounded-xl px-3 py-1.5 text-xs font-semibold transition ${
                  saved
                    ? 'border border-emerald-500/40 bg-emerald-50 text-emerald-700 dark:bg-emerald-950/40 dark:text-emerald-300'
                    : 'bg-[#0F766E] text-white hover:bg-[#0D9488] disabled:opacity-60 dark:bg-[#14B8A6] dark:text-[#0B1120] dark:hover:bg-teal-400'
                }`}
              >
                {saving ? (
                  <>
                    <Loader2 className="h-3.5 w-3.5 animate-spin" />
                    Saving...
                  </>
                ) : saved ? (
                  <>
                    <BookmarkCheck className="h-3.5 w-3.5" />
                    Saved
                  </>
                ) : (
                  <>
                    <BookmarkPlus className="h-3.5 w-3.5" />
                    Save Note
                  </>
                )}
              </button>
            )}

            <button
              type="button"
              onClick={() => copyText(noteToMarkdown(note, meta), setCopiedMd)}
              className="inline-flex items-center gap-1.5 rounded-xl border border-[#E2E8F0] bg-[#F8FAFC] px-3 py-1.5 text-xs font-medium text-[#0F172A] transition hover:border-[#0F766E]/50 dark:border-[#1E293B] dark:bg-[#0B1120] dark:text-[#F1F5F9] dark:hover:border-[#14B8A6]/50"
            >
              {copiedMd ? (
                <>
                  <Check className="h-3.5 w-3.5 text-emerald-500" />
                  Copied MD
                </>
              ) : (
                <>
                  <Copy className="h-3.5 w-3.5" />
                  Copy Markdown
                </>
              )}
            </button>

            {onDelete && (
              <button
                type="button"
                onClick={onDelete}
                disabled={deleting}
                className="inline-flex items-center gap-1.5 rounded-xl border border-rose-500/30 bg-rose-50 px-3 py-1.5 text-xs font-medium text-rose-700 transition hover:bg-rose-100 disabled:opacity-50 dark:bg-rose-950/30 dark:text-rose-300 dark:hover:bg-rose-950/50"
              >
                {deleting ? (
                  <Loader2 className="h-3.5 w-3.5 animate-spin" />
                ) : (
                  <Trash2 className="h-3.5 w-3.5" />
                )}
                Delete
              </button>
            )}
          </div>
        </div>

        {/* Saved Note Regeneration Bar */}
        {onRegenerate && (
          <div className="mt-4 flex flex-wrap items-center gap-2 border-t border-[#E2E8F0] pt-3 dark:border-[#1E293B]">
            <span className="text-xs font-medium text-[#475569] dark:text-[#94A3B8]">
              Regenerate in another style:
            </span>
            <select
              aria-label="Regenerate style"
              value={targetStyle}
              onChange={(e) => setTargetStyle(e.target.value)}
              className="rounded-lg border border-[#E2E8F0] bg-[#F8FAFC] px-2.5 py-1.5 text-xs text-[#0F172A] focus:border-[#0F766E] focus:outline-none dark:border-[#1E293B] dark:bg-[#0B1120] dark:text-[#F1F5F9] dark:focus:border-[#14B8A6]"
            >
              {STYLES.map((style) => (
                <option key={style.id} value={style.id}>
                  {style.label} ({style.id})
                </option>
              ))}
            </select>
            <button
              type="button"
              onClick={() => onRegenerate(targetStyle)}
              disabled={regenerating}
              className="inline-flex items-center gap-1.5 rounded-lg border border-[#0F766E]/30 bg-teal-50 px-3 py-1.5 text-xs font-semibold text-[#0F766E] transition hover:bg-teal-100 disabled:opacity-50 dark:border-[#14B8A6]/40 dark:bg-teal-950/50 dark:text-[#14B8A6] dark:hover:bg-teal-950/80"
            >
              {regenerating ? (
                <>
                  <Loader2 className="h-3.5 w-3.5 animate-spin" />
                  Regenerating...
                </>
              ) : (
                <>
                  <RefreshCw className="h-3.5 w-3.5" />
                  Regenerate in Another Style
                </>
              )}
            </button>
          </div>
        )}

        {note.tags?.length > 0 && (
          <div className="mt-3 flex flex-wrap items-center gap-1.5">
            <Tag className="h-3.5 w-3.5 text-[#475569] dark:text-[#94A3B8]" />
            {note.tags.map((tag) => (
              <span
                key={tag}
                className="rounded-md bg-[#F8FAFC] px-2 py-0.5 text-xs text-[#475569] ring-1 ring-[#E2E8F0] dark:bg-[#0B1120] dark:text-[#94A3B8] dark:ring-[#1E293B]"
              >
                #{tag}
              </span>
            ))}
          </div>
        )}
      </section>

      {/* Card 2: Core Intuition / Concept / Definition */}
      <section className="rounded-2xl border border-[#E2E8F0] bg-white p-5 shadow-xs dark:border-[#1E293B] dark:bg-[#111827]">
        <h3 className="mb-2 flex items-center gap-2 text-xs font-semibold tracking-wider text-[#0F766E] uppercase dark:text-[#14B8A6]">
          <Lightbulb className="h-4 w-4" />
          {labels.intuition}
        </h3>
        <p className="whitespace-pre-line text-sm leading-relaxed text-[#0F172A] dark:text-[#F1F5F9]">
          {formatMultilineText(note.core_intuition)}
        </p>
      </section>

      {/* Card 3: Approach / Formula / Key Differences */}
      <section className="rounded-2xl border border-[#E2E8F0] bg-white p-5 shadow-xs dark:border-[#1E293B] dark:bg-[#111827]">
        <h3 className="mb-2 flex items-center gap-2 text-xs font-semibold tracking-wider text-cyan-700 uppercase dark:text-cyan-300">
          <Compass className="h-4 w-4" />
          {labels.approach}
        </h3>
        <p className="whitespace-pre-line text-sm leading-relaxed text-[#0F172A] dark:text-[#F1F5F9]">
          {formatMultilineText(note.key_formula_or_approach)}
        </p>
      </section>

      {/* Card 4 & 5: Edge Cases / Traps & Complexity */}
      <div className="grid grid-cols-1 gap-4 md:grid-cols-3">
        <section
          className={`rounded-2xl border border-amber-500/25 bg-amber-50/70 p-5 dark:bg-amber-950/15 ${
            showComplexity ? 'md:col-span-2' : 'md:col-span-3'
          }`}
        >
          <h3 className="mb-2.5 flex items-center gap-2 text-xs font-semibold tracking-wider text-amber-700 uppercase dark:text-amber-300">
            <AlertTriangle className="h-4 w-4" />
            {labels.traps}
          </h3>
          {note.edge_cases_or_traps?.length > 0 ? (
            <ul className="list-disc space-y-1.5 pl-5 text-sm text-amber-950 dark:text-amber-100/90">
              {note.edge_cases_or_traps.map((trap, idx) => (
                <li key={idx}>{cleanBulletText(trap)}</li>
              ))}
            </ul>
          ) : (
            <p className="text-sm text-[#475569] dark:text-[#94A3B8]">
              No edge cases reported.
            </p>
          )}
        </section>

        {showComplexity && (
          <section className="rounded-2xl border border-[#E2E8F0] bg-white p-5 shadow-xs dark:border-[#1E293B] dark:bg-[#111827]">
            <h3 className="mb-2.5 flex items-center gap-2 text-xs font-semibold tracking-wider text-emerald-700 uppercase dark:text-emerald-300">
              <Gauge className="h-4 w-4" />
              {labels.complexity}
            </h3>
            <p className="font-mono text-sm font-semibold text-emerald-700 dark:text-emerald-300">
              {note.time_space_complexity || 'N/A'}
            </p>
          </section>
        )}
      </div>

      {/* Card 6: Code / Solved Example / Real-World Example */}
      {note.code_or_example && (
        <section className="rounded-2xl border border-[#E2E8F0] bg-white p-5 shadow-xs dark:border-[#1E293B] dark:bg-[#111827]">
          <div className="mb-3 flex items-center justify-between gap-2">
            <h3 className="flex items-center gap-2 text-xs font-semibold tracking-wider text-emerald-700 uppercase dark:text-emerald-300">
              <Code2 className="h-4 w-4" />
              {labels.example}
            </h3>
            <button
              type="button"
              onClick={() => copyText(note.code_or_example, setCopiedCode)}
              className="inline-flex items-center gap-1 rounded-lg border border-[#E2E8F0] bg-[#F8FAFC] px-2.5 py-1 text-xs text-[#0F172A] hover:border-[#0F766E]/50 dark:border-[#1E293B] dark:bg-[#0B1120] dark:text-[#F1F5F9]"
            >
              {copiedCode ? (
                <Check className="h-3.5 w-3.5 text-emerald-500" />
              ) : (
                <Copy className="h-3.5 w-3.5" />
              )}
              {copiedCode ? 'Copied' : 'Copy'}
            </button>
          </div>
          <pre className="overflow-x-auto rounded-xl border border-[#E2E8F0] bg-[#0F172A] p-4 font-mono text-xs leading-relaxed text-slate-100 dark:border-[#1E293B] dark:bg-[#0B1120]">
            <code>{note.code_or_example}</code>
          </pre>
        </section>
      )}

      {/* Card 7: Mermaid Diagram (Visual style) */}
      {note.mermaid_diagram && (
        <section className="rounded-2xl border border-[#E2E8F0] bg-white p-5 shadow-xs dark:border-[#1E293B] dark:bg-[#111827]">
          <h3 className="mb-2.5 flex items-center gap-2 text-xs font-semibold tracking-wider text-[#0F766E] uppercase dark:text-[#14B8A6]">
            <GitBranch className="h-4 w-4" />
            Mermaid Flowchart
          </h3>
          <pre className="overflow-x-auto rounded-xl border border-[#E2E8F0] bg-[#0F172A] p-4 font-mono text-xs leading-relaxed text-teal-200 dark:border-[#1E293B] dark:bg-[#0B1120]">
            <code>{note.mermaid_diagram}</code>
          </pre>
        </section>
      )}
    </div>
  );
}
