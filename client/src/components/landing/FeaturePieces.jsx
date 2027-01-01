// Small pictures of the app for the feature cards. The keyboard and screen readers skip them.
import { cn } from 'cn';
import { Folder, ImagePlus, Mic } from 'lucide-react';
import Badge from '@/components/ui/Badge';
import { buttonStyles } from '@/components/ui/Button';
import { fieldStyles } from '@/components/ui/fieldStyles';
import { DEMO_DASHBOARD, DEMO_FOLDERS, DEMO_NOTE } from '@/constants/demo';

export function FoldersPiece() {
  return (
    <ul aria-hidden="true" className="grid flex-1 auto-rows-fr grid-cols-2 gap-2">
      {DEMO_FOLDERS.map((folder) => (
        <li key={folder.name} className="flex items-center gap-2 rounded-md border border-border bg-card px-3 py-2 text-sm">
          <Folder className="size-4 shrink-0 text-muted-foreground" />
          <span className="truncate font-medium">{folder.name}</span>
          <span className="ml-auto text-muted-foreground">{folder.count}</span>
        </li>
      ))}
    </ul>
  );
}

export function DashboardPiece() {
  return (
    <div aria-hidden="true" className="grid flex-1 grid-cols-3 divide-x divide-border rounded-md border border-border bg-card">
      {DEMO_DASHBOARD.map((number) => (
        <div key={number.label} className="flex flex-col justify-center p-3 lg:p-4">
          <span className="font-heading text-4xl font-bold">{number.value}</span>
          <span className="mt-1 text-xs text-muted-foreground">{number.label}</span>
        </div>
      ))}
    </div>
  );
}

export function RevisePiece() {
  return (
    <div aria-hidden="true" className="flex flex-1 flex-col justify-between gap-5 rounded-md border border-border bg-card p-4">
      <div>
        <div className="flex items-center justify-between text-xs font-semibold">
          <span className="text-muted-foreground">Never revised</span>
          <span>2 / 5 revised</span>
        </div>
        <div className="mt-2 h-2 rounded-full bg-muted">
          <div className="h-full w-2/5 rounded-full bg-primary" />
        </div>
      </div>
      <div className="flex flex-wrap items-center justify-between gap-3">
        <span>
          <span className="block font-heading text-xl font-bold">{DEMO_NOTE.title}</span>
          <Badge className="mt-1">{DEMO_NOTE.category}</Badge>
        </span>
        <span className={buttonStyles()}>Reveal Note</span>
      </div>
    </div>
  );
}

export function InputPiece() {
  return (
    <div aria-hidden="true" className="grid flex-1 gap-3 sm:grid-cols-[3fr_2fr] md:grid-cols-1 lg:grid-cols-[3fr_2fr]">
      <div className={cn(fieldStyles, 'bg-card font-mono text-xs leading-5 sm:text-xs')}>
        two sum, use a map
        <br />
        check first, then put, or you use the same number twice
        <br />
        why is this O(n)?
      </div>
      <div className="grid gap-3 md:max-lg:grid-cols-2">
        <span className="flex items-center justify-center gap-2 rounded-md border border-slow bg-slow/10 px-3 py-2.5 text-sm font-semibold text-slow-text">
          <Mic className="size-4" />
          Listening...
        </span>
        <span className="flex items-center justify-center gap-2 rounded-md border border-dashed border-muted-foreground/50 bg-card px-3 py-2.5 text-sm font-medium text-muted-foreground">
          <ImagePlus className="size-4" />
          notebook.jpg
        </span>
      </div>
    </div>
  );
}
