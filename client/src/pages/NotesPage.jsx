// The My Notes page. The URL decides what is shown: /app/notes, /app/notes?folder=Stack or /app/notes/{id}.
import { useNavigate, useParams } from 'react-router-dom';
import NotesOverview from '@/components/notes/NotesOverview';
import OpenNote from '@/components/notes/OpenNote';
import LoadError from '@/components/ui/LoadError';
import PageSkeleton from '@/components/ui/PageSkeleton';
import { useNoteFilters } from '@/hooks/useNoteFilters';
import { useNotes } from '@/hooks/useNotes';

export default function NotesPage() {
  const { noteId } = useParams();
  const navigate = useNavigate();
  const { filters, searchWith } = useNoteFilters();
  const { notes, error, load, changeCategory, regenerate, remove } = useNotes();

  if (!notes) return error ? <LoadError message={error} onRetry={load} /> : <PageSkeleton />;
  if (!noteId) return <NotesOverview notes={notes} />;

  // Back to the same folder with the same filters
  const listUrl = { pathname: '/app/notes', search: searchWith('folder', filters.folder) };

  const deleteAndClose = async () => {
    await remove(noteId);
    navigate(listUrl, { replace: true });
  };

  return (
    <OpenNote
      key={noteId}
      note={notes.find((note) => note.id === noteId)}
      backTo={listUrl}
      backLabel={filters.folder || 'My Notes'}
      onChangeCategory={(category) => changeCategory(noteId, category)}
      onRegenerate={(style) => regenerate(noteId, style)}
      onDelete={deleteAndClose}
    />
  );
}
