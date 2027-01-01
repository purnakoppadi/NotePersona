// The logo: a blue square with a notebook, and the name of the app.
import { NotebookPen } from 'lucide-react';

export default function Logo() {
  return (
    <span className="inline-flex items-center gap-2.5">
      <span className="flex size-8 items-center justify-center rounded-md bg-primary text-primary-foreground">
        <NotebookPen className="size-4" aria-hidden="true" />
      </span>
      <span className="font-heading text-lg font-bold">NotePersona</span>
    </span>
  );
}
