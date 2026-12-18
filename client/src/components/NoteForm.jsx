import { useEffect, useRef, useState } from 'react';
import {
  AlertTriangle,
  BookOpen,
  Calculator,
  Code2,
  Cpu,
  Eye,
  ImagePlus,
  Loader2,
  Mic,
  Sparkles,
  Square,
  Wand2,
  X,
} from 'lucide-react';
import {
  APTITUDE_TOPICS,
  CODING_LANGUAGES,
  CORE_CS_AREAS,
  SAMPLE_INPUTS,
  STYLES,
  SUBJECTS,
} from '../constants/options';

const RAW_INPUT_PLACEHOLDERS = {
  DSA: 'Paste a LeetCode/GFG problem statement, rough code snippet, or dry run...',
  Aptitude:
    'Paste an aptitude word problem, formula, or shortcut question (or use Voice Dump)...',
  'Core CS':
    'Paste OS, DBMS, Networking, or OOPs interview notes or questions...',
};

const SUBJECT_ICONS = {
  DSA: Code2,
  Aptitude: Calculator,
  'Core CS': Cpu,
};

const STYLE_ICONS = {
  cheat_sheet: BookOpen,
  visual: Eye,
  beginner: Sparkles,
  exam_trap: AlertTriangle,
};

const ALLOWED_IMAGE_TYPES = ['image/png', 'image/jpeg', 'image/webp'];
const MAX_IMAGE_BYTES = 5 * 1024 * 1024;

