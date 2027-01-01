// The notes of a folder or of a search as a clean list. A click opens the note.
import { Link, useLocation } from 'react-router-dom';
import { cn } from 'cn';
import { PLATFORM_FILTERS } from '@/constants/options';
import { shortDate } from '@/utils/dates';
import { noteDate } from '@/utils/noteFilters';
import { timeAgo } from '@/utils/timeAgo';

const COLUMNS = 'md:grid-cols-[minmax(0,1fr)_6.5rem_4.25rem_5.75rem_6.5rem]';

export default function NoteList({ notes, showFolder }) {
  const { search } = useLocation();

  return (
    <div className="overflow-hidden rounded-lg border border-border bg-card">
      <div
        aria-hidden="true"
        className={cn('hidden gap-4 border-b border-border px-5 py-2.5 text-sm text-muted-foreground md:grid', COLUMNS)}
      >
        <span>Title</span>
        <span>Platform</span>
        <span>Difficulty</span>
        <span>Solved</span>
        <span>Last revised</span>
      </div>
      <ul className="divide-y divide-border">
        {notes.map((note) => (
          <li key={note.id}>
            <Link
              to={{ pathname: `/app/notes/${note.id}`, search }}
              className={cn('grid gap-x-4 gap-y-1 px-4 py-3 -outline-offset-2 hover:bg-muted md:items-center md:px-5', COLUMNS)}
            >
              <span className="min-w-0">
                <span className="line-clamp-2 font-semibold wrap-anywhere">{note.title}</span>
                {showFolder && <span className="text-sm text-muted-foreground">{note.category}</span>}
              </span>
              <PhoneDetails note={note} />
              <span className="hidden truncate text-sm md:block">{platformName(note)}</span>
              <span className="hidden truncate text-sm md:block">{note.difficulty || '–'}</span>
              <span className="hidden text-sm md:block">{shortDate(noteDate(note))}</span>
              <span className={cn('hidden text-sm md:block', !note.last_revised_at && 'text-muted-foreground')}>
                {revisedText(note)}
              </span>
            </Link>
          </li>
        ))}
      </ul>
    </div>
  );
}

// On phones there is no room for columns, so the same details are two short lines
function PhoneDetails({ note }) {
  return (
    <span className="text-sm text-muted-foreground md:hidden">
      <span className="block">{[platformName(note), note.difficulty].filter(Boolean).join(' · ')}</span>
      <span className="block">
        {shortDate(noteDate(note))} · Revised: {revisedText(note)}
      </span>
    </span>
  );
}

function platformName(note) {
  return PLATFORM_FILTERS.find((option) => option.value === (note.platform || 'none'))?.label;
}

function revisedText(note) {
  return note.last_revised_at ? timeAgo(note.last_revised_at) : 'never';
}
