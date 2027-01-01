// The end of a round: how many notes were revised, and what to do next.
import { Link } from 'react-router-dom';
import Button, { buttonStyles } from '@/components/ui/Button';
import Card from '@/components/ui/Card';
import PageHeader from '@/components/ui/PageHeader';

export default function ReviseEnd({ revision }) {
  const { notes, revisedIds, backToStart } = revision;

  return (
    <>
      <PageHeader title="Quick Revise" description="This round is finished." />
      <Card className="sm:p-8">
        <p role="status">
          <span className="mr-1 font-heading text-5xl font-bold">{revisedIds.length}</span>{' '}
          of {notes.length} {notes.length === 1 ? 'note' : 'notes'} revised
        </p>
        <div className="mt-6 flex flex-wrap gap-2">
          <Button onClick={backToStart}>Revise again</Button>
          <Link to="/app/notes" className={buttonStyles('outline')}>
            Go to My Notes
          </Link>
        </div>
      </Card>
    </>
  );
}
