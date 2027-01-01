// The folder and the filters of My Notes. They are in the URL, so refresh and the back button work.
import { useSearchParams } from 'react-router-dom';

export function useNoteFilters() {
  const [params, setParams] = useSearchParams();

  const filters = {
    folder: params.get('folder') || '',
    search: params.get('search') || '',
    days: Number(params.get('days')) || null,
    platform: params.get('platform') || '',
    difficulty: params.get('difficulty') || '',
  };

  // The URL text with one other value, for example "?folder=Stack&days=7". An empty value is removed.
  const searchWith = (name, value) => {
    const next = new URLSearchParams(params);
    if (value) next.set(name, value);
    else next.delete(name);
    return next.toString();
  };

  // A filter replaces the URL, so the back button goes to the last folder or page and not to the last filter
  const setFilter = (name, value) => setParams(searchWith(name, value), { replace: true });

  const clearFilters = () => setParams(filters.folder ? { folder: filters.folder } : {}, { replace: true });

  return { filters, searchWith, setFilter, clearFilters };
}
