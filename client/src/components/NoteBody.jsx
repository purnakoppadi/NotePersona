import { useState } from 'react';
import {
  AlertTriangle,
  Check,
  Code2,
  Compass,
  Copy,
  FileText,
  Footprints,
  Gauge,
  GitBranch,
  Lightbulb,
  ListChecks,
} from 'lucide-react';
import { APPROACHES, CARD_LABELS } from '../constants/options';
import { cleanBulletText, formatMultilineText } from '../utils/noteText';

const TEAL = 'text-[#0F766E] dark:text-[#14B8A6]';
const CYAN = 'text-cyan-700 dark:text-cyan-300';
const GREEN = 'text-emerald-700 dark:text-emerald-300';
const TEXT = 'whitespace-pre-line text-sm leading-relaxed text-[#0F172A] dark:text-[#F1F5F9]';

// The content of one note. New notes show their approaches as tabs, old notes keep the old layout.
export default function NoteBody({ note }) {
  return (
    <div className="flex flex-col gap-4">
      {note.optimal ? <NewNote note={note} /> : <OldNote note={note} />}
      {note.mermaid_diagram && (
        <Card title="Mermaid Flowchart" icon={GitBranch} color={TEAL}>
          <CodeBlock code={note.mermaid_diagram} label="diagram" />
        </Card>
      )}
    </div>
  );
}

function NewNote({ note }) {
  return (
    <>
      <Card title={CARD_LABELS.summary} icon={FileText} color={CYAN}>
        <p className={TEXT}>{note.problem_summary}</p>
      </Card>
      <Card title={CARD_LABELS.intuition} icon={Lightbulb} color={TEAL}>
        <p className={TEXT}>{note.core_intuition}</p>
      </Card>
      <ApproachTabs note={note} />
      {note.dry_run && (
        <Card title={CARD_LABELS.dryRun} icon={Footprints} color={CYAN}>
          <pre className="font-mono text-xs leading-relaxed whitespace-pre-wrap text-[#0F172A] dark:text-[#F1F5F9]">
            {note.dry_run}
          </pre>
        </Card>
      )}
      <TrapsCard traps={note.edge_cases_or_traps} />
      {note.key_takeaways?.length > 0 && (
        <Card title={CARD_LABELS.takeaways} icon={ListChecks} color={GREEN}>
          <ul className="list-disc space-y-1.5 pl-5 text-sm text-[#0F172A] dark:text-[#F1F5F9]">
            {note.key_takeaways.map((point, index) => (
              <li key={index}>{cleanBulletText(point)}</li>
            ))}
          </ul>
        </Card>
      )}
    </>
  );
}

function OldNote({ note }) {
  return (
    <>
      <Card title={CARD_LABELS.intuition} icon={Lightbulb} color={TEAL}>
        <p className={TEXT}>{formatMultilineText(note.core_intuition)}</p>
      </Card>
      <Card title={CARD_LABELS.approach} icon={Compass} color={CYAN}>
        <p className={TEXT}>{formatMultilineText(note.key_formula_or_approach)}</p>
      </Card>
      <div className="grid grid-cols-1 gap-4 md:grid-cols-3">
        <div className="grid md:col-span-2">
          <TrapsCard traps={note.edge_cases_or_traps} />
        </div>
        <Card title={CARD_LABELS.complexity} icon={Gauge} color={GREEN}>
          <p className={`font-mono text-sm font-semibold ${GREEN}`}>
            {note.time_space_complexity || 'N/A'}
          </p>
        </Card>
      </div>
      {note.code_or_example && (
        <Card title={CARD_LABELS.example} icon={Code2} color={GREEN}>
          <CodeBlock code={note.code_or_example} label="code" />
        </Card>
      )}
    </>
  );
}

