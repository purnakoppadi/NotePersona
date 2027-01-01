// The big input area with three ways: type, speak or add a photo.
// All three belong to the same note, so nothing is lost when you switch.
import { Image, Mic, Type } from 'lucide-react';
import ChoiceSwitch from '@/components/ui/ChoiceSwitch';
import Textarea from '@/components/ui/Textarea';
import { SAMPLE_INPUT } from '@/constants/options';
import PhotoInput from './PhotoInput';
import VoiceInput from './VoiceInput';

const WAYS = [
  { value: 'text', label: 'Text', icon: Type },
  { value: 'voice', label: 'Voice', icon: Mic },
  { value: 'photo', label: 'Photo', icon: Image },
];

const TEXT_FIELDS = {
  text: { label: 'Your notes', rows: 10, placeholder: 'Paste a problem, your rough notes or your code...' },
  voice: { label: 'Your words', rows: 5, placeholder: 'Your words appear here. You can correct them.' },
  photo: { label: 'Something to add? (optional)', rows: 3, placeholder: 'For example: explain the second solution' },
};

const LINK = 'rounded font-semibold text-primary underline-offset-4 hover:underline';

export default function NoteInput({ generator }) {
  const { form, changeForm, addWords, photo, setPhoto, inputWay, setInputWay } = generator;
  const field = TEXT_FIELDS[inputWay];

  return (
    <div className="flex flex-col gap-4">
      <ChoiceSwitch label="How to add your notes" options={WAYS} value={inputWay} onChange={setInputWay} />

      {inputWay === 'voice' && <VoiceInput onWords={addWords} />}
      {inputWay === 'photo' && <PhotoInput photo={photo} onChange={setPhoto} />}

      <div>
        <label htmlFor="raw-input" className="mb-1.5 block text-sm font-semibold">
          {field.label}
        </label>
        <Textarea
          id="raw-input"
          rows={field.rows}
          placeholder={field.placeholder}
          value={form.raw_input}
          onChange={(event) => changeForm({ raw_input: event.target.value })}
        />
        {inputWay === 'text' && !form.raw_input && (
          <p className="mt-2 text-sm text-muted-foreground">
            No idea yet?{' '}
            <button type="button" onClick={() => changeForm({ raw_input: SAMPLE_INPUT })} className={LINK}>
              Use an example
            </button>
          </p>
        )}
        {inputWay !== 'photo' && photo && (
          <p className="mt-2 text-sm wrap-anywhere text-muted-foreground">
            Your photo {photo.name} is sent too.{' '}
            <button type="button" onClick={() => setPhoto(null)} className={LINK}>
              Remove photo
            </button>
          </p>
        )}
      </div>
    </div>
  );
}
