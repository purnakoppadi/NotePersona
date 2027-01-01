// Gray boxes in the shape of a note. Shown while Gemini writes the note.
import Card from '@/components/ui/Card';
import Skeleton from '@/components/ui/Skeleton';

export default function NoteSkeleton({ text }) {
  return (
    <Card role="status" className="flex flex-col gap-8 sm:p-8">
      <p className="flex items-center gap-2 text-sm font-semibold text-slow-text">
        <span className="size-2 animate-pulse rounded-full bg-slow" aria-hidden="true" />
        {text}
      </p>

      <Skeleton className="h-9 w-3/5" />
      <TextLines />
      <TextLines />

      <div className="flex flex-col gap-4">
        <Skeleton className="h-6 w-28" />
        <Skeleton className="h-10" />
        <Skeleton className="h-60" />
      </div>
      <TextLines />
    </Card>
  );
}

// A heading and three lines of text
function TextLines() {
  return (
    <div className="flex flex-col gap-3">
      <Skeleton className="h-6 w-40" />
      <Skeleton className="h-4" />
      <Skeleton className="h-4" />
      <Skeleton className="h-4 w-2/3" />
    </div>
  );
}
