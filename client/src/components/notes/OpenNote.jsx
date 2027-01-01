// One opened note: a comfortable width for reading, and a small contents list on large screens.
import { FileQuestion } from 'lucide-react';
import { Link } from 'react-router-dom';
import { buttonStyles } from '@/components/ui/Button';
import EmptyState from '@/components/ui/EmptyState';
import { noteSections } from '@/utils/noteText';
import NoteBody from './NoteBody';
import NoteContents from './NoteContents';
import NoteHeader from './NoteHeader';

export default function OpenNote({ note, backTo, backLabel, onChangeCategory, onRegenerate, onDelete }) {
  if (!note) {
    return (
      <EmptyState icon={FileQuestion} title="This note does not exist" text="Maybe it was deleted, or the link is wrong.">
        <Link to="/app/notes" className={buttonStyles()}>
          Go to My Notes
        </Link>
      </EmptyState>
    );
  }

  return (
    <div className="flex justify-center gap-12">
      <article className="w-full max-w-3xl min-w-0">
        <NoteHeader
          note={note}
          backTo={backTo}
          backLabel={backLabel}
          onChangeCategory={onChangeCategory}
          onRegenerate={onRegenerate}
          onDelete={onDelete}
        />
        <NoteBody note={note.generated_json} language={note.coding_language} />
      </article>
      <NoteContents sections={noteSections(note.generated_json)} />
    </div>
  );
}
