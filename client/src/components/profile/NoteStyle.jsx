// How new notes should look: style, language and custom instructions.
import { Check } from 'lucide-react';
import Button from '@/components/ui/Button';
import ChoiceCards from '@/components/ui/ChoiceCards';
import ChoiceSwitch from '@/components/ui/ChoiceSwitch';
import ErrorMessage from '@/components/ui/ErrorMessage';
import LoadError from '@/components/ui/LoadError';
import Skeleton from '@/components/ui/Skeleton';
import Textarea from '@/components/ui/Textarea';
import { CODING_LANGUAGES, STYLES } from '@/constants/options';
import { useAppData } from '@/context/AppDataContext';
import CloneStyle from './CloneStyle';

export default function NoteStyle({ noteStyle }) {
  const { profile, profileError, loadProfile } = useAppData();
  const { form, change, busy, done, error, hasChanges, save } = noteStyle;

  if (!profile) {
    return profileError ? <LoadError message={profileError} onRetry={loadProfile} /> : <Skeleton className="h-96" />;
  }

  const handleSubmit = (event) => {
    event.preventDefault();
    save();
  };

  return (
    <form onSubmit={handleSubmit} className="flex flex-col gap-6">
      <div>
        <h3 className="mb-1.5 font-sans text-sm font-semibold">Default style</h3>
        <ChoiceCards
          label="Default style"
          options={STYLES}
          value={form.default_style}
          onChange={(style) => change({ default_style: style })}
        />
      </div>

      <div>
        <h3 className="mb-1.5 font-sans text-sm font-semibold">Programming language</h3>
        <ChoiceSwitch
          label="Programming language"
          options={CODING_LANGUAGES}
          value={form.coding_language}
          onChange={(language) => change({ coding_language: language })}
        />
      </div>

      <div>
        <label htmlFor="profile-instructions" className="mb-1.5 block text-sm font-semibold">
          Custom instructions
        </label>
        <Textarea
          id="profile-instructions"
          rows={5}
          maxLength={2000}
          value={form.custom_instructions}
          onChange={(event) => change({ custom_instructions: event.target.value })}
          placeholder="For example: always add a dry run, avoid recursion, point out off-by-one errors"
        />
      </div>

      <CloneStyle noteStyle={noteStyle} />

      <ErrorMessage>{error?.name === 'save' && error.text}</ErrorMessage>
      <div className="flex items-center gap-3">
        <Button type="submit" loading={busy === 'save'} disabled={!hasChanges || busy !== ''}>
          Save
        </Button>
        <p role="status" className="flex items-center gap-1.5 text-sm font-semibold text-success">
          {done === 'save' && (
            <>
              <Check className="size-4" aria-hidden="true" />
              Saved
            </>
          )}
        </p>
      </div>
    </form>
  );
}
