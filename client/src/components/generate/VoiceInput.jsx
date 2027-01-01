// Speak, and the browser writes your words into the text field.
import { Mic, Square } from 'lucide-react';
import Button from '@/components/ui/Button';
import ErrorMessage from '@/components/ui/ErrorMessage';
import { useVoiceInput } from '@/hooks/useVoiceInput';

export default function VoiceInput({ onWords }) {
  const { isSupported, isRecording, liveText, error, start, stop } = useVoiceInput(onWords);

  if (!isSupported) {
    return (
      <p className="rounded-md bg-warning/20 px-4 py-3 text-sm text-warning-text">
        Your browser cannot turn speech into text. Please use Chrome, Edge or Safari, or type your notes.
      </p>
    );
  }

  return (
    <div className="flex flex-col items-center gap-3 rounded-md border border-dashed border-border px-4 py-6 text-center">
      <Button variant="outline" onClick={isRecording ? stop : start}>
        {isRecording ? (
          <Square className="size-4 fill-current" aria-hidden="true" />
        ) : (
          <Mic className="size-4" aria-hidden="true" />
        )}
        {isRecording ? 'Stop' : 'Start speaking'}
      </Button>
      {isRecording ? (
        <p aria-live="polite" className="text-sm font-medium text-slow-text">
          {liveText || 'Listening...'}
        </p>
      ) : (
        <p className="text-sm text-muted-foreground">Speak in English, as if you explain the solution to a friend.</p>
      )}
      <ErrorMessage className="text-left">{error}</ErrorMessage>
    </div>
  );
}