// Brute Force / Better / Optimal. A note without a better approach has only two tabs.
function ApproachTabs({ note }) {
  const [activeId, setActiveId] = useState('brute_force');
  const tabs = APPROACHES.filter((tab) => note[tab.id]);
  const activeTab = tabs.find((tab) => tab.id === activeId) || tabs[0];
  const approach = note[activeTab.id];

  return (
    <section className="rounded-2xl border border-[#E2E8F0] bg-white p-5 shadow-xs dark:border-[#1E293B] dark:bg-[#111827]">
      <div
        role="tablist"
        aria-label="Approaches"
        className="mb-4 flex flex-wrap gap-1 rounded-xl border border-[#E2E8F0] bg-[#F8FAFC] p-1 dark:border-[#1E293B] dark:bg-[#0B1120]"
      >
        {tabs.map((tab) => (
          <button
            key={tab.id}
            type="button"
            role="tab"
            aria-selected={tab.id === activeTab.id}
            onClick={() => setActiveId(tab.id)}
            className={`flex-1 rounded-lg px-3 py-1.5 text-xs font-semibold transition ${
              tab.id === activeTab.id
                ? 'bg-[#0F766E] text-white shadow-xs dark:bg-[#14B8A6] dark:text-[#0B1120]'
                : 'text-[#475569] hover:text-[#0F172A] dark:text-[#94A3B8] dark:hover:text-[#F1F5F9]'
            }`}
          >
            {tab.label}
          </button>
        ))}
      </div>
      <Approach approach={approach} reason={activeTab.reason} />
    </section>
  );
}

function Approach({ approach, reason }) {
  return (
    <div role="tabpanel" className="flex flex-col gap-4">
      <div>
        <h3 className="text-base font-bold text-[#0F172A] dark:text-[#F1F5F9]">{approach.name}</h3>
        <p className={`mt-1 ${TEXT}`}>{approach.idea}</p>
      </div>
      <ol className="list-decimal space-y-1.5 pl-5 text-sm text-[#0F172A] dark:text-[#F1F5F9]">
        {approach.steps?.map((step, index) => (
          <li key={index}>{cleanBulletText(step)}</li>
        ))}
      </ol>
      <CodeBlock code={approach.code} label="code" />
      <p className={`flex flex-wrap gap-x-6 gap-y-1 font-mono text-sm font-semibold ${GREEN}`}>
        <span>Time: {approach.time_complexity}</span>
        <span>Space: {approach.space_complexity}</span>
      </p>
      <div>
        <h4 className={`mb-1 text-xs font-semibold tracking-wider uppercase ${TEAL}`}>{reason}</h4>
        <p className={TEXT}>{approach.explanation}</p>
      </div>
    </div>
  );
}

function Card({ title, icon: Icon, color, children }) {
  return (
    <section className="rounded-2xl border border-[#E2E8F0] bg-white p-5 shadow-xs dark:border-[#1E293B] dark:bg-[#111827]">
      <h3 className={`mb-2 flex items-center gap-2 text-xs font-semibold tracking-wider uppercase ${color}`}>
        <Icon className="h-4 w-4" />
        {title}
      </h3>
      {children}
    </section>
  );
}

function TrapsCard({ traps }) {
  return (
    <section className="rounded-2xl border border-amber-500/25 bg-amber-50/70 p-5 dark:bg-amber-950/15">
      <h3 className="mb-2.5 flex items-center gap-2 text-xs font-semibold tracking-wider text-amber-700 uppercase dark:text-amber-300">
        <AlertTriangle className="h-4 w-4" />
        {CARD_LABELS.traps}
      </h3>
      {traps?.length > 0 ? (
        <ul className="list-disc space-y-1.5 pl-5 text-sm text-amber-950 dark:text-amber-100/90">
          {traps.map((trap, index) => (
            <li key={index}>{cleanBulletText(trap)}</li>
          ))}
        </ul>
      ) : (
        <p className="text-sm text-[#475569] dark:text-[#94A3B8]">No edge cases reported.</p>
      )}
    </section>
  );
}

// Dark code box with a copy button.
function CodeBlock({ code, label }) {
  const [copied, setCopied] = useState(false);

  const copyCode = async () => {
    try {
      await navigator.clipboard.writeText(code);
      setCopied(true);
      setTimeout(() => setCopied(false), 1800);
    } catch {
      // The browser can block the clipboard
    }
  };

  return (
    <div className="overflow-hidden rounded-xl border border-[#E2E8F0] bg-[#0F172A] dark:border-[#1E293B] dark:bg-[#0B1120]">
      <div className="flex justify-end border-b border-slate-700 px-3 py-1.5">
        <button
          type="button"
          onClick={copyCode}
          className="inline-flex items-center gap-1 text-xs text-slate-300 hover:text-white"
        >
          {copied ? <Check className="h-3.5 w-3.5 text-emerald-400" /> : <Copy className="h-3.5 w-3.5" />}
          {copied ? 'Copied' : `Copy ${label}`}
        </button>
      </div>
      <pre className="overflow-x-auto p-4 font-mono text-xs leading-relaxed text-slate-100">
        <code>{code}</code>
      </pre>
    </div>
  );
}
