import { Link, Navigate } from 'react-router-dom';
import {
  AlertTriangle,
  ArrowRight,
  Brain,
  Calculator,
  Check,
  Clock,
  Code2,
  Compass,
  Cpu,
  FileWarning,
  Gauge,
  Lightbulb,
  Mic,
  Sparkles,
  Wand2,
  Zap,
} from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { ThemeToggle } from '../context/ThemeContext';

const PROBLEMS = [
  {
    title: 'Too lazy to make neat notes',
    description:
      'After solving a tough problem, nobody wants to spend 20 minutes formatting docs.',
    icon: FileWarning,
  },
  {
    title: "Generic notes don't stick",
    description:
      'One person needs flowcharts, another needs 3-line cheat sheets, another needs exam traps.',
    icon: Brain,
  },
  {
    title: 'Last-week amnesia',
    description:
      'You solve 10–15 problems in a week and forget half of them by placement day.',
    icon: Clock,
  },
];

const STEPS = [
  {
    step: '01',
    title: 'Dump It Roughly',
    description:
      'Paste code, ramble for 15 seconds with Voice Dump, or upload a screenshot/whiteboard photo.',
    icon: Mic,
  },
  {
    step: '02',
    title: 'Generated Your Way',
    description:
      'Separate smart formats for DSA, Aptitude, and Core CS, adapted to your personal style or cloned from your own past notes.',
    icon: Wand2,
  },
  {
    step: '03',
    title: 'Revise in 5 Minutes',
    description:
      'Pull up everything you practiced in the Last 7, 30, or 60 Days with Spacebar flashcards.',
    icon: Zap,
  },
];

const SUBJECT_CARDS = [
  {
    name: 'DSA',
    tagline: 'Coding interviews & patterns',
    icon: Code2,
    highlights: [
      'Algorithmic patterns & core intuition',
      'Clean indented code in Java, C++, or Python',
      'Edge cases, off-by-one traps & Big-O complexity',
      'Mermaid dry-run flowcharts for Visual style',
    ],
  },
  {
    name: 'Aptitude',
    tagline: 'Speed math & timed tests',
    icon: Calculator,
    highlights: [
      'Pure math formulas & speed shortcuts',
      'Ratio, percentage & unit-conversion exam traps',
      'Step-by-step arithmetic solved examples',
      'Zero stray programming code',
    ],
  },
  {
    name: 'Core CS',
    tagline: 'OS, DBMS, CN & OOPs',
    icon: Cpu,
    highlights: [
      'Crisp definitions & internal mechanics',
      'Key differences & protocol/scheduler comparisons',
      'Real-world analogies & DBMS SQL examples',
      'High-frequency interview gotchas',
    ],
  },
];

