// The content of a note, part by part. My Notes, Quick Revise and Generate all use it.
import { cleanBulletText, formatMultilineText, noteSections, textBlocks } from '@/utils/noteText';
import CodeBlock from './CodeBlock';
import Flowchart from './Flowchart';
import SolutionTabs from './SolutionTabs';

export default function NoteBody({ note, language }) {
  return (
    <div className="flex flex-col gap-10">
      {noteSections(note).map((section) => (
        <section key={section.id} aria-labelledby={`note-${section.id}`}>
          {/* tabIndex={-1}: the contents list can move the keyboard focus to this heading */}
          <h2 id={`note-${section.id}`} tabIndex={-1} className="mb-3 scroll-mt-20 text-xl font-bold outline-none lg:scroll-mt-6">
            {section.title}
          </h2>
          <SectionContent id={section.id} note={note} language={language} />
        </section>
      ))}
    </div>
  );
}

function SectionContent({ id, note, language }) {
  switch (id) {
    case 'summary':
      return <Text text={note.problem_summary} />;
    case 'intuition':
      return <Text text={note.optimal ? note.core_intuition : formatMultilineText(note.core_intuition)} />;
    case 'solutions':
      return <SolutionTabs note={note} language={language} />;
    case 'dryRun':
      return (
        <pre className="rounded-md bg-muted p-4 font-mono text-sm leading-6 whitespace-pre-wrap wrap-anywhere">
          {note.dry_run}
        </pre>
      );
    case 'traps':
      return <List items={note.edge_cases_or_traps} />;
    case 'takeaways':
      return <List items={note.key_takeaways} />;
    case 'diagram':
      return <Flowchart code={note.mermaid_diagram} />;
    // The next three parts are only in old notes
    case 'approach':
      return <Text text={formatMultilineText(note.key_formula_or_approach)} />;
    case 'complexity':
      return <p className="font-mono text-lg font-semibold wrap-anywhere">{note.time_space_complexity}</p>;
    case 'example':
      return <CodeBlock code={note.code_or_example} language={language} title={language} />;
    default:
      return null;
  }
}

// About 65 letters in one line are the most comfortable to read
function Text({ text }) {
  return (
    <div className="max-w-[65ch] space-y-3 leading-7 wrap-anywhere">
      {textBlocks(text).map((block, index) =>
        Array.isArray(block) ? <List key={index} items={block} /> : <p key={index}>{block}</p>
      )}
    </div>
  );
}

function List({ items }) {
  return (
    <ul className="max-w-[65ch] list-disc space-y-2 pl-5 leading-7 wrap-anywhere marker:text-muted-foreground">
      {items.map((item, index) => (
        <li key={index}>{cleanBulletText(item)}</li>
      ))}
    </ul>
  );
}
