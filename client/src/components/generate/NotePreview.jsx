// The new note with the buttons Save, Regenerate and Copy.
import { Check, ClipboardCopy, RefreshCw } from 'lucide-react';
import NoteBody from '@/components/notes/NoteBody';
import Badge from '@/components/ui/Badge';
import Button from '@/components/ui/Button';
import Card from '@/components/ui/Card';
import ErrorMessage from '@/components/ui/ErrorMessage';
import { toast } from '@/components/ui/Toast';
import { noteToMarkdown } from '@/utils/noteText';

export default function NotePreview({ generator }) {
  const { result, submit, canSubmit, save, saving, saved, saveError } = generator;
  const { note, meta } = result;

  const copyMarkdown = async () => {
    try {
      await navigator.clipboard.writeText(noteToMarkdown(note, meta));
      toast.success('Copied as Markdown');
    } catch {
      toast.error('Your browser blocked the clipboard.');
    }
  };

  return (
    <Card className="sm:p-8">
      <header className="mb-8 border-b border-border pb-6">
        <h2 className="text-2xl leading-tight font-bold wrap-anywhere sm:text-3xl">{note.title}</h2>
        <div className="mt-3 flex flex-wrap gap-2">
          <Badge className="text-sm font-semibold">{note.category}</Badge>
          {note.pattern_or_topic && <Badge className="text-sm">{note.pattern_or_topic}</Badge>}
        </div>
        {note.tags?.length > 0 && (
          <p className="mt-3 text-sm text-muted-foreground">{note.tags.map((tag) => `#${tag}`).join(' ')}</p>
        )}

        <div className="mt-5 flex flex-wrap gap-2">
          <Button variant={saved ? 'outline' : 'primary'} loading={saving} disabled={saved} onClick={save}>
            {saved && <Check className="size-4 text-success" aria-hidden="true" />}
            {saved ? 'Saved' : 'Save note'}
          </Button>
          <Button variant="outline" disabled={!canSubmit} onClick={submit}>
            <RefreshCw className="size-4" aria-hidden="true" />
            Regenerate
          </Button>
          <Button variant="ghost" onClick={copyMarkdown}>
            <ClipboardCopy className="size-4" aria-hidden="true" />
            Copy as Markdown
          </Button>
        </div>
        <ErrorMessage className="mt-4">{saveError}</ErrorMessage>
      </header>

      <NoteBody note={note} language={meta.coding_language} />
    </Card>
  );
}
