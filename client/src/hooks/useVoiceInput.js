// Turns speech into text with the browser. Every finished sentence goes to onWords.
import { useEffect, useRef, useState } from 'react';

const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition;

const ERRORS = {
  'not-allowed': 'The microphone is blocked. Allow it next to the address bar of your browser, then try again.',
  'audio-capture': 'We could not find a microphone.',
  'no-speech': 'We did not hear anything. Please try again.',
  network: 'The speech service of your browser is not reachable. Please check your internet connection.',
};

export function useVoiceInput(onWords) {
  const [isRecording, setIsRecording] = useState(false);
  const [liveText, setLiveText] = useState(''); // the words of a sentence that is not finished yet
  const [error, setError] = useState('');
  const recorderRef = useRef(null);

  const stop = () => recorderRef.current?.stop();

  // Stops when the user opens another page or another way to add notes
  useEffect(() => stop, []);

  const start = () => {
    const recorder = new SpeechRecognition();
    recorder.continuous = true;
    recorder.interimResults = true;
    recorder.lang = 'en-US';

    recorder.onresult = (event) => {
      let finished = '';
      let unfinished = '';
      for (let i = event.resultIndex; i < event.results.length; i += 1) {
        const words = event.results[i][0].transcript;
        if (event.results[i].isFinal) finished += `${words.trim()} `;
        else unfinished += words;
      }
      if (finished) onWords(finished.trim());
      setLiveText(unfinished);
    };
    recorder.onerror = (event) => setError(ERRORS[event.error] || 'Voice input did not work. Please try again.');
    recorder.onend = () => {
      setIsRecording(false);
      setLiveText('');
    };

    recorder.start();
    recorderRef.current = recorder;
    setError('');
    setIsRecording(true);
  };

  return { isSupported: Boolean(SpeechRecognition), isRecording, liveText, error, start, stop };
}
