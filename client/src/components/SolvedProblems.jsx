import { useState } from 'react';
import { SOLVED_DAYS } from '../constants/options';

const STATUS = {
  NOT_REQUESTED: { label: 'No note', color: 'text-[#475569] dark:text-[#94A3B8]' },
  PENDING: { label: 'Waiting for note', color: 'text-amber-700 dark:text-amber-300' },
  READY: { label: 'Note ready', color: 'text-emerald-700 dark:text-emerald-300' },
  FAILED: { label: 'Failed', color: 'text-rose-600 dark:text-rose-400' },
};

const BUTTON_TEXT = { NOT_REQUESTED: 'Create note', FAILED: 'Retry' };

// The server uses Indian days, so the date must be Indian too
function indianDate(time) {
  return new Date(time).toLocaleDateString(undefined, { timeZone: 'Asia/Kolkata' });
}

// The list of solved problems. It opens with "Today". A problem without a note has a button to create one.
export default function SolvedProblems({ problems, onCreateNote, disabled }) {
  const [filter, setFilter] = useState(SOLVED_DAYS[0]);

  const problemsOf = (option) => problems.filter((problem) => option.days.includes(problem.day));
  const shownProblems = problemsOf(filter);

  return (
    <div>
      <h3 className="mb-2 text-xs font-semibold tracking-wider text-[#475569] uppercase dark:text-[#94A3B8]">
        Solved Problems
      </h3>
      <div className="mb-3 flex flex-wrap gap-2">
        {SOLVED_DAYS.map((option) => (
          <button
            key={option.label}
            type="button"
            aria-pressed={option === filter}
            onClick={() => setFilter(option)}
            className={`rounded-full px-3 py-1 text-xs font-medium transition ${
              option === filter
                ? 'border border-[#0F766E] bg-teal-50 font-semibold text-[#0F766E] dark:border-[#14B8A6] dark:bg-teal-950/60 dark:text-[#14B8A6]'
                : 'border border-[#E2E8F0] bg-[#F8FAFC] text-[#475569] hover:border-slate-300 hover:text-[#0F172A] dark:border-[#1E293B] dark:bg-[#0B1120] dark:text-[#94A3B8] dark:hover:border-slate-700 dark:hover:text-[#F1F5F9]'
            }`}
          >
            {option.label} ({problemsOf(option).length})
          </button>
        ))}
      </div>

      {shownProblems.length === 0 ? (
        <p className="rounded-xl border border-dashed border-[#CBD5E1] px-4 py-6 text-center text-sm text-[#475569] dark:border-[#1E293B] dark:text-[#94A3B8]">
          {filter.empty}
        </p>
      ) : (
        <ul className="max-h-96 divide-y divide-[#E2E8F0] overflow-y-auto rounded-xl border border-[#E2E8F0] dark:divide-[#1E293B] dark:border-[#1E293B]">
          {shownProblems.map((problem) => (
            <li key={problem.id} className="flex items-center justify-between gap-3 px-4 py-3">
              <div className="min-w-0">
                <a
                  href={problem.url}
                  target="_blank"
                  rel="noreferrer"
                  className="text-sm font-medium text-[#0F172A] hover:underline dark:text-[#F1F5F9]"
                >
                  {problem.title}
                </a>
                <p className="text-xs text-[#475569] dark:text-[#94A3B8]">
                  {[problem.platform_name, problem.difficulty, indianDate(problem.solved_at)]
                    .filter(Boolean)
                    .join(' · ')}
                </p>
                {problem.error && (
                  <p className="text-xs text-rose-600 dark:text-rose-400">{problem.error}</p>
                )}
              </div>
              <div className="flex shrink-0 items-center gap-3">
                <span className={`text-xs font-semibold ${STATUS[problem.note_status].color}`}>
                  {STATUS[problem.note_status].label}
                </span>
                {BUTTON_TEXT[problem.note_status] && (
                  <button
                    type="button"
                    onClick={() => onCreateNote(problem.id)}
                    disabled={disabled}
                    className="rounded-lg border border-[#0F766E]/30 bg-teal-50 px-2.5 py-1.5 text-xs font-semibold text-[#0F766E] transition hover:bg-teal-100 disabled:opacity-50 dark:border-[#14B8A6]/40 dark:bg-teal-950/50 dark:text-[#14B8A6]"
                  >
                    {BUTTON_TEXT[problem.note_status]}
                  </button>
                )}
              </div>
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}
