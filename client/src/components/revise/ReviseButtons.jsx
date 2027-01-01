// The buttons under a card. They stay at the bottom of the screen, also when the note is long.
import { cn } from 'cn';
import { ArrowLeft, ArrowRight, Check } from 'lucide-react';
import Button from '@/components/ui/Button';
import Kbd from '@/components/ui/Kbd';

export default function ReviseButtons({ revision }) {
  const { notes, index, isOpen, toggleAnswer, revisedIds, busy, openCard, markRevised } = revision;
  const isRevised = revisedIds.includes(notes[index].id);
  const isLast = index === notes.length - 1;

  return (
    <div className="sticky bottom-0 z-10 mt-4 border-t border-border bg-background py-3">
      <div className="grid grid-cols-[auto_1fr_1fr_auto] gap-2 sm:flex sm:justify-between">
        <Button
          variant="outline"
          disabled={index === 0 || busy}
          onClick={() => openCard(index - 1)}
          aria-label="Previous"
          className="px-3 sm:px-4"
        >
          <ArrowLeft className="size-4" aria-hidden="true" />
          <span className="hidden sm:inline">Previous</span>
        </Button>
        <div className="contents sm:flex sm:gap-2">
          <Button variant={isOpen ? 'outline' : 'primary'} onClick={toggleAnswer} className="px-2 sm:px-4">
            {isOpen ? 'Hide answer' : 'Show answer'}
          </Button>
          <Button
            variant={isOpen && !isRevised ? 'primary' : 'outline'}
            loading={busy}
            disabled={isRevised}
            onClick={markRevised}
            className="px-2 sm:px-4"
          >
            {isRevised && <Check className="size-4 text-success" aria-hidden="true" />}
            {isRevised ? 'Revised' : 'Mark revised'}
          </Button>
        </div>
        <Button
          variant="outline"
          disabled={busy}
          onClick={() => openCard(index + 1)}
          aria-label={isLast ? 'Finish' : 'Next'}
          className="px-3 sm:px-4"
        >
          <span className="hidden sm:inline">{isLast ? 'Finish' : 'Next'}</span>
          <ArrowRight className="size-4" aria-hidden="true" />
        </Button>
      </div>
      <p className={cn('mt-2 hidden text-center text-xs text-muted-foreground lg:block', isOpen && 'invisible')}>
        <Kbd>Space</Kbd> shows the answer
      </p>
    </div>
  );
}
