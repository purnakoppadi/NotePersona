// The Quick Revise page: the start screen, then one card after the other, then the end screen.
import ReviseCard from '@/components/revise/ReviseCard';
import ReviseEnd from '@/components/revise/ReviseEnd';
import ReviseStart from '@/components/revise/ReviseStart';
import { useRevision } from '@/hooks/useRevision';

export default function RevisePage() {
  const revision = useRevision();
  const { notes, index } = revision;

  return (
    <div className="mx-auto max-w-3xl">
      {!notes && <ReviseStart revision={revision} />}
      {notes && index < notes.length && <ReviseCard revision={revision} />}
      {notes && index >= notes.length && <ReviseEnd revision={revision} />}
    </div>
  );
}
