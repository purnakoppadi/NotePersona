// The form of the Generate page: your notes, the style, the language, and the button.
import Button from '@/components/ui/Button';
import Card from '@/components/ui/Card';
import ChoiceCards from '@/components/ui/ChoiceCards';
import ChoiceSwitch from '@/components/ui/ChoiceSwitch';
import Kbd from '@/components/ui/Kbd';
import Textarea from '@/components/ui/Textarea';
import { CODING_LANGUAGES, STYLES } from '@/constants/options';
import NoteInput from './NoteInput';

export default function NoteForm({ generator }) {
  const { form, changeForm, canSubmit, loading, submit } = generator;

  const handleSubmit = (event) => {
    event.preventDefault();
    submit();
  };

  // Ctrl+Enter (Cmd+Enter on a Mac) does the same as the button
  const handleKeyDown = (event) => {
    if (event.key === 'Enter' && (event.ctrlKey || event.metaKey)) handleSubmit(event);
  };

  return (
    <form onSubmit={handleSubmit} onKeyDown={handleKeyDown}>
      <Card className="flex flex-col gap-5">
        <NoteInput generator={generator} />

        <div>
          <h2 className="mb-1.5 font-sans text-sm font-semibold">Note style</h2>
          <ChoiceCards label="Note style" options={STYLES} value={form.style} onChange={(style) => changeForm({ style })} />
        </div>

        <div>
          <h2 className="mb-1.5 font-sans text-sm font-semibold">Programming language</h2>
          <ChoiceSwitch
            label="Programming language"
            options={CODING_LANGUAGES}
            value={form.coding_language}
            onChange={(language) => changeForm({ coding_language: language })}
          />
        </div>

        <div>
          <label htmlFor="custom-instructions" className="mb-1.5 block text-sm font-semibold">
            Custom instructions (optional)
          </label>
          <Textarea
            id="custom-instructions"
            rows={2}
            value={form.custom_instructions}
            onChange={(event) => changeForm({ custom_instructions: event.target.value })}
            placeholder="For example: avoid recursion, add a dry run"
          />
        </div>

        <div>
          <Button type="submit" size="lg" loading={loading} disabled={!canSubmit} className="w-full">
            Create note
          </Button>
          <p className="mt-2 hidden text-center text-xs text-muted-foreground lg:block">
            or press <Kbd>Ctrl</Kbd> + <Kbd>Enter</Kbd>
          </p>
        </div>
      </Card>
    </form>
  );
}
