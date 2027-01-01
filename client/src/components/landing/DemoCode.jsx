// The code of the sample note. The lines that decide the speed have a colored background.
import { cn } from 'cn';

export default function DemoCode({ code, markedLines, isSlow }) {
  const markColor = isSlow ? 'bg-slow/25' : 'bg-primary/40';

  return (
    <pre className="overflow-x-auto rounded-md border border-border bg-code py-3 text-[11px] leading-5 tracking-tight text-code-foreground sm:text-[13px] sm:leading-6 sm:tracking-normal">
      <code className="block w-max min-w-full">
        {code.split('\n').map((line, index) => (
          <span key={index} className={cn('block px-2 sm:px-4', markedLines.includes(index + 1) && markColor)}>
            {line}
          </span>
        ))}
      </code>
    </pre>
  );
}
