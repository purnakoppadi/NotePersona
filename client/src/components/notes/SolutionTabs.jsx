// The solutions of a note as tabs: brute force (orange), better and optimal (blue). It opens on optimal.
import { cn } from 'cn';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/Tabs';
import { APPROACHES } from '@/constants/options';
import { cleanBulletText } from '@/utils/noteText';
import CodeBlock from './CodeBlock';

const COLORS = {
  brute_force: {
    tab: 'data-[state=active]:bg-slow data-[state=active]:text-slow-foreground',
    text: 'text-slow-text',
  },
  better_approach: {
    tab: 'data-[state=active]:bg-foreground data-[state=active]:text-background',
    text: 'text-foreground',
  },
  optimal: { tab: '', text: 'text-primary' },
};

export default function SolutionTabs({ note, language }) {
  const tabs = APPROACHES.filter((tab) => note[tab.id]);

  return (
    <Tabs defaultValue="optimal">
      <TabsList aria-label="Solutions">
        {tabs.map((tab) => (
          <TabsTrigger key={tab.id} value={tab.id} className={COLORS[tab.id].tab}>
            {tab.label}
          </TabsTrigger>
        ))}
      </TabsList>
      {tabs.map((tab) => (
        <TabsContent key={tab.id} value={tab.id} className="mt-5 rounded-md duration-200 animate-in fade-in">
          <Solution solution={note[tab.id]} reason={tab.reason} color={COLORS[tab.id].text} language={language} />
        </TabsContent>
      ))}
    </Tabs>
  );
}

function Solution({ solution, reason, color, language }) {
  return (
    <div className="flex flex-col gap-5">
      <div>
        <h3 className="text-lg font-bold wrap-anywhere">{solution.name}</h3>
        <p className="mt-1 max-w-[65ch] leading-7 wrap-anywhere">{solution.idea}</p>
      </div>

      {solution.steps?.length > 0 && (
        <ol className="max-w-[65ch] list-decimal space-y-2 pl-6 leading-7 wrap-anywhere marker:font-semibold marker:text-muted-foreground">
          {solution.steps.map((step, index) => (
            <li key={index}>{cleanBulletText(step)}</li>
          ))}
        </ol>
      )}

      <CodeBlock code={solution.code} language={language} title={language} />

      <dl className="grid grid-cols-2 gap-px overflow-hidden rounded-md border border-border bg-border">
        <Complexity label="Time" value={solution.time_complexity} color={color} />
        <Complexity label="Space" value={solution.space_complexity} />
      </dl>

      <div>
        <h3 className="mb-1 font-bold">{reason}</h3>
        <p className="max-w-[65ch] leading-7 wrap-anywhere">{solution.explanation}</p>
      </div>
    </div>
  );
}

function Complexity({ label, value, color }) {
  return (
    <div className="bg-card px-4 py-3">
      <dt className="text-sm text-muted-foreground">{label}</dt>
      <dd className={cn('font-mono text-xl font-semibold wrap-anywhere', color)}>{value}</dd>
    </div>
  );
}
