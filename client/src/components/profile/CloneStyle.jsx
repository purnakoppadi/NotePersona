// Clone My Style: Gemini reads one note of the user and turns the way of writing into instructions.
import { useState } from 'react';
import Button from '@/components/ui/Button';
import ErrorMessage from '@/components/ui/ErrorMessage';
import Textarea from '@/components/ui/Textarea';

export default function CloneStyle({ noteStyle }) {
  const { busy, done, error, clone } = noteStyle;
  const [sampleNote, setSampleNote] = useState('');

  return (
    <div className="rounded-md border border-border bg-background p-4">
      <h3 className="font-bold">Clone My Style</h3>
      <p id="clone-help" className="mt-1 text-sm text-muted-foreground">
        Paste one note that you wrote yourself. Gemini looks at how you write, for example short points, symbols or full
        sentences. Then it writes rules for this into "Custom instructions" and replaces the text there. You can change
        the rules before you save.
      </p>
      <Textarea
        aria-label="A note that you wrote yourself"
        aria-describedby="clone-help"
        rows={4}
        value={sampleNote}
        onChange={(event) => setSampleNote(event.target.value)}
        placeholder="Paste your own note here..."
        className="mt-3 bg-card"
      />
      <ErrorMessage className="mt-3">{error?.name === 'clone' && error.text}</ErrorMessage>
      <div className="mt-3 flex flex-wrap items-center gap-3">
        <Button
          variant="outline"
          loading={busy === 'clone'}
          disabled={busy !== '' || !sampleNote.trim()}
          onClick={() => clone(sampleNote)}
        >
          Clone My Style
        </Button>
        <p role="status" className="text-sm font-semibold text-success">
          {done === 'clone' && 'Your rules are in "Custom instructions" now. Check them, then click Save.'}
        </p>
      </div>
    </div>
  );
}
