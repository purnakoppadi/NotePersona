// The place for the new note: nothing yet, a skeleton while Gemini writes, an error, or the note.
import { FileText } from 'lucide-react';
import EmptyState from '@/components/ui/EmptyState';
import LoadError from '@/components/ui/LoadError';
import NotePreview from './NotePreview';
import NoteSkeleton from './NoteSkeleton';

export default function NoteResult({ generator }) {
  const { loading, photo, error, result, submit } = generator;

  if (loading) {
    return <NoteSkeleton text={photo ? 'Reading your photo and writing the note...' : 'Writing brute force and optimal...'} />;
  }

  return (
    <div className="flex flex-col gap-4">
      {error && <LoadError message={`The note could not be written. ${error} Your input is still in the form.`} onRetry={submit} />}
      {result && <NotePreview generator={generator} />}
      {!error && !result && (
        <EmptyState
          icon={FileText}
          title="Your note opens here"
          text="With a summary, the intuition, brute force and optimal code, a dry run and the edge cases."
        />
      )}
    </div>
  );
}
