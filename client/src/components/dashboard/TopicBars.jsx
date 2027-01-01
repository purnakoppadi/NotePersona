// The topics with the most notes. A click opens the folder in My Notes.
import { Link } from 'react-router-dom';
import Card, { CardTitle } from '@/components/ui/Card';

const MAX_TOPICS = 8;

export default function TopicBars({ topics }) {
  const highest = topics[0]?.count || 1;

  return (
    <Card>
      <div className="mb-3 flex items-baseline justify-between gap-3">
        <CardTitle>Topics</CardTitle>
        {topics.length > MAX_TOPICS && (
          <Link to="/app/notes" className="text-sm font-semibold text-primary underline-offset-4 hover:underline">
            All {topics.length} topics
          </Link>
        )}
      </div>

      {topics.length === 0 && <p className="text-sm text-muted-foreground">Your notes will be counted here.</p>}
      <ul className="-mx-2">
        {topics.slice(0, MAX_TOPICS).map((topic) => (
          <li key={topic.category}>
            <Link
              to={`/app/notes?folder=${encodeURIComponent(topic.category)}`}
              className="group block rounded-md px-2 py-1.5 hover:bg-muted"
            >
              <span className="flex justify-between gap-3 text-sm">
                <span className="truncate font-medium">{topic.category}</span>
                <span className="text-muted-foreground">{topic.count}</span>
              </span>
              <span className="mt-1 block h-1.5 rounded-full bg-muted group-hover:bg-border">
                <span
                  style={{ width: `${(topic.count / highest) * 100}%` }}
                  className="block h-full rounded-full bg-muted-foreground/60 group-hover:bg-primary"
                />
              </span>
            </Link>
          </li>
        ))}
      </ul>
    </Card>
  );
}