export default function LandingPage() {
  const { user, token, loading } = useAuth();

  if (!loading && token && user) {
    return <Navigate to="/app" replace />;
  }

  return (
    <div className="min-h-screen bg-[#F8FAFC] text-[#0F172A] dark:bg-[#0B1120] dark:text-[#F1F5F9]">
      {/* Sticky Navbar */}
      <header className="sticky top-0 z-30 border-b border-[#E2E8F0] bg-[#F8FAFC]/90 backdrop-blur dark:border-[#1E293B] dark:bg-[#0B1120]/90">
        <div className="mx-auto flex max-w-6xl items-center justify-between gap-4 px-4 py-3.5 sm:px-6">
          <Link to="/" className="flex items-center gap-2.5">
            <div className="flex h-8 w-8 items-center justify-center rounded-lg bg-[#0F766E] text-white dark:bg-[#14B8A6] dark:text-[#0B1120]">
              <Sparkles className="h-4 w-4" />
            </div>
            <span className="text-base font-bold tracking-tight">NotePersona</span>
          </Link>

          <nav className="hidden items-center gap-7 text-sm font-medium text-[#475569] md:flex dark:text-[#94A3B8]">
            <a
              href="#problem"
              className="transition hover:text-[#0F172A] dark:hover:text-[#F1F5F9]"
            >
              The Problem
            </a>
            <a
              href="#how-it-works"
              className="transition hover:text-[#0F172A] dark:hover:text-[#F1F5F9]"
            >
              How It Works
            </a>
            <a
              href="#subjects"
              className="transition hover:text-[#0F172A] dark:hover:text-[#F1F5F9]"
            >
              Subjects
            </a>
          </nav>

          <div className="flex items-center gap-2.5">
            <ThemeToggle />
            <Link
              to="/login"
              className="rounded-lg border border-[#E2E8F0] bg-white px-3.5 py-2 text-sm font-medium text-[#0F172A] transition hover:bg-slate-50 dark:border-[#1E293B] dark:bg-[#111827] dark:text-[#F1F5F9] dark:hover:bg-slate-800"
            >
              Log in
            </Link>
            <Link
              to="/register"
              className="inline-flex items-center gap-1.5 rounded-lg bg-[#0F766E] px-3.5 py-2 text-sm font-semibold text-white transition hover:bg-[#0D9488] dark:bg-[#14B8A6] dark:text-[#0B1120] dark:hover:bg-teal-400"
            >
              Get Started
              <ArrowRight className="h-3.5 w-3.5" />
            </Link>
          </div>
        </div>
      </header>

      <main>
        {/* Hero Section */}
        <section className="mx-auto max-w-6xl px-4 pt-16 pb-16 sm:px-6 lg:pt-24 lg:pb-24">
          <div className="mx-auto max-w-3xl text-center">
            <span className="inline-flex items-center gap-2 rounded-full border border-[#E2E8F0] bg-white px-3.5 py-1 text-xs font-medium text-[#475569] shadow-2xs dark:border-[#1E293B] dark:bg-[#111827] dark:text-[#94A3B8]">
              <span className="h-1.5 w-1.5 rounded-full bg-[#0F766E] dark:bg-[#14B8A6]" />
              Built for placement prep
            </span>

            <h1 className="mt-6 text-4xl font-bold tracking-tight text-[#0F172A] sm:text-5xl lg:text-[3.25rem] lg:leading-[1.1] dark:text-[#F1F5F9]">
              Stop wasting hours writing notes you never revise.
            </h1>

            <p className="mx-auto mt-5 max-w-2xl text-base leading-relaxed text-[#475569] sm:text-lg dark:text-[#94A3B8]">
              Solving DSA, Aptitude, and Core CS is hard enough. NotePersona turns your messy code, voice rambles, and screenshots into structured revision cards—tailored to the exact way your brain learns.
            </p>

            <div className="mt-8 flex flex-wrap items-center justify-center gap-3">
              <Link
                to="/register"
                className="inline-flex items-center gap-2 rounded-xl bg-[#0F766E] px-6 py-3 text-sm font-semibold text-white shadow-xs transition hover:bg-[#0D9488] dark:bg-[#14B8A6] dark:text-[#0B1120] dark:hover:bg-teal-400"
              >
                Start Free
                <ArrowRight className="h-4 w-4" />
              </Link>
              <a
                href="#how-it-works"
                className="inline-flex items-center gap-2 rounded-xl border border-[#E2E8F0] bg-white px-6 py-3 text-sm font-semibold text-[#0F172A] transition hover:bg-slate-50 dark:border-[#1E293B] dark:bg-[#111827] dark:text-[#F1F5F9] dark:hover:bg-slate-800"
              >
                See How It Works
              </a>
            </div>
          </div>

          {/* Before -> After Product Preview */}
          <div className="mt-14 rounded-2xl border border-[#E2E8F0] bg-white p-4 shadow-sm sm:p-6 dark:border-[#1E293B] dark:bg-[#111827]">
            <div className="grid grid-cols-1 items-stretch gap-5 lg:grid-cols-12">
              {/* Before: Messy Rough Input */}
              <div className="flex flex-col justify-between rounded-xl border border-[#E2E8F0] bg-[#F8FAFC] p-5 lg:col-span-5 dark:border-[#1E293B] dark:bg-[#0B1120]">
                <div>
                  <div className="mb-3 flex items-center justify-between">
                    <span className="text-[11px] font-semibold tracking-wider text-[#475569] uppercase dark:text-[#94A3B8]">
                      Before · Raw Input Dump
                    </span>
                    <span className="rounded-md bg-slate-200/70 px-2 py-0.5 text-[11px] font-medium text-[#475569] dark:bg-slate-800 dark:text-[#94A3B8]">
                      10 sec paste
                    </span>
                  </div>
                  <pre className="whitespace-pre-wrap font-mono text-xs leading-relaxed text-[#475569] dark:text-[#94A3B8]">
{`sliding window longest substring no repeat:
int l=0, ans=0; set s; for(r=0..n) { while(s.has(a[r])) s.del(a[l++]); }
keep forgetting if vs while & why map index jump needs max(l, seen+1)`}
                  </pre>
                </div>

                <div className="mt-5 flex items-center gap-2 border-t border-[#E2E8F0] pt-3 text-xs text-[#475569] dark:border-[#1E293B] dark:text-[#94A3B8]">
                  <span className="font-medium text-[#0F766E] dark:text-[#14B8A6]">
                    DSA · Cheat Sheet · Java
                  </span>
                </div>
              </div>

              {/* Arrow Divider */}
              <div className="flex items-center justify-center lg:col-span-1">
                <div className="flex h-9 w-9 rotate-90 items-center justify-center rounded-full border border-[#E2E8F0] bg-[#F8FAFC] text-[#0F766E] lg:rotate-0 dark:border-[#1E293B] dark:bg-[#0B1120] dark:text-[#14B8A6]">
                  <ArrowRight className="h-4 w-4" />
                </div>
              </div>

              {/* After: Structured NotePersona Cards */}
              <div className="flex flex-col justify-between rounded-xl border border-[#E2E8F0] bg-[#F8FAFC] p-5 lg:col-span-6 dark:border-[#1E293B] dark:bg-[#0B1120]">
                <div className="mb-3 flex flex-wrap items-center justify-between gap-2">
                  <span className="text-[11px] font-semibold tracking-wider text-[#0F766E] uppercase dark:text-[#14B8A6]">
                    After · NotePersona Revision Card
                  </span>
                  <span className="rounded-full bg-teal-50 px-2.5 py-0.5 text-[11px] font-semibold text-[#0F766E] dark:bg-teal-950/60 dark:text-[#14B8A6]">
                    Sliding Window
                  </span>
                </div>

                <div className="grid grid-cols-1 gap-3 sm:grid-cols-2">
                  <div className="rounded-lg border border-[#E2E8F0] bg-white p-3 dark:border-[#1E293B] dark:bg-[#111827]">
                    <div className="mb-1 flex items-center gap-1.5 text-[11px] font-semibold tracking-wider text-[#0F766E] uppercase dark:text-[#14B8A6]">
                      <Lightbulb className="h-3.5 w-3.5" />
                      Core Intuition
                    </div>
                    <p className="text-xs leading-relaxed text-[#0F172A] dark:text-[#F1F5F9]">
                      Expand right pointer; shrink left with <code className="font-mono">while</code> until duplicates clear.
                    </p>
                  </div>

                  <div className="rounded-lg border border-[#E2E8F0] bg-white p-3 dark:border-[#1E293B] dark:bg-[#111827]">
                    <div className="mb-1 flex items-center gap-1.5 text-[11px] font-semibold tracking-wider text-cyan-700 uppercase dark:text-cyan-300">
                      <Compass className="h-3.5 w-3.5" />
                      Approach / Pattern
                    </div>
                    <p className="text-xs leading-relaxed text-[#0F172A] dark:text-[#F1F5F9]">
                      Store last-seen index; jump <code className="font-mono">l = Math.max(l, seen + 1)</code>.
                    </p>
                  </div>

                  <div className="rounded-lg border border-amber-500/25 bg-amber-50/70 p-3 dark:bg-amber-950/20">
                    <div className="mb-1 flex items-center gap-1.5 text-[11px] font-semibold tracking-wider text-amber-700 uppercase dark:text-amber-300">
                      <AlertTriangle className="h-3.5 w-3.5" />
                      Edge Cases &amp; Traps
                    </div>
                    <p className="text-xs leading-relaxed text-amber-950 dark:text-amber-100">
                      Never move <code className="font-mono">l</code> backward if a stale char sits before <code className="font-mono">l</code>.
                    </p>
                  </div>

                  <div className="rounded-lg border border-[#E2E8F0] bg-white p-3 dark:border-[#1E293B] dark:bg-[#111827]">
                    <div className="mb-1 flex items-center gap-1.5 text-[11px] font-semibold tracking-wider text-emerald-700 uppercase dark:text-emerald-300">
                      <Gauge className="h-3.5 w-3.5" />
                      Complexity
                    </div>
                    <p className="font-mono text-xs font-semibold text-emerald-700 dark:text-emerald-300">
                      O(N) time · O(min(N, Σ)) space
                    </p>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </section>

        {/* The Problem Section */}
        <section
          id="problem"
          className="border-y border-[#E2E8F0] bg-white py-16 lg:py-20 dark:border-[#1E293B] dark:bg-[#111827]/60"
        >
          <div className="mx-auto max-w-6xl px-4 sm:px-6">
            <div className="max-w-2xl">
              <p className="text-xs font-semibold tracking-wider text-[#0F766E] uppercase dark:text-[#14B8A6]">
                The Problem
              </p>
              <h2 className="mt-2 text-2xl font-bold tracking-tight sm:text-3xl">
                Why most placement prep never sticks
              </h2>
            </div>

            <div className="mt-10 grid grid-cols-1 gap-6 md:grid-cols-3">
              {PROBLEMS.map((item) => {
                const Icon = item.icon;
                return (
                  <div
                    key={item.title}
                    className="rounded-2xl border border-[#E2E8F0] bg-[#F8FAFC] p-6 dark:border-[#1E293B] dark:bg-[#0B1120]"
                  >
                    <div className="mb-4 inline-flex h-10 w-10 items-center justify-center rounded-xl bg-teal-50 text-[#0F766E] dark:bg-teal-950/60 dark:text-[#14B8A6]">
                      <Icon className="h-5 w-5" />
                    </div>
                    <h3 className="text-base font-bold">{item.title}</h3>
                    <p className="mt-2 text-sm leading-relaxed text-[#475569] dark:text-[#94A3B8]">
                      {item.description}
                    </p>
                  </div>
                );
              })}
            </div>

            <p className="mt-8 text-sm font-semibold text-[#0F766E] dark:text-[#14B8A6]">
              NotePersona fixes all three in seconds.
            </p>
          </div>
        </section>

        {/* How It Works */}
        <section id="how-it-works" className="mx-auto max-w-6xl px-4 py-16 lg:py-20 sm:px-6">
          <div className="max-w-2xl">
            <p className="text-xs font-semibold tracking-wider text-[#0F766E] uppercase dark:text-[#14B8A6]">
              How It Works
            </p>
            <h2 className="mt-2 text-2xl font-bold tracking-tight sm:text-3xl">
              From rough practice to fast recall in three steps
            </h2>
          </div>

          <div className="mt-10 grid grid-cols-1 gap-6 md:grid-cols-3">
            {STEPS.map((item) => {
              const Icon = item.icon;
              return (
                <div
                  key={item.step}
                  className="rounded-2xl border border-[#E2E8F0] bg-white p-6 shadow-2xs dark:border-[#1E293B] dark:bg-[#111827]"
                >
                  <div className="mb-4 flex items-center justify-between">
                    <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-teal-50 text-[#0F766E] dark:bg-teal-950/60 dark:text-[#14B8A6]">
                      <Icon className="h-5 w-5" />
                    </div>
                    <span className="font-mono text-xs font-semibold text-[#475569] dark:text-[#94A3B8]">
                      {item.step}
                    </span>
                  </div>
                  <h3 className="text-base font-bold">
                    {item.step}. {item.title}
                  </h3>
                  <p className="mt-2 text-sm leading-relaxed text-[#475569] dark:text-[#94A3B8]">
                    {item.description}
                  </p>
                </div>
              );
            })}
          </div>
        </section>

        {/* Subject Separation Showcase */}
        <section
          id="subjects"
          className="border-t border-[#E2E8F0] bg-white py-16 lg:py-20 dark:border-[#1E293B] dark:bg-[#111827]/60"
        >
          <div className="mx-auto max-w-6xl px-4 sm:px-6">
            <div className="max-w-2xl">
              <p className="text-xs font-semibold tracking-wider text-[#0F766E] uppercase dark:text-[#14B8A6]">
                Subjects
              </p>
              <h2 className="mt-2 text-2xl font-bold tracking-tight sm:text-3xl">
                Built natively for every placement round
              </h2>
            </div>

            <div className="mt-10 grid grid-cols-1 gap-6 md:grid-cols-3">
              {SUBJECT_CARDS.map((subj) => {
                const Icon = subj.icon;
                return (
                  <div
                    key={subj.name}
                    className="rounded-2xl border border-[#E2E8F0] bg-[#F8FAFC] p-6 dark:border-[#1E293B] dark:bg-[#0B1120]"
                  >
                    <div className="flex items-center gap-3">
                      <div className="flex h-10 w-10 items-center justify-center rounded-xl bg-teal-50 text-[#0F766E] dark:bg-teal-950/60 dark:text-[#14B8A6]">
                        <Icon className="h-5 w-5" />
                      </div>
                      <div>
                        <h3 className="text-lg font-bold">{subj.name}</h3>
                        <p className="text-xs text-[#475569] dark:text-[#94A3B8]">
                          {subj.tagline}
                        </p>
                      </div>
                    </div>

                    <ul className="mt-5 space-y-2.5 border-t border-[#E2E8F0] pt-4 text-xs text-[#475569] dark:border-[#1E293B] dark:text-[#94A3B8]">
                      {subj.highlights.map((point) => (
                        <li key={point} className="flex items-start gap-2">
                          <Check className="mt-0.5 h-3.5 w-3.5 shrink-0 text-[#0F766E] dark:text-[#14B8A6]" />
                          <span>{point}</span>
                        </li>
                      ))}
                    </ul>
                  </div>
                );
              })}
            </div>
          </div>
        </section>

        {/* Bottom CTA Section */}
        <section className="mx-auto max-w-6xl px-4 py-16 sm:px-6">
          <div className="rounded-2xl border border-[#E2E8F0] bg-white px-6 py-12 text-center shadow-xs sm:px-12 dark:border-[#1E293B] dark:bg-[#111827]">
            <h2 className="text-2xl font-bold tracking-tight sm:text-3xl">
              Ready to actually remember what you practice?
            </h2>
            <p className="mx-auto mt-3 max-w-xl text-sm text-[#475569] dark:text-[#94A3B8]">
              Turn every practice session into clean, personalized revision cards you can review in five minutes.
            </p>
            <div className="mt-6">
              <Link
                to="/register"
                className="inline-flex items-center gap-2 rounded-xl bg-[#0F766E] px-6 py-3 text-sm font-semibold text-white shadow-xs transition hover:bg-[#0D9488] dark:bg-[#14B8A6] dark:text-[#0B1120] dark:hover:bg-teal-400"
              >
                Create Your Free Account
                <ArrowRight className="h-4 w-4" />
              </Link>
            </div>
          </div>
        </section>
      </main>

      {/* Minimal Footer */}
      <footer className="border-t border-[#E2E8F0] bg-[#F8FAFC] py-8 dark:border-[#1E293B] dark:bg-[#0B1120]">
        <div className="mx-auto flex max-w-6xl flex-wrap items-center justify-between gap-4 px-4 sm:px-6">
          <div className="flex items-center gap-2.5">
            <div className="flex h-7 w-7 items-center justify-center rounded-lg bg-[#0F766E] text-white dark:bg-[#14B8A6] dark:text-[#0B1120]">
              <Sparkles className="h-3.5 w-3.5" />
            </div>
            <span className="text-sm font-bold">NotePersona</span>
            <span className="text-xs text-[#475569] dark:text-[#94A3B8]">
              · Personalized placement revision cards
            </span>
          </div>

          <div className="flex items-center gap-5 text-xs font-medium text-[#475569] dark:text-[#94A3B8]">
            <Link
              to="/login"
              className="transition hover:text-[#0F172A] dark:hover:text-[#F1F5F9]"
            >
              Log in
            </Link>
            <Link
              to="/register"
              className="transition hover:text-[#0F766E] dark:hover:text-[#14B8A6]"
            >
              Register
            </Link>
          </div>
        </div>
      </footer>
    </div>
  );
}
