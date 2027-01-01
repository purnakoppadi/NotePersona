// The folders of My Notes: the category, how many notes are inside, and how many were never revised.
import { Link } from 'react-router-dom';

export default function FolderGrid({ folders, searchWith }) {
  // As many columns as fit. 17rem is wide enough for the longest category in one line.
  return (
    <ul className="grid grid-cols-[repeat(auto-fill,minmax(min(17rem,100%),1fr))] gap-3">
      {folders.map((folder) => (
        <li key={folder.name}>
          <Link
            to={{ search: searchWith('folder', folder.name) }}
            className="block h-full rounded-lg border border-border bg-card p-5 transition-colors hover:border-primary/60"
          >
            <span className="block font-heading text-lg leading-tight font-bold">{folder.name}</span>
            <span className="mt-3 flex items-baseline justify-between gap-3 text-sm text-muted-foreground">
              <span>
                <span className="mr-1.5 font-heading text-2xl leading-none font-bold text-foreground">{folder.count}</span>
                {folder.count === 1 ? 'note' : 'notes'}
              </span>
              {folder.notRevised > 0 ? (
                <span>{folder.notRevised} not revised</span>
              ) : (
                <span className="font-medium text-success">All revised</span>
              )}
            </span>
          </Link>
        </li>
      ))}
    </ul>
  );
}
