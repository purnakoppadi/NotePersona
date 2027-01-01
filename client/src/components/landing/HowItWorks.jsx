// The three steps from an account to a finished note. Each step shows a small piece of the app.
import { cn } from 'cn';
import Badge from '@/components/ui/Badge';
import { buttonStyles } from '@/components/ui/Button';
import { fieldStyles } from '@/components/ui/fieldStyles';
import { DEMO_NOTE, DEMO_PROBLEMS } from '@/constants/demo';

const STEPS = [
  {
    title: 'Connect your username',
    text: 'Type your public username for one or more platforms. We never ask for your password.',
    Piece: UsernamePiece,
  },
  {
    title: 'Solve like you always do',
    text: 'Keep practising on the websites you know. NotePersona looks for new solved problems every hour.',
    Piece: ProblemsPiece,
  },
  {
    title: 'Open your finished note',
    text: 'Both solutions, their speed and a dry run are waiting for you in the right topic folder.',
    Piece: NotePiece,
  },
];

export default function HowItWorks() {
  return (
    <section id="how-it-works" className="mx-auto max-w-6xl scroll-mt-16 px-4 py-16 sm:px-6 lg:py-24">
      <h2 className="text-3xl font-bold sm:text-4xl">How it works</h2>
      <p className="mt-2 text-lg text-muted-foreground">You set it up once. After that, you only solve.</p>

      <ol className="mt-10">
        {STEPS.map(({ title, text, Piece }, index) => (
          <li key={title} className="grid gap-6 border-t border-border py-8 last:pb-0 md:grid-cols-2 md:items-center md:gap-12">
            <div className="flex gap-3">
              <span className="w-8 shrink-0 font-heading text-4xl leading-none font-bold text-muted-foreground" aria-hidden="true">
                {index + 1}
              </span>
              <div>
                <h3 className="text-xl font-bold">{title}</h3>
                <p className="mt-1.5 text-muted-foreground">{text}</p>
              </div>
            </div>
            {/* Only a picture of the app, so the keyboard and screen readers skip it */}
            <div aria-hidden="true" className="min-w-0 rounded-lg border border-border bg-card p-4">
              <Piece />
            </div>
          </li>
        ))}
      </ol>
    </section>
  );
}

function UsernamePiece() {
  return (
    <>
      <div className="flex items-center gap-3">
        <span className="text-sm font-semibold">LeetCode</span>
        <span className={cn(fieldStyles, 'flex-1')}>asha_codes</span>
        <span className={buttonStyles()}>Update</span>
      </div>
      <p className="mt-3 text-xs text-muted-foreground">Last checked: 12 minutes ago</p>
    </>
  );
}

function ProblemsPiece() {
  return (
    <ul className="-my-1.5 divide-y divide-border">
      {DEMO_PROBLEMS.map((problem) => (
        <li key={problem.title} className="flex items-center justify-between gap-3 py-2.5">
          <span>
            <span className="block text-sm font-medium">{problem.title}</span>
            <span className="text-xs text-muted-foreground">{problem.source}</span>
          </span>
          <span className={cn('text-xs font-semibold', problem.isReady ? 'text-success' : 'text-slow-text')}>
            {problem.isReady ? 'Note ready' : 'Waiting for note'}
          </span>
        </li>
      ))}
    </ul>
  );
}

function NotePiece() {
  return (
    <>
      <div className="mb-3 flex items-center justify-between gap-3">
        <span className="font-heading text-lg font-bold">{DEMO_NOTE.title}</span>
        <Badge>{DEMO_NOTE.category}</Badge>
      </div>
      {DEMO_NOTE.approaches.map((approach) => (
        <div key={approach.id} className="flex items-center justify-between gap-3 border-t border-border py-2.5 last:pb-0">
          <Badge color={approach.id === 'brute_force' ? 'orange' : 'blue'}>{approach.label}</Badge>
          <span className={cn('font-mono text-sm font-semibold', approach.id === 'brute_force' ? 'text-slow-text' : 'text-primary')}>
            {approach.time}
          </span>
        </div>
      ))}
    </>
  );
}
