// Shows another title in the browser tab while a page is open.
import { useEffect } from 'react';

export function usePageTitle(title) {
  useEffect(() => {
    const oldTitle = document.title;
    document.title = `${title} | NotePersona`;
    return () => {
      document.title = oldTitle;
    };
  }, [title]);
}
