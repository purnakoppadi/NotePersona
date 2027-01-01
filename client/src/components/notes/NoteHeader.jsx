// The top of an opened note: the way back, the menu, the title, and where the problem comes from.
import { ArrowLeft, ExternalLink } from 'lucide-react';
import { Link } from 'react-router-dom';
import Badge from '@/components/ui/Badge';
import { PLATFORM_FILTERS } from '@/constants/options';
import { shortDate } from '@/utils/dates';
import { noteDate } from '@/utils/noteFilters';
import { timeAgo } from '@/utils/timeAgo';
import NoteMenu from './NoteMenu';

export default function NoteHeader({ note, backTo, backLabel, ...menuActions }) {
  const platform = PLATFORM_FILTERS.find((option) => option.value === note.platform)?.label;
  const pattern = note.generated_json.pattern_or_topic;

  return (
    <header className="mb-8 border-b border-border pb-6">
      <div className="mb-5 flex items-center justify-between gap-3">
        <Link
          to={backTo}
          className="inline-flex min-w-0 items-center gap-1.5 rounded text-sm font-semibold text-muted-foreground hover:text-foreground"
        >
          <ArrowLeft className="size-4 shrink-0" aria-hidden="true" />
          <span className="truncate">{backLabel}</span>
        </Link>
        <NoteMenu note={note} {...menuActions} />
      </div>

      <h1 className="text-3xl leading-tight font-bold wrap-anywhere sm:text-4xl">{note.title}</h1>

      <div className="mt-4 flex flex-wrap items-center gap-2">
        <Badge className="text-sm font-semibold">{note.category}</Badge>
        {pattern && pattern !== note.category && <Badge className="text-sm">{pattern}</Badge>}
        {note.difficulty && <Badge className="text-sm">{note.difficulty}</Badge>}
        {note.problem_url && (
          <a
            href={note.problem_url}
            target="_blank"
            rel="noreferrer"
            className="inline-flex items-center gap-1.5 text-sm font-semibold text-primary underline-offset-4 hover:underline"
          >
            Open on {platform}
            <ExternalLink className="size-3.5" aria-label="in a new tab" />
          </a>
        )}
      </div>

      <p className="mt-3 text-sm text-muted-foreground">
        {note.solved_at ? 'Solved' : 'Saved'} {shortDate(noteDate(note))}
        {' · '}
        {note.last_revised_at ? `Revised ${timeAgo(note.last_revised_at)}` : 'Never revised'}
        {note.tags.length > 0 && ` · ${note.tags.map((tag) => `#${tag}`).join(' ')}`}
      </p>
    </header>
  );
}