export default function NoteForm({
  form,
  onChange,
  imageFile,
  onImageChange,
  onSubmit,
  loading,
  error,
}) {
  const [isRecording, setIsRecording] = useState(false);
  const [interimText, setInterimText] = useState('');
  const [speechNotice, setSpeechNotice] = useState('');
  const [mediaNotice, setMediaNotice] = useState('');
  const [isDragging, setIsDragging] = useState(false);
  const [previewUrl, setPreviewUrl] = useState('');

  const recognitionRef = useRef(null);
  const fileInputRef = useRef(null);
  const latestRawInputRef = useRef(form.raw_input);
  latestRawInputRef.current = form.raw_input;

  const speechSupported =
    typeof window !== 'undefined' &&
    Boolean(window.SpeechRecognition || window.webkitSpeechRecognition);

  useEffect(() => {
    if (!imageFile) {
      setPreviewUrl('');
      return;
    }
    const url = URL.createObjectURL(imageFile);
    setPreviewUrl(url);
    return () => URL.revokeObjectURL(url);
  }, [imageFile]);

  useEffect(() => {
    return () => {
      if (recognitionRef.current) {
        try {
          recognitionRef.current.stop();
        } catch {
          // Ignore cleanup errors
        }
      }
    };
  }, []);

  const handleLoadSample = () => {
    onChange({ raw_input: SAMPLE_INPUTS[form.subject] || '' });
  };

  const toggleVoiceDump = () => {
    setSpeechNotice('');

    if (!speechSupported) {
      setSpeechNotice(
        'Voice input is not supported in this browser. Try Chrome, Edge, or Safari.'
      );
      return;
    }

    if (isRecording && recognitionRef.current) {
      recognitionRef.current.stop();
      setIsRecording(false);
      setInterimText('');
      return;
    }

    const SpeechRecognition =
      window.SpeechRecognition || window.webkitSpeechRecognition;
    const recognition = new SpeechRecognition();
    recognition.continuous = true;
    recognition.interimResults = true;
    recognition.lang = 'en-US';

    recognition.onresult = (event) => {
      let finalChunk = '';
      let interimChunk = '';

      for (let i = event.resultIndex; i < event.results.length; i += 1) {
        const transcript = event.results[i][0].transcript;
        if (event.results[i].isFinal) {
          finalChunk += `${transcript.trim()} `;
        } else {
          interimChunk += transcript;
        }
      }

      if (finalChunk.trim()) {
        const base = latestRawInputRef.current;
        const separator = base && !/\s$/.test(base) ? ' ' : '';
        onChange({ raw_input: `${base}${separator}${finalChunk.trim()}` });
      }
      setInterimText(interimChunk);
    };

    recognition.onerror = (event) => {
      setSpeechNotice(`Voice error: ${event.error || 'microphone unavailable'}`);
      setIsRecording(false);
      setInterimText('');
    };

    recognition.onend = () => {
      setIsRecording(false);
      setInterimText('');
    };

    recognitionRef.current = recognition;
    recognition.start();
    setIsRecording(true);
  };

  const validateAndAttachFile = (file) => {
    setMediaNotice('');
    if (!file) return;

    if (!ALLOWED_IMAGE_TYPES.includes(file.type)) {
      setMediaNotice('Unsupported file type. Please upload a PNG, JPEG, or WEBP image.');
      return;
    }
    if (file.size > MAX_IMAGE_BYTES) {
      setMediaNotice('Image is too large. Maximum file size is 5MB.');
      return;
    }
    onImageChange?.(file);
  };

  const handleDrop = (e) => {
    e.preventDefault();
    setIsDragging(false);
    const file = e.dataTransfer?.files?.[0];
    validateAndAttachFile(file);
  };

  const canSubmit = Boolean(form.raw_input.trim() || imageFile);

  return (
    <form
      onSubmit={onSubmit}
      className="flex flex-col gap-5 rounded-2xl border border-[#E2E8F0] bg-white p-5 shadow-xs dark:border-[#1E293B] dark:bg-[#111827]"
    >
      {/* Subject Selector */}
      <div>
        <div className="mb-2 flex items-center justify-between">
          <label className="text-xs font-semibold tracking-wider text-[#475569] uppercase dark:text-[#94A3B8]">
            Subject
          </label>
          <span className="text-xs text-[#475569] dark:text-[#94A3B8]">
            {SUBJECTS.find((s) => s.id === form.subject)?.hint}
          </span>
        </div>
        <div className="grid grid-cols-3 gap-2">
          {SUBJECTS.map((subject) => {
            const Icon = SUBJECT_ICONS[subject.id];
            const active = form.subject === subject.id;
            return (
              <button
                key={subject.id}
                type="button"
                onClick={() => onChange({ subject: subject.id })}
                className={`flex items-center justify-center gap-2 rounded-xl border px-3 py-2.5 text-sm font-medium transition ${
                  active
                    ? 'border-[#0F766E] bg-teal-50 text-[#0F766E] shadow-xs dark:border-[#14B8A6] dark:bg-teal-950/50 dark:text-[#14B8A6]'
                    : 'border-[#E2E8F0] bg-[#F8FAFC] text-[#475569] hover:border-slate-300 hover:text-[#0F172A] dark:border-[#1E293B] dark:bg-[#0B1120] dark:text-[#94A3B8] dark:hover:border-slate-700 dark:hover:text-[#F1F5F9]'
                }`}
              >
                <Icon className="h-4 w-4" />
                {subject.label}
              </button>
            );
          })}
        </div>
      </div>

      {/* Style Selector */}
      <div>
        <label className="mb-2 block text-xs font-semibold tracking-wider text-[#475569] uppercase dark:text-[#94A3B8]">
          Learning Style
        </label>
        <div className="grid grid-cols-1 gap-2 sm:grid-cols-2">
          {STYLES.map((style) => {
            const Icon = STYLE_ICONS[style.id];
            const active = form.style === style.id;
            return (
              <button
                key={style.id}
                type="button"
                onClick={() => onChange({ style: style.id })}
                className={`flex flex-col items-start gap-1 rounded-xl border p-3 text-left transition ${
                  active
                    ? 'border-[#0F766E] bg-teal-50 text-[#0F172A] dark:border-[#14B8A6] dark:bg-teal-950/40 dark:text-[#F1F5F9]'
                    : 'border-[#E2E8F0] bg-[#F8FAFC] text-[#475569] hover:border-slate-300 dark:border-[#1E293B] dark:bg-[#0B1120] dark:text-[#94A3B8] dark:hover:border-slate-700'
                }`}
              >
                <div className="flex items-center gap-2 text-sm font-semibold text-[#0F172A] dark:text-[#F1F5F9]">
                  <Icon
                    className={`h-4 w-4 ${
                      active
                        ? 'text-[#0F766E] dark:text-[#14B8A6]'
                        : 'text-[#475569] dark:text-[#94A3B8]'
                    }`}
                  />
                  {style.label}
                </div>
                <p className="text-xs leading-relaxed text-[#475569] dark:text-[#94A3B8]">
                  {style.description}
                </p>
              </button>
            );
          })}
        </div>
      </div>

      {/* Subject-Specific Field */}
      {form.subject === 'DSA' && (
        <div>
          <label
            htmlFor="coding-language"
            className="mb-2 block text-xs font-semibold tracking-wider text-[#475569] uppercase dark:text-[#94A3B8]"
          >
            Coding Language
          </label>
          <select
            id="coding-language"
            value={form.coding_language}
            onChange={(e) => onChange({ coding_language: e.target.value })}
            className="w-full rounded-xl border border-[#E2E8F0] bg-[#F8FAFC] px-3.5 py-2.5 text-sm text-[#0F172A] focus:border-[#0F766E] focus:outline-none dark:border-[#1E293B] dark:bg-[#0B1120] dark:text-[#F1F5F9] dark:focus:border-[#14B8A6]"
          >
            {CODING_LANGUAGES.map((lang) => (
              <option key={lang} value={lang}>
                {lang}
              </option>
            ))}
          </select>
        </div>
      )}

      {form.subject === 'Aptitude' && (
        <div>
          <label
            htmlFor="aptitude-topic"
            className="mb-2 block text-xs font-semibold tracking-wider text-[#475569] uppercase dark:text-[#94A3B8]"
          >
            Topic / Category{' '}
            <span className="font-normal lowercase opacity-75">(optional)</span>
          </label>
          <select
            id="aptitude-topic"
            value={form.topic || ''}
            onChange={(e) => onChange({ topic: e.target.value })}
            className="w-full rounded-xl border border-[#E2E8F0] bg-[#F8FAFC] px-3.5 py-2.5 text-sm text-[#0F172A] focus:border-[#0F766E] focus:outline-none dark:border-[#1E293B] dark:bg-[#0B1120] dark:text-[#F1F5F9] dark:focus:border-[#14B8A6]"
          >
            <option value="">General / Auto-detect</option>
            {APTITUDE_TOPICS.map((topic) => (
              <option key={topic} value={topic}>
                {topic}
              </option>
            ))}
          </select>
        </div>
      )}

      {form.subject === 'Core CS' && (
        <div>
          <label
            htmlFor="core-cs-area"
            className="mb-2 block text-xs font-semibold tracking-wider text-[#475569] uppercase dark:text-[#94A3B8]"
          >
            Core Subject Area{' '}
            <span className="font-normal lowercase opacity-75">(optional)</span>
          </label>
          <select
            id="core-cs-area"
            value={form.topic || ''}
            onChange={(e) => onChange({ topic: e.target.value })}
            className="w-full rounded-xl border border-[#E2E8F0] bg-[#F8FAFC] px-3.5 py-2.5 text-sm text-[#0F172A] focus:border-[#0F766E] focus:outline-none dark:border-[#1E293B] dark:bg-[#0B1120] dark:text-[#F1F5F9] dark:focus:border-[#14B8A6]"
          >
            <option value="">General / Auto-detect</option>
            {CORE_CS_AREAS.map((area) => (
              <option key={area} value={area}>
                {area}
              </option>
            ))}
          </select>
          <p className="mt-1.5 text-[11px] text-[#475569] dark:text-[#94A3B8]">
            Focuses on concepts, comparisons, and protocol/OS flows. SQL or pseudocode only appears when directly relevant to DBMS or algorithms.
          </p>
        </div>
      )}

      {/* Raw Input + Voice Dump */}
      <div>
        <div className="mb-2 flex flex-wrap items-center justify-between gap-2">
          <label
            htmlFor="raw-input"
            className="text-xs font-semibold tracking-wider text-[#475569] uppercase dark:text-[#94A3B8]"
          >
            Raw Input
          </label>
          <div className="flex items-center gap-2">
            <button
              type="button"
              onClick={toggleVoiceDump}
              className={`inline-flex items-center gap-1.5 rounded-lg border px-2.5 py-1 text-xs font-medium transition ${
                isRecording
                  ? 'border-rose-500/60 bg-rose-50 text-rose-700 dark:bg-rose-950/40 dark:text-rose-200'
                  : 'border-[#E2E8F0] bg-white text-[#475569] hover:border-[#0F766E]/50 hover:text-[#0F172A] dark:border-[#1E293B] dark:bg-[#0B1120] dark:text-[#94A3B8] dark:hover:border-[#14B8A6]/50 dark:hover:text-[#F1F5F9]'
              }`}
            >
              {isRecording ? (
                <>
                  <span className="h-2 w-2 animate-pulse rounded-full bg-rose-500" />
                  <Square className="h-3 w-3 fill-current" />
                  Stop Voice
                </>
              ) : (
                <>
                  <Mic className="h-3.5 w-3.5 text-[#0F766E] dark:text-[#14B8A6]" />
                  Voice Dump
                </>
              )}
            </button>

            <button
              type="button"
              onClick={handleLoadSample}
              className="inline-flex items-center gap-1.5 rounded-lg border border-[#E2E8F0] bg-white px-2.5 py-1 text-xs font-medium text-[#475569] transition hover:border-[#0F766E]/50 hover:text-[#0F172A] dark:border-[#1E293B] dark:bg-[#0B1120] dark:text-[#94A3B8] dark:hover:border-[#14B8A6]/50 dark:hover:text-[#F1F5F9]"
            >
              <Wand2 className="h-3.5 w-3.5 text-[#0F766E] dark:text-[#14B8A6]" />
              Load {form.subject} sample
            </button>
          </div>
        </div>

        <textarea
          id="raw-input"
          rows={6}
          value={form.raw_input}
          onChange={(e) => onChange({ raw_input: e.target.value })}
          placeholder={
            RAW_INPUT_PLACEHOLDERS[form.subject] || RAW_INPUT_PLACEHOLDERS.DSA
          }
          className="w-full rounded-xl border border-[#E2E8F0] bg-[#F8FAFC] px-3.5 py-3 text-sm leading-relaxed text-[#0F172A] placeholder-slate-400 focus:border-[#0F766E] focus:outline-none dark:border-[#1E293B] dark:bg-[#0B1120] dark:text-[#F1F5F9] dark:placeholder-slate-500 dark:focus:border-[#14B8A6]"
        />

        {interimText && (
          <p className="mt-1.5 text-xs text-[#0F766E] italic dark:text-[#14B8A6]">
            Listening: {interimText}
          </p>
        )}

        {speechNotice && (
          <p className="mt-1.5 text-xs text-amber-700 dark:text-amber-300">
            {speechNotice}
          </p>
        )}
      </div>

      {/* Screenshot / Scribble Upload */}
      <div>
        <div className="mb-2 flex items-center justify-between">
          <span className="text-xs font-semibold tracking-wider text-[#475569] uppercase dark:text-[#94A3B8]">
            Screenshot / Whiteboard Upload{' '}
            <span className="font-normal lowercase opacity-75">(optional)</span>
          </span>
          <span className="text-[11px] text-[#475569] dark:text-[#94A3B8]">
            PNG, JPEG, WEBP · max 5MB
          </span>
        </div>

        {!imageFile ? (
          <div
            onDragOver={(e) => {
              e.preventDefault();
              setIsDragging(true);
            }}
            onDragLeave={() => setIsDragging(false)}
            onDrop={handleDrop}
            onClick={() => fileInputRef.current?.click()}
            role="button"
            tabIndex={0}
            onKeyDown={(e) => {
              if (e.key === 'Enter' || e.key === ' ') {
                e.preventDefault();
                fileInputRef.current?.click();
              }
            }}
            className={`flex cursor-pointer items-center justify-center gap-2.5 rounded-xl border border-dashed px-4 py-3 text-xs transition ${
              isDragging
                ? 'border-[#0F766E] bg-teal-50 text-[#0F766E] dark:border-[#14B8A6] dark:bg-teal-950/30 dark:text-[#14B8A6]'
                : 'border-[#CBD5E1] bg-[#F8FAFC] text-[#475569] hover:border-[#0F766E]/60 hover:text-[#0F172A] dark:border-[#1E293B] dark:bg-[#0B1120] dark:text-[#94A3B8] dark:hover:border-[#14B8A6]/60 dark:hover:text-[#F1F5F9]'
            }`}
          >
            <ImagePlus className="h-4 w-4 text-[#0F766E] dark:text-[#14B8A6]" />
            <span>Drop a screenshot/scribble here or click to upload</span>
          </div>
        ) : (
          <div className="flex items-center justify-between gap-3 rounded-xl border border-[#E2E8F0] bg-[#F8FAFC] p-2.5 dark:border-[#1E293B] dark:bg-[#0B1120]">
            <div className="flex items-center gap-3 overflow-hidden">
              {previewUrl && (
                <img
                  src={previewUrl}
                  alt="Uploaded note preview"
                  className="h-12 w-12 shrink-0 rounded-lg border border-[#E2E8F0] object-cover dark:border-[#1E293B]"
                />
              )}
              <div className="min-w-0">
                <p className="truncate text-xs font-medium text-[#0F172A] dark:text-[#F1F5F9]">
                  {imageFile.name}
                </p>
                <p className="text-[11px] text-[#475569] dark:text-[#94A3B8]">
                  {(imageFile.size / 1024).toFixed(1)} KB · Image ready for extraction
                </p>
              </div>
            </div>

            <button
              type="button"
              aria-label="Remove image"
              onClick={() => {
                onImageChange?.(null);
                if (fileInputRef.current) fileInputRef.current.value = '';
              }}
              className="rounded-lg border border-[#E2E8F0] bg-white p-1.5 text-[#475569] hover:text-[#0F172A] dark:border-[#1E293B] dark:bg-[#111827] dark:text-[#94A3B8] dark:hover:text-[#F1F5F9]"
            >
              <X className="h-3.5 w-3.5" />
            </button>
          </div>
        )}

        <input
          ref={fileInputRef}
          type="file"
          accept="image/png,image/jpeg,image/webp"
          className="hidden"
          onChange={(e) => validateAndAttachFile(e.target.files?.[0])}
        />

        {mediaNotice && (
          <p className="mt-1.5 text-xs text-rose-600 dark:text-rose-400">
            {mediaNotice}
          </p>
        )}
      </div>

      {/* Custom Instructions */}
      <div>
        <label
          htmlFor="custom-instructions"
          className="mb-2 block text-xs font-semibold tracking-wider text-[#475569] uppercase dark:text-[#94A3B8]"
        >
          Custom Instructions{' '}
          <span className="font-normal lowercase opacity-75">(optional)</span>
        </label>
        <input
          id="custom-instructions"
          type="text"
          value={form.custom_instructions}
          onChange={(e) => onChange({ custom_instructions: e.target.value })}
          placeholder="e.g., Avoid recursion, include a numeric dry run"
          className="w-full rounded-xl border border-[#E2E8F0] bg-[#F8FAFC] px-3.5 py-2.5 text-sm text-[#0F172A] placeholder-slate-400 focus:border-[#0F766E] focus:outline-none dark:border-[#1E293B] dark:bg-[#0B1120] dark:text-[#F1F5F9] dark:placeholder-slate-500 dark:focus:border-[#14B8A6]"
        />
      </div>

      {error && (
        <div
          role="alert"
          className="rounded-xl border border-rose-500/30 bg-rose-50 px-4 py-3 text-sm text-rose-700 dark:bg-rose-950/30 dark:text-rose-300"
        >
          {error}
        </div>
      )}

      <button
        type="submit"
        disabled={loading || !canSubmit}
        className="inline-flex items-center justify-center gap-2 rounded-xl bg-[#0F766E] px-5 py-3 text-sm font-semibold text-white shadow-xs transition hover:bg-[#0D9488] disabled:cursor-not-allowed disabled:opacity-50 dark:bg-[#14B8A6] dark:text-[#0B1120] dark:hover:bg-teal-400"
      >
        {loading ? (
          <>
            <Loader2 className="h-4 w-4 animate-spin" />
            {imageFile ? 'Analyzing Image & Generating...' : 'Generating Note...'}
          </>
        ) : (
          <>
            <Sparkles className="h-4 w-4" />
            Generate Note
          </>
        )}
      </button>
    </form>
  );
}
