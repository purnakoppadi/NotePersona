// Code with colors, line numbers and a copy button. Long lines scroll inside the box, never the page.
import { useState } from 'react';
import { Check, Copy } from 'lucide-react';
import { highlightCode } from '@/utils/highlightCode';

export default function CodeBlock({ code, language, title }) {
  const [copied, setCopied] = useState(false);
  const cleanCode = (code || '').trimEnd();
  const lineNumbers = cleanCode.split('\n').map((_, index) => index + 1);

  const copyCode = async () => {
    try {
      await navigator.clipboard.writeText(cleanCode);
      setCopied(true);
      setTimeout(() => setCopied(false), 1800);
    } catch {
      // The browser can block the clipboard
    }
  };

  return (
    <div className="overflow-hidden rounded-md border border-border bg-code text-code-foreground">
      <div className="flex items-center justify-between border-b border-code-foreground/15 py-1 pr-1 pl-4 text-sm">
        <span className="text-code-foreground/70">{title}</span>
        <button
          type="button"
          onClick={copyCode}
          className="inline-flex items-center gap-1.5 rounded px-3 py-1.5 font-semibold hover:bg-code-foreground/10"
        >
          {copied ? <Check className="size-4" aria-hidden="true" /> : <Copy className="size-4" aria-hidden="true" />}
          {copied ? 'Copied' : 'Copy'}
        </button>
      </div>
      <div className="flex text-[13px] leading-6">
        <pre aria-hidden="true" className="py-3 pr-3 pl-4 text-right text-code-foreground/60 select-none">
          {lineNumbers.join('\n')}
        </pre>
        {/* The keyboard can reach the box to scroll it. highlightCode returns safe text, see its comment. */}
        <pre tabIndex={0} aria-label="Code" className="min-w-0 flex-1 overflow-x-auto py-3 pr-4 -outline-offset-2">
          <code dangerouslySetInnerHTML={{ __html: highlightCode(cleanCode, language) }} />
        </pre>
      </div>
    </div>
  );
}
