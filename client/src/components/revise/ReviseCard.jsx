// One card of Quick Revise. First only the title, category and problem, then the whole note.
import { useEffect, useRef } from 'react';
import { ArrowLeft } from 'lucide-react';
import NoteBody from '@/components/notes/NoteBody';
import Badge from '@/components/ui/Badge';
import Card from '@/components/ui/Card';
import ErrorMessage from '@/components/ui/ErrorMessage';
import ReviseButtons from './ReviseButtons';

export default function ReviseCard({ revision }) {
  const { notes, index, isOpen, toggleAnswer, error, backToStart } = revision;
  const note = notes[index];
  const content = note.generated_json;
  const titleRef = useRef(null);

  // Every card starts at the top. With the focus on the title, the space key works at once.
  useEffect(() => {
    window.scrollTo({ top: 0, behavior: 'instant' });
    titleRef.current.focus({ preventScroll: true });
  }, [index]);

  // The space key shows the answer. On a button or a link it keeps its normal job.
  useEffect(() => {
    const handleKeyDown = (event) => {
      if (event.code !== 'Space' || isOpen || event.target.closest('button, a, input, select, textarea')) return;
      event.preventDefault();
      toggleAnswer();
    };
    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, [isOpen]);

  return (
    <>
      <div className="mb-3 flex items-center justify-between gap-3 text-sm font-semibold">
        <button
          type="button"
          onClick={backToStart}
          className="inline-flex items-center gap-1.5 rounded text-muted-foreground hover:text-foreground"
        >
          <ArrowLeft className="size-4" aria-hidden="true" />
          Change set
        </button>
        <p aria-live="polite">
          {index + 1} of {notes.length}
        </p>
      </div>
      <div className="mb-6 h-1.5 overflow-hidden rounded-full bg-muted" aria-hidden="true">
        <div
          className="h-full rounded-full bg-primary transition-all"
          style={{ width: `${((index + 1) / notes.length) * 100}%` }}
        />
      </div>

      <Card className="sm:p-8">
        <Badge className="text-sm font-semibold">{note.category}</Badge>
        <h1 ref={titleRef} tabIndex={-1} className="mt-3 mb-8 text-2xl leading-tight font-bold wrap-anywhere outline-none sm:text-3xl">
          {note.title}
        </h1>
        {/* NoteBody leaves out all parts without content, so here it shows only the problem summary */}
        <NoteBody note={isOpen ? content : { problem_summary: content.problem_summary }} language={note.coding_language} />
        {!isOpen && (
          <p className="mt-8 rounded-md bg-muted px-4 py-3 text-sm text-muted-foreground">
            Think first: what is the idea, what are the steps, and how fast is it?
          </p>
        )}
      </Card>

      <ErrorMessage className="mt-4">{error}</ErrorMessage>
      <ReviseButtons revision={revision} />
    </>
  );
}
