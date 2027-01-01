// A sample note for Two Sum with two tabs. Orange is the slow solution, blue is the best one.
import { cn } from 'cn';
import { CheckCircle2 } from 'lucide-react';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/Tabs';
import { DEMO_NOTE } from '@/constants/demo';
import DemoCode from './DemoCode';
import GrowthCurve from './GrowthCurve';

const SLOW_TAB = 'data-[state=active]:bg-slow data-[state=active]:text-slow-foreground';

export default function DemoNote({ defaultTab = 'brute_force' }) {
  return (
    <article aria-label="Sample note" className="min-w-0 rounded-lg border border-border bg-card">
      <header className="flex items-start justify-between gap-3 border-b border-border px-3 py-3 sm:px-5">
        <div>
          <h2 className="text-lg font-bold">{DEMO_NOTE.title}</h2>
          <p className="text-sm text-muted-foreground">{DEMO_NOTE.source}</p>
        </div>
        <span className="mt-1 inline-flex items-center gap-1.5 text-sm font-semibold text-success">
          <CheckCircle2 className="size-4" aria-hidden="true" />
          Note ready
        </span>
      </header>

      <Tabs defaultValue={defaultTab} className="p-3 sm:p-5">
        <TabsList aria-label="Solutions">
          {DEMO_NOTE.approaches.map((approach) => (
            <TabsTrigger key={approach.id} value={approach.id} className={cn(approach.id === 'brute_force' && SLOW_TAB)}>
              {approach.label}
            </TabsTrigger>
          ))}
        </TabsList>

        {DEMO_NOTE.approaches.map((approach) => (
          <TabsContent key={approach.id} value={approach.id} className="rounded-md duration-300 animate-in fade-in">
            <Approach approach={approach} />
          </TabsContent>
        ))}
      </Tabs>
    </article>
  );
}

function Approach({ approach }) {
  const isSlow = approach.id === 'brute_force';

  return (
    <>
      <p className="my-3 text-sm">{approach.idea}</p>
      <DemoCode code={approach.code} markedLines={approach.markedLines} isSlow={isSlow} />
      <div className="mt-4 flex items-end justify-between gap-4">
        <dl className="flex gap-6 font-mono">
          <div>
            <dt className="text-xs text-muted-foreground">Time</dt>
            <dd className={cn('text-2xl font-semibold', isSlow ? 'text-slow-text' : 'text-primary')}>{approach.time}</dd>
          </div>
          <div>
            <dt className="text-xs text-muted-foreground">Space</dt>
            <dd className="text-2xl font-semibold">{approach.space}</dd>
          </div>
        </dl>
        <GrowthCurve isSlow={isSlow} />
      </div>
    </>
  );
}
