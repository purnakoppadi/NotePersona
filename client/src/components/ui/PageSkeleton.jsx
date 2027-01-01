// Gray boxes in the shape of a page. Shown while the code or the data of a page is loading.
import Skeleton from './Skeleton';

export default function PageSkeleton() {
  return (
    <div role="status" aria-label="Loading" className="flex flex-col gap-4">
      <Skeleton className="mb-3 h-10 w-56" />
      <Skeleton className="h-36" />
      <div className="grid gap-4 md:grid-cols-2">
        <Skeleton className="h-64" />
        <Skeleton className="h-64" />
      </div>
    </div>
  );
}
