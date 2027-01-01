// My Notes without an open note: the filters, and below them the folders or a list of notes.
import { ArrowLeft, BookMarked, Zap } from 'lucide-react';
import { Link, useNavigate } from 'react-router-dom';
import Button, { buttonStyles } from '@/components/ui/Button';
import EmptyState from '@/components/ui/EmptyState';
import PageHeader from '@/components/ui/PageHeader';
import { useAppData } from '@/context/AppDataContext';
import { useNoteFilters } from '@/hooks/useNoteFilters';
import { filterNotes, groupByFolder } from '@/utils/noteFilters';
import FolderGrid from './FolderGrid';
import NoteFilters from './NoteFilters';
import NoteList from './NoteList';

export default function NotesOverview({ notes }) {
  const navigate = useNavigate();
  const { setRevisePreset } = useAppData();
  const { filters, searchWith, setFilter, clearFilters } = useNoteFilters();

  const shownNotes = filterNotes(notes, filters);
  const folders = groupByFolder(shownNotes);
  const showFolders = !filters.folder && !filters.search;
  const count = `${shownNotes.length} ${shownNotes.length === 1 ? 'note' : 'notes'}`;

  const reviseSet = () => {
    setRevisePreset({ category: filters.folder || null, days: filters.days });
    navigate('/app/revise');
  };

  if (notes.length === 0) return <NoNotesYet />;

  return (
    <>
      {filters.folder && (
        <Link
          to={{ search: searchWith('folder', '') }}
          className="mb-3 inline-flex items-center gap-1.5 rounded text-sm font-semibold text-muted-foreground hover:text-foreground"
        >
          <ArrowLeft className="size-4" aria-hidden="true" />
          All folders
        </Link>
      )}
      <PageHeader
        title={filters.folder || 'My Notes'}
        description={showFolders ? `${count} in ${folders.length} ${folders.length === 1 ? 'folder' : 'folders'}` : count}
      >
        <Button onClick={reviseSet} disabled={shownNotes.length === 0}>
          <Zap className="size-4" aria-hidden="true" />
          Revise This Set
        </Button>
      </PageHeader>

      <NoteFilters filters={filters} onChange={setFilter} count={count} />
      {(filters.search || filters.platform || filters.difficulty) && (
        <p className="-mt-2 mb-5 text-sm text-muted-foreground">"Revise This Set" uses only the folder and the days.</p>
      )}

      {shownNotes.length === 0 && (
        <EmptyState icon={BookMarked} title="No notes match your filters" text="Try other words or fewer filters.">
          <Button variant="outline" onClick={clearFilters}>
            Clear filters
          </Button>
        </EmptyState>
      )}
      {shownNotes.length > 0 && showFolders && <FolderGrid folders={folders} searchWith={searchWith} />}
      {shownNotes.length > 0 && !showFolders && <NoteList notes={shownNotes} showFolder={!filters.folder} />}
    </>
  );
}

function NoNotesYet() {
  return (
    <>
      <PageHeader title="My Notes" description="All your saved notes, sorted into folders." />
      <EmptyState
        icon={BookMarked}
        title="No notes yet"
        text="Connect a platform and solve a problem, or create a note from your own text, voice or a photo."
      >
        <Link to="/app/profile" className={buttonStyles()}>
          Connect a platform
        </Link>
        <Link to="/app/generate" className={buttonStyles('outline')}>
          Create a note
        </Link>
      </EmptyState>
    </>
  );
}
